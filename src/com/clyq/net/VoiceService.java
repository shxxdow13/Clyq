package com.clyq.net;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Real push-to-talk audio for Walkie channels.
 *
 * While the talk button is held, the microphone is captured in small PCM
 * chunks and streamed through the {@link ClyqServer}, which relays them to
 * every other member of the channel. Incoming chunks are queued into a
 * playback line, so remote voices come out of the speaker instantly.
 */
public final class VoiceService {

    /** Sample rates tried in order until the microphone accepts one. */
    private static final float[] RATES = {16000f, 48000f, 44100f, 8000f};
    private static final int CHUNK_MS = 40;

    public enum State { IDLE, TRANSMITTING, MIC_UNAVAILABLE }

    public interface StateListener {
        void onVoiceState(State state, String detail);
    }

    private static final VoiceService INSTANCE = new VoiceService();

    public static VoiceService get() {
        return INSTANCE;
    }

    private final List<StateListener> listeners = new CopyOnWriteArrayList<>();
    private volatile State state = State.IDLE;

    private TargetDataLine mic;
    private Thread transmitThread;
    private SourceDataLine speaker;
    private Thread playbackThread;
    private final LinkedBlockingQueue<byte[]> playbackQueue = new LinkedBlockingQueue<>();
    private volatile int playbackRate = 16000;
    private int speakerRate = 16000;

    /** Audio level of the last captured chunk, 0..1, for the waveform meter. */
    private volatile double level;

    private volatile long lastReceivedAt;

    private VoiceService() {
    }

    public State state() {
        return state;
    }

    public double level() {
        return level;
    }

    /** True while a remote transmission arrived in the last ~250 ms. */
    public boolean isReceiving() {
        return System.currentTimeMillis() - lastReceivedAt < 250;
    }

    public void addListener(StateListener listener) {
        listeners.add(listener);
    }

    public void removeListener(StateListener listener) {
        listeners.remove(listener);
    }

    // ------------------------------------------------------------------
    // Transmission (hold to talk)
    // ------------------------------------------------------------------

    /** Starts streaming the microphone to a channel. Returns false if no mic. */
    public synchronized boolean start(String channelId, String userId) {
        if (state == State.TRANSMITTING) {
            return true;
        }
        AudioFormat format = openMic();
        if (format == null) {
            state = State.MIC_UNAVAILABLE;
            notifyListeners(State.MIC_UNAVAILABLE, "No microphone available");
            return false;
        }
        state = State.TRANSMITTING;
        notifyListeners(State.TRANSMITTING, "Live");
        int chunkBytes = (int) (format.getFrameRate() * format.getFrameSize() * CHUNK_MS / 1000);
        transmitThread = new Thread(() -> transmitLoop(channelId, userId, format, chunkBytes),
                "clyq-voice-tx");
        transmitThread.setDaemon(true);
        transmitThread.start();
        return true;
    }

    public synchronized void stop() {
        if (state == State.TRANSMITTING) {
            state = State.IDLE;
            notifyListeners(State.IDLE, "Idle");
        }
        if (transmitThread != null) {
            transmitThread.interrupt();
            transmitThread = null;
        }
        if (mic != null) {
            mic.stop();
            mic.close();
            mic = null;
        }
        level = 0;
    }

    private void transmitLoop(String channelId, String userId, AudioFormat format, int chunkBytes) {
        byte[] buffer = new byte[Math.max(320, chunkBytes)];
        NetClient net = NetClient.get();
        while (state == State.TRANSMITTING && mic != null && mic.isOpen()) {
            int read = mic.read(buffer, 0, buffer.length);
            if (read <= 0) {
                break;
            }
            level = rms(buffer, read);
            net.send(new Envelope(Envelope.Type.VOICE)
                    .field("channelId", channelId)
                    .field("userId", userId)
                    .field("rate", String.valueOf((int) format.getSampleRate()))
                    .data(java.util.Arrays.copyOf(buffer, read)));
        }
    }

    private AudioFormat openMic() {
        for (float rate : RATES) {
            AudioFormat format = new AudioFormat(rate, 16, 1, true, false);
            try {
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
                if (!AudioSystem.isLineSupported(info)) {
                    continue;
                }
                TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);
                line.open(format);
                line.start();
                mic = line;
                return format;
            } catch (LineUnavailableException | SecurityException ignored) {
                // Try the next rate.
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Playback (receiving members' voices)
    // ------------------------------------------------------------------

    /** Queues a chunk relayed by the server; a playback thread drains it so
     *  the network reader is never blocked by audio output. */
    public void play(byte[] chunk, int sampleRate) {
        if (chunk == null || chunk.length == 0) {
            return;
        }
        lastReceivedAt = System.currentTimeMillis();
        if (playbackRate != sampleRate) {
            playbackQueue.clear();
            playbackRate = sampleRate;
        }
        playbackQueue.offer(chunk);
        synchronized (this) {
            if (playbackThread == null || !playbackThread.isAlive()) {
                playbackThread = new Thread(this::playbackLoop, "clyq-voice-rx");
                playbackThread.setDaemon(true);
                playbackThread.start();
            }
        }
    }

    private void playbackLoop() {
        while (!Thread.currentThread().isInterrupted()) {
            byte[] chunk;
            try {
                chunk = playbackQueue.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            synchronized (VoiceService.this) {
                try {
                    if (speaker == null || !speaker.isOpen() || speakerRate != playbackRate) {
                        if (speaker != null) {
                            speaker.close();
                        }
                        AudioFormat format = new AudioFormat(playbackRate, 16, 1, true, false);
                        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
                        if (!AudioSystem.isLineSupported(info)) {
                            continue;
                        }
                        speaker = (SourceDataLine) AudioSystem.getLine(info);
                        speaker.open(format);
                        speaker.start();
                        speakerRate = playbackRate;
                    }
                    speaker.write(chunk, 0, chunk.length);
                } catch (LineUnavailableException | SecurityException ignored) {
                    // No speakers; stay quiet but keep the session alive.
                }
            }
        }
    }

    /** Fully releases audio devices (call on logout/exit). */
    public synchronized void shutdown() {
        stop();
        playbackQueue.clear();
        playbackRate = 16000;
        if (playbackThread != null) {
            playbackThread.interrupt();
            playbackThread = null;
        }
        if (speaker != null) {
            speaker.close();
            speaker = null;
        }
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private static double rms(byte[] buffer, int length) {
        long sum = 0;
        int samples = length / 2;
        for (int i = 0; i + 1 < length; i += 2) {
            int sample = (short) ((buffer[i + 1] << 8) | (buffer[i] & 0xFF));
            sum += (long) sample * sample;
        }
        if (samples == 0) {
            return 0;
        }
        double mean = sum / (double) samples;
        return Math.min(1.0, Math.sqrt(mean) / 8000.0);
    }

    private void notifyListeners(State newState, String detail) {
        for (StateListener listener : listeners) {
            try {
                listener.onVoiceState(newState, detail);
            } catch (RuntimeException ignored) {
            }
        }
    }
}