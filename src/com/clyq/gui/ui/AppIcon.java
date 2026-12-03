package com.clyq.gui.ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Renders the Clyq mark at multiple resolutions for the window title bar,
 * taskbar and Dock, replacing the default Java coffee cup.
 */
public final class AppIcon {
    private AppIcon() {
    }

    private static final int[] SIZES = {16, 24, 32, 48, 64, 128, 256};

    /** All icon sizes, ordered large-to-small as JFrame.setIconImages expects. */
    public static List<Image> images() {
        List<Image> images = new ArrayList<>();
        for (int i = SIZES.length - 1; i >= 0; i--) {
            images.add(create(SIZES[i]));
        }
        return images;
    }

    public static Image create(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = Theme.quality(image.createGraphics());
        float s = size;
        float pad = size >= 48 ? s * 0.06f : s * 0.04f;
        float tile = s - pad * 2;
        float radius = tile * 0.32f;

        Shape shape = new RoundRectangle2D.Float(pad, pad, tile, tile, radius, radius);
        g.setPaint(new GradientPaint(pad, pad, new Color(0x3CA2FF), pad + tile, pad + tile, new Color(0x0066E6)));
        g.fill(shape);
        g.setColor(Theme.alpha(Color.WHITE, 40));
        g.setStroke(new BasicStroke(Math.max(1f, s * 0.02f)));
        g.draw(shape);

        // The "q" bowl of the mark.
        g.setColor(Color.WHITE);
        float stroke = Math.max(1.2f, s * 0.105f);
        g.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        float inset = tile * 0.28f;
        g.draw(new Arc2D.Float(pad + inset, pad + inset, tile - inset * 2, tile - inset * 2,
                48, 264, Arc2D.OPEN));
        float dot = Math.max(1.5f, s * 0.075f);
        g.fillOval(Math.round(pad + tile * 0.685f), Math.round(pad + tile * 0.685f),
                Math.round(dot), Math.round(dot));
        g.dispose();
        return image;
    }

    /** Applies the icon to a window and the taskbar where supported. */
    public static void install(Window window) {
        List<Image> images = images();
        window.setIconImages(images);
        if (Taskbar.isTaskbarSupported()) {
            Taskbar taskbar = Taskbar.getTaskbar();
            if (taskbar.isSupported(Taskbar.Feature.ICON_IMAGE)) {
                taskbar.setIconImage(create(64));
            }
        }
    }

    /** Writes a launcher icon (used for packaging/shortcuts). */
    public static void save(File file, int size) throws Exception {
        ImageIO.write((BufferedImage) create(size), "png", file);
    }
}