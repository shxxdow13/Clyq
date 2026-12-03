package com.clyq.gui.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Central design system for Clyq.
 *
 * Inspired by Apple's Human Interface Guidelines: a calm neutral canvas,
 * white elevated cards, a single vibrant accent, generous spacing, large
 * rounded corners and a clear typographic hierarchy.
 */
public final class Theme {

    // ---------- Color ----------
    // Canvas & surfaces
    public static final Color BG = new Color(0xF5F5F7);
    public static final Color BG_SOFT = new Color(0xFAFAFC);
    public static final Color CARD = Color.WHITE;
    public static final Color CARD_HOVER = new Color(0xF7F7FA);
    public static final Color HOVER = new Color(0xF0F0F4);
    public static final Color PRESSED = new Color(0xE5E5EA);
    public static final Color SEPARATOR = new Color(0xE6E6EB);
    public static final Color SEPARATOR_STRONG = new Color(0xD8D8DE);
    public static final Color SEPARATOR_HAIRLINE = new Color(0xEDEDF0);

    // Text hierarchy
    public static final Color TEXT = new Color(0x1D1D1F);
    public static final Color TEXT_SECONDARY = new Color(0x6E6E73);
    public static final Color TEXT_TERTIARY = new Color(0x9A9AA0);
    public static final Color TEXT_QUATERNARY = new Color(0xC7C7CC);
    public static final Color TEXT_ON_ACCENT = Color.WHITE;
    public static final Color TEXT_ON_DARK = new Color(0xF5F5F7);

    // Accent (single brand color)
    public static final Color ACCENT = new Color(0x0A84FF);
    public static final Color ACCENT_PRESSED = new Color(0x0069D9);
    public static final Color ACCENT_SOFT = new Color(0xEAF3FF);
    public static final Color ACCENT_SOFT_HOVER = new Color(0xD6E8FF);

    // Semantic colors with soft variants
    public static final Color GREEN = new Color(0x30D158);
    public static final Color GREEN_SOFT = new Color(0xE8F9EC);
    public static final Color RED = new Color(0xFF453A);
    public static final Color RED_SOFT = new Color(0xFFECEB);
    public static final Color ORANGE = new Color(0xFF9F0A);
    public static final Color ORANGE_SOFT = new Color(0xFFF4E5);
    public static final Color PURPLE = new Color(0xAF52DE);
    public static final Color PURPLE_SOFT = new Color(0xF5EBFC);
    public static final Color PINK = new Color(0xFF2D55);
    public static final Color PINK_SOFT = new Color(0xFFEBEF);
    public static final Color TEAL = new Color(0x30B0C7);
    public static final Color TEAL_SOFT = new Color(0xE8F7FA);
    public static final Color INDIGO = new Color(0x5856D6);
    public static final Color INDIGO_SOFT = new Color(0xEDEDFC);
    public static final Color YELLOW = new Color(0xFFD60A);
    public static final Color YELLOW_SOFT = new Color(0xFFF9E0);

    // System grays for subtle UI
    public static final Color GRAY_50 = new Color(0xF9F9FB);
    public static final Color GRAY_100 = new Color(0xF2F2F5);
    public static final Color GRAY_200 = new Color(0xE5E5EA);
    public static final Color GRAY_300 = new Color(0xD1D1D6);
    public static final Color GRAY_400 = new Color(0xBDBDC4);
    public static final Color GRAY_500 = new Color(0x98989E);

    // UI chrome
    public static final Color SIDEBAR = Color.WHITE;
    public static final Color NAV_ACTIVE = new Color(0xEAF3FF);
    public static final Color SCRIM = new Color(0x1D1D1F);
    public static final Color OVERLAY = new Color(0, 0, 0, 180); // 70% alpha

    // ---------- Type ----------
    private static final String DISPLAY = pick("SF Pro Display", "Segoe UI Variable Display", "Segoe UI", "Helvetica Neue", "Arial");
    private static final String TEXT_FAMILY = pick("SF Pro Text", "Segoe UI Variable Text", "Segoe UI", "Helvetica Neue", "Arial");

    // Display
    public static final Font DISPLAY_1 = new Font(DISPLAY, Font.BOLD, 34);
    public static final Font DISPLAY_2 = new Font(DISPLAY, Font.BOLD, 28);
    public static final Font DISPLAY_3 = new Font(DISPLAY, Font.BOLD, 22);

    // Headlines & titles
    public static final Font TITLE = new Font(DISPLAY, Font.BOLD, 22);
    public static final Font TITLE_2 = new Font(DISPLAY, Font.BOLD, 20);
    public static final Font HEADLINE = new Font(TEXT_FAMILY, Font.BOLD, 17);
    public static final Font SUBHEAD = new Font(TEXT_FAMILY, Font.BOLD, 15);
    public static final Font SUBHEAD_2 = new Font(TEXT_FAMILY, Font.PLAIN, 15);

