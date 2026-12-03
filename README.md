# Clyq

**Clyq** is a premium campus social network for BITS Pilani Dubai — built in pure Java (Swing) with an Apple-inspired design system, adaptive desktop / tablet / mobile layouts, and a live client–server mode so everyone's screen updates instantly.

## Highlights

- **Clyq design system** — calm canvas, elevated cards, one accent color, SF-style typography, custom vector icons, and the Clyq mark in the title bar and taskbar.
- **Adaptive shell** — desktop sidebar → tablet icon rail → mobile bottom tab bar (with a *More* sheet), all driven by window width.
- **Live multi-user mode** — run the Clyq hub and every action (chat, posts, likes, comments, follows, events, groups, notifications, walkie channels) syncs to all connected users within milliseconds.
- **Real walkie-talkie** — push-to-talk voice streamed through the hub (capture → relay → playback) with live presence counts and a real-time level meter.
- **Secure store** — every record is AES-encrypted at rest; the hub owns the authoritative copy.

## Screens

Feed · Explore · Discover · Groups · Events · Messages · Walkie · Alerts · Profile · Login · Sign up — every screen rebuilt on the shared design system and verified at 1280×860 (desktop), 900×820 (tablet) and 420×820 (mobile). See `screenshots/gallery.html`.

## Project Structure

```
Clyq/
├── src/com/clyq/
│   ├── ai/            # Trending analyzer, recommendations, smart search, moderation
│   ├── core/          # Domain models, DataManager (single source of truth), seeder
│   ├── gui/           # MainFrame (window, branding, hub connection)
│   │   ├── screen/    # One class per screen + the responsive Dashboard shell
│   │   └── ui/        # Design system: Theme, Surface, Button, Field, Page, ...
│   ├── interfaces/    # Searchable, Storable, Connectable
│   ├── net/           # ClyqServer, NetClient, Actions, VoiceService, Auth
│   └── security/      # AES encryption utilities
├── screenshots/       # UI tour at all three breakpoints + gallery.html
├── data/              # Encrypted store (generated at runtime, gitignored)
└── bin/               # Compiled classes (gitignored)
```

## Build & Run

Requirements: **JDK 17+** (developed on JDK 21).

```bash
# compile
javac -encoding UTF-8 -d bin @sources.txt          # or: javac -d bin $(find src -name "*.java")

# offline mode — everything works locally, no server needed
java -cp bin com.clyq.gui.MainFrame

# hub mode — start the server (choose a port, default 5050)
java -cp bin com.clyq.net.ClyqServer 5050

# hub mode — connect one or more clients to it
java -cp bin com.clyq.gui.MainFrame --server localhost:5050
```

Or double-click the helpers on Windows: `run-server.bat` then `run-app.bat`.

**Self-check** (server round trip for chat, events, channels, presence):

```bash
java -cp bin com.clyq.net.HubSmokeTest
```

**Connecting from other machines:** start the hub on one computer and pass its IP anywhere on campus — `java -cp bin com.clyq.gui.MainFrame --server 192.168.1.20:5050`. Clients that cannot reach the hub automatically fall back to offline mode. A `clyq.properties` file with `server=host:port` does the same without the flag.

### Demo accounts

Seeded on first run — password `pass123` for all:

| Name | Email |
|---|---|
| Aarav Sharma | `aarav@bits-dubai.ac.ae` |
| Fatima Al-Ali | `fatima@bits-dubai.ac.ae` |
| Rohan Mehta | `rohan@bits-dubai.ac.ae` |

## How the live mode works

1. Screens call the **`Actions`** facade (e.g. `Actions.sendChatMessage(...)`), which updates the local `DataManager` instantly (optimistic UI) **and** forwards the command to the hub when connected.
2. The **`ClyqServer`** applies every command to its authoritative `DataManager`, persists the encrypted store, and broadcasts a fresh `Snapshot` to all clients.
3. Clients apply the snapshot, which fires `DataManager.DataListener` callbacks — the dashboard refreshes the visible screen and the unread badges on the spot.

Walkie channels use the same socket: held-open microphone chunks are relayed only to the other members of the channel, and presence (`activeUserIds`) updates as people join and leave.

## Architecture

- **MVC-style separation** — `core` (models + data), `gui` (views), `net` (transport), `security` (encryption).
- **Singleton** `DataManager` with an observer-style `DataListener` bus for live UI refresh.
- **Facade** `Actions`/`Auth` — one entry point per user action for UI, offline mode and the server.
- **Factory** `UserFactory` for Student / Teacher / Alumni.
- **Server-authoritative snapshots** — a single `Snapshot` message keeps every client consistent without bespoke delta logic.

## Data Storage

All records live in `data/` as AES-encrypted CSV (`users`, `posts`, `comments`, `groups`, `group_requests`, `events`, `messages`, `channels`, `notifications`). Delete the folder to reset to seed data.

## Technologies

- **Java 17+** — Swing for the UI, `java.net` + serialization for the hub, `javax.sound.sampled` for push-to-talk audio. No external dependencies.

## License

Developed as part of an Object-Oriented Programming course at BITS Pilani Dubai.