    // Body
    public static final Font BODY = new Font(TEXT_FAMILY, Font.PLAIN, 14);
    public static final Font BODY_MEDIUM = new Font(TEXT_FAMILY, Font.BOLD, 14);
    public static final Font BODY_EMPHASIZED = new Font(TEXT_FAMILY, Font.PLAIN, 15);

    // Small
    public static final Font SMALL = new Font(TEXT_FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_MEDIUM = new Font(TEXT_FAMILY, Font.BOLD, 12);
    public static final Font FOOTNOTE = new Font(TEXT_FAMILY, Font.PLAIN, 11);
    public static final Font FOOTNOTE_MEDIUM = new Font(TEXT_FAMILY, Font.BOLD, 11);
    public static final Font CAPTION = new Font(TEXT_FAMILY, Font.PLAIN, 10);

    // UI
    public static final Font NAV = new Font(TEXT_FAMILY, Font.BOLD, 14);
    public static final Font BUTTON = new Font(TEXT_FAMILY, Font.BOLD, 14);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font MONO_SMALL = new Font("Consolas", Font.PLAIN, 11);

    // ---------- Metrics ----------
    public static final int RADIUS_XL = 28;
    public static final int RADIUS_L = 22;
    public static final int RADIUS_M = 16;
    public static final int RADIUS_S = 12;
    public static final int RADIUS_XS = 8;
    public static final int GAP = 16;
    public static final int GAP_SM = 12;
    public static final int GAP_XS = 8;
    public static final int GAP_XXS = 4;
    public static final int PAGE_MAX = 1040;
    public static final int SIDEBAR_W = 252;
    public static final int RAIL_W = 84;
    public static final int MOBILE_BREAK = 720;
    public static final int TABLET_BREAK = 1080;

    // Elevation (shadow layers)
    public static final int ELEVATION_0 = 0;
    public static final int ELEVATION_1 = 1;
    public static final int ELEVATION_2 = 2;
    public static final int ELEVATION_3 = 3;
    public static final int ELEVATION_4 = 4;

    // Motion
    public static final int MOTION_FAST = 120;
    public static final int MOTION_NORMAL = 200;
    public static final int MOTION_SLOW = 300;

    private Theme() {
    }

    private static String pick(String... families) {
        Set<String> available = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String family : families) {
            if (available.contains(family)) {
                return family;
            }
        }
        return Font.SANS_SERIF;
    }

    public static Graphics2D quality(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    public static Color alpha(Color color, int a) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, a)));
    }

    public static Color blend(Color base, Color overlay, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        return new Color(
                Math.round(base.getRed() * (1 - r) + overlay.getRed() * r),
                Math.round(base.getGreen() * (1 - r) + overlay.getGreen() * r),
                Math.round(base.getBlue() * (1 - r) + overlay.getBlue() * r));
    }

    public static Shape roundRect(Rectangle bounds, int radius) {
        return new RoundRectangle2D.Float(bounds.x, bounds.y, bounds.width, bounds.height, radius, radius);
    }

    public static void fillRoundRect(Graphics2D g2, int x, int y, int w, int h, int radius, Color color) {
        g2.setColor(color);
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, radius, radius));
    }

    /** Layered, soft shadow with configurable elevation level (0-4). */
    public static void shadow(Graphics2D g2, Shape shape, int elevation) {
        if (elevation <= 0) return;
        // Apple-style: subtle, multi-layered shadows
        float[][] shadows = {
                // elevation 1: very subtle
                { 0f, 0.5f, 1f, 0.03f },
                // elevation 2: card default
                { 0f, 1f, 2f, 0.04f },
                // elevation 3: raised
                { 0f, 4f, 8f, 0.06f },
                // elevation 4: modal/overlay
                { 0f, 12f, 24f, 0.08f }
        };
        int idx = Math.min(elevation, shadows.length) - 1;
        float[] params = shadows[idx];
        for (int i = 1; i <= 2; i++) {
            float y = params[1] * i / 2f;
            float blur = params[2] * i / 2f;
            float alpha = params[3] * (2 - i) / 2f;
            g2.setColor(new Color(0x1D1D1F));
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.translate(0, y);
            g2.fill(shape);
            g2.translate(0, -y);
            g2.setComposite(old);
        }
    }

    public static Color avatarColor(String seed) {
        Color[] palette = {
                ACCENT, INDIGO, PURPLE, PINK, ORANGE, TEAL, GREEN
        };
        int hash = seed == null ? 0 : seed.hashCode();
        return palette[Math.floorMod(hash, palette.length)];
    }

    public static Font font(Font base, int size) {
        return base.deriveFont((float) size);
    }

    public static String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public static String timeAgo(java.time.LocalDateTime time) {
        long minutes = java.time.Duration.between(time, java.time.LocalDateTime.now()).toMinutes();
        if (minutes < 1) return "now";
        if (minutes < 60) return minutes + "m";
        long hours = minutes / 60;
        if (hours < 24) return hours + "h";
        long days = hours / 24;
        if (days < 7) return days + "d";
        return time.format(java.time.format.DateTimeFormatter.ofPattern("MMM d"));
    }
}