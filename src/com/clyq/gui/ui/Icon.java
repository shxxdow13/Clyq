package com.clyq.gui.ui;

import java.awt.*;
import java.awt.geom.*;

/** Crisp, custom line icons drawn with Java2D (no emoji or bitmap assets needed). */
public final class Icon {

    public enum Glyph {
        HOME, SEARCH, COMPASS, USERS, BELL, CALENDAR, CHAT, RADIO, PERSON,
        PLUS, HEART, COMMENT, SEND, LOCK, GLOBE, LOGOUT, MORE, CHECK, BACK,
        SPARKLES, EDIT, TRASH, CLOSE, CHEVRON_RIGHT, IMAGE, LOCATION, CLOCK,
        SHIELD, MIC, GRID, PLAY, MAIL
    }

    private Icon() {
    }

    public static void paint(Graphics2D graphics, Glyph glyph, int x, int y, int size, Color color, boolean filled) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        double scale = size / 24.0;
        g.translate(x, y);
        g.scale(scale, scale);
        g.setColor(color);
        g.setStroke(new BasicStroke(1.75f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (glyph) {
            case HOME -> home(g);
            case SEARCH -> search(g);
            case COMPASS -> compass(g);
            case USERS -> users(g);
            case BELL -> bell(g);
            case CALENDAR -> calendar(g);
            case CHAT, COMMENT -> chat(g);
            case RADIO -> radio(g);
            case PERSON -> person(g);
            case PLUS -> plus(g);
            case HEART -> heart(g, filled);
            case SEND -> send(g);
            case LOCK -> lock(g);
            case GLOBE -> globe(g);
            case LOGOUT -> logout(g);
            case MORE -> more(g);
            case CHECK -> check(g);
            case BACK -> back(g);
            case SPARKLES -> sparkles(g);
            case EDIT -> edit(g);
            case TRASH -> trash(g);
            case CLOSE -> close(g);
            case CHEVRON_RIGHT -> chevron(g);
            case IMAGE -> image(g);
            case LOCATION -> location(g);
            case CLOCK -> clock(g);
            case SHIELD -> shield(g);
            case MIC -> mic(g);
            case GRID -> grid(g);
            case PLAY -> play(g);
            case MAIL -> mail(g);
        }
        g.dispose();
    }

    public static void paint(Graphics2D graphics, Glyph glyph, Rectangle bounds, Color color, boolean filled) {
        int size = Math.min(bounds.width, bounds.height);
        paint(graphics, glyph, bounds.x + (bounds.width - size) / 2, bounds.y + (bounds.height - size) / 2, size, color, filled);
    }

    private static void home(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(3.4, 11.2);
        p.lineTo(12, 3.6);
        p.lineTo(20.6, 11.2);
        p.moveTo(5.7, 9.6);
        p.lineTo(5.7, 20.2);
        p.lineTo(18.3, 20.2);
        p.lineTo(18.3, 9.6);
        p.moveTo(10.1, 20.2);
        p.lineTo(10.1, 14.2);
        p.lineTo(13.9, 14.2);
        p.lineTo(13.9, 20.2);
        g.draw(p);
    }

    private static void search(Graphics2D g) {
        g.draw(new Ellipse2D.Double(4.2, 4.2, 12.2, 12.2));
        g.draw(new Line2D.Double(15.5, 15.5, 20.6, 20.6));
    }

    private static void compass(Graphics2D g) {
        g.draw(new Ellipse2D.Double(3.2, 3.2, 17.6, 17.6));
        Path2D.Double needle = new Path2D.Double();
        needle.moveTo(16.2, 7.8);
        needle.lineTo(13.2, 13.2);
        needle.lineTo(7.8, 16.2);
        needle.lineTo(10.8, 10.8);
        needle.closePath();
        g.fill(needle);
    }

    private static void users(Graphics2D g) {
        g.draw(new Ellipse2D.Double(6.2, 4.6, 6.2, 6.2));
        Path2D.Double a = new Path2D.Double();
        a.moveTo(3.4, 20.4);
        a.curveTo(3.4, 16.1, 6.0, 14.2, 9.3, 14.2);
        a.curveTo(12.6, 14.2, 15.2, 16.1, 15.2, 20.4);
        g.draw(a);
        g.draw(new Ellipse2D.Double(14.4, 6.1, 5.0, 5.0));
        Path2D.Double b = new Path2D.Double();
        b.moveTo(17.0, 20.4);
        b.curveTo(17.1, 16.8, 18.4, 15.0, 20.4, 15.0);
        g.draw(b);
    }

    private static void bell(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(12, 3.4);
        p.curveTo(8.4, 3.4, 6.4, 6.4, 6.4, 10.0);
        p.lineTo(6.4, 13.6);
        p.lineTo(4.4, 16.6);
        p.lineTo(19.6, 16.6);
        p.lineTo(17.6, 13.6);
        p.lineTo(17.6, 10.0);
        p.curveTo(17.6, 6.4, 15.6, 3.4, 12, 3.4);
        p.closePath();
        g.draw(p);
        Path2D.Double clap = new Path2D.Double();
        clap.moveTo(10.0, 19.6);
        clap.curveTo(10.6, 21.2, 13.4, 21.2, 14.0, 19.6);
        g.draw(clap);
    }

    private static void calendar(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(3.5, 5.0, 17.0, 15.4, 3.4, 3.4));
        g.draw(new Line2D.Double(8.2, 3.2, 8.2, 7.0));
        g.draw(new Line2D.Double(15.8, 3.2, 15.8, 7.0));
        g.draw(new Line2D.Double(3.5, 9.6, 20.5, 9.6));
    }

    private static void chat(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(5.0, 5.0);
        p.lineTo(19.0, 5.0);
        p.curveTo(20.4, 5.0, 20.6, 6.2, 20.6, 7.0);
        p.lineTo(20.6, 15.0);
        p.curveTo(20.6, 16.0, 19.8, 16.6, 18.8, 16.6);
        p.lineTo(12.0, 16.6);
        p.lineTo(8.4, 20.4);
        p.lineTo(8.4, 16.6);
        p.lineTo(5.2, 16.6);
        p.curveTo(4.2, 16.6, 3.4, 16.0, 3.4, 15.0);
        p.lineTo(3.4, 7.0);
        p.curveTo(3.4, 6.0, 4.0, 5.0, 5.0, 5.0);
        p.closePath();
        g.draw(p);
    }

    private static void radio(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(7.0, 7.2, 10.2, 13.0, 3.0, 3.0));
        g.draw(new Line2D.Double(15.6, 7.2, 19.4, 3.2));
        g.draw(new Line2D.Double(9.2, 5.2, 9.2, 7.2));
        g.draw(new Line2D.Double(9.8, 11.4, 14.4, 11.4));
        g.draw(new Line2D.Double(9.8, 14.4, 14.4, 14.4));
    }

    private static void person(Graphics2D g) {
        g.draw(new Ellipse2D.Double(8.4, 3.8, 7.2, 7.2));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(4.4, 20.6);
        p.curveTo(4.4, 15.5, 7.5, 13.8, 12.0, 13.8);
        p.curveTo(16.5, 13.8, 19.6, 15.5, 19.6, 20.6);
        g.draw(p);
    }

    private static void plus(Graphics2D g) {
        g.draw(new Line2D.Double(12, 5.0, 12, 19));
        g.draw(new Line2D.Double(5.0, 12, 19, 12));
    }

    private static void heart(Graphics2D g, boolean filled) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(12, 20.4);
        p.curveTo(10.0, 18.4, 4.0, 14.4, 4.0, 9.4);
        p.curveTo(4.0, 6.4, 6.4, 4.4, 9.2, 4.4);
        p.curveTo(10.7, 4.4, 11.5, 5.2, 12.0, 5.9);
        p.curveTo(12.5, 5.2, 13.3, 4.4, 14.8, 4.4);
        p.curveTo(17.6, 4.4, 20.0, 6.4, 20.0, 9.4);
        p.curveTo(20.0, 14.4, 14.0, 18.4, 12, 20.4);
        p.closePath();
        if (filled) {
            g.fill(p);
        } else {
            g.draw(p);
        }
    }

    private static void send(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(20.6, 3.4);
        p.lineTo(3.4, 10.4);
        p.lineTo(10.4, 13.4);
        p.lineTo(13.4, 20.4);
        p.closePath();
        g.draw(p);
        g.draw(new Line2D.Double(10.4, 13.4, 20.6, 3.4));
    }

    private static void lock(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(5.0, 10.4, 14.0, 10.0, 3.2, 3.2));
        Arc2D.Double arc = new Arc2D.Double(7.4, 4.2, 9.2, 10.4, 0, 180, Arc2D.OPEN);
        g.draw(arc);
        g.draw(new Ellipse2D.Double(10.9, 13.8, 2.2, 2.2));
        g.draw(new Line2D.Double(12.0, 15.8, 12.0, 17.4));
    }

    private static void globe(Graphics2D g) {
        g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
        g.draw(new Ellipse2D.Double(8.4, 3.4, 7.2, 17.2));
        g.draw(new Line2D.Double(3.4, 12, 20.6, 12));
        g.draw(new Line2D.Double(4.6, 7.4, 19.4, 7.4));
        g.draw(new Line2D.Double(4.6, 16.6, 19.4, 16.6));
    }

    private static void logout(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(13.2, 4.2);
        p.lineTo(5.4, 4.2);
        p.lineTo(5.4, 19.8);
        p.lineTo(13.2, 19.8);
        g.draw(p);
        g.draw(new Line2D.Double(10.2, 12, 20.6, 12));
        Path2D.Double arrow = new Path2D.Double();
        arrow.moveTo(17.4, 8.6);
        arrow.lineTo(20.8, 12);
        arrow.lineTo(17.4, 15.4);
        g.draw(arrow);
    }

    private static void more(Graphics2D g) {
        g.fill(new Ellipse2D.Double(4.4, 10.4, 3.2, 3.2));
        g.fill(new Ellipse2D.Double(10.4, 10.4, 3.2, 3.2));
        g.fill(new Ellipse2D.Double(16.4, 10.4, 3.2, 3.2));
    }

    private static void check(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(4.6, 12.6);
        p.lineTo(9.6, 17.6);
        p.lineTo(19.6, 6.4);
        g.draw(p);
    }

    private static void back(Graphics2D g) {
        g.draw(new Line2D.Double(20.0, 12, 4.4, 12));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(10.4, 5.6);
        p.lineTo(4.0, 12);
        p.lineTo(10.4, 18.4);
        g.draw(p);
    }

    private static void sparkles(Graphics2D g) {
        Path2D.Double big = new Path2D.Double();
        big.moveTo(9.4, 3.0);
        big.lineTo(10.8, 7.6);
        big.lineTo(15.4, 9.0);
        big.lineTo(10.8, 10.4);
        big.lineTo(9.4, 15.0);
        big.lineTo(8.0, 10.4);
        big.lineTo(3.4, 9.0);
        big.lineTo(8.0, 7.6);
        big.closePath();
        g.fill(big);
        Path2D.Double small = new Path2D.Double();
        small.moveTo(17.2, 13.0);
        small.lineTo(18.0, 15.8);
        small.lineTo(20.8, 16.6);
        small.lineTo(18.0, 17.4);
        small.lineTo(17.2, 20.2);
        small.lineTo(16.4, 17.4);
        small.lineTo(13.6, 16.6);
        small.lineTo(16.4, 15.8);
        small.closePath();
        g.fill(small);
    }

    private static void edit(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(4.0, 20.0);
        p.lineTo(4.8, 15.6);
        p.lineTo(15.6, 4.8);
        p.lineTo(19.2, 8.4);
        p.lineTo(8.4, 19.2);
        p.closePath();
        g.draw(p);
        g.draw(new Line2D.Double(13.2, 7.2, 16.8, 10.8));
    }

    private static void trash(Graphics2D g) {
        g.draw(new Line2D.Double(4.4, 6.4, 19.6, 6.4));
        Path2D.Double handle = new Path2D.Double();
        handle.moveTo(9.4, 6.4);
        handle.lineTo(9.4, 4.2);
        handle.lineTo(14.6, 4.2);
        handle.lineTo(14.6, 6.4);
        g.draw(handle);
        Path2D.Double body = new Path2D.Double();
        body.moveTo(6.4, 6.4);
        body.lineTo(7.4, 20.4);
        body.lineTo(16.6, 20.4);
        body.lineTo(17.6, 6.4);
        g.draw(body);
        g.draw(new Line2D.Double(10.2, 10.2, 10.4, 17.2));
        g.draw(new Line2D.Double(13.8, 10.2, 13.6, 17.2));
    }

    private static void close(Graphics2D g) {
        g.draw(new Line2D.Double(6.2, 6.2, 17.8, 17.8));
        g.draw(new Line2D.Double(17.8, 6.2, 6.2, 17.8));
    }

    private static void chevron(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(9.2, 4.8);
        p.lineTo(16.4, 12);
        p.lineTo(9.2, 19.2);
        g.draw(p);
    }

    private static void image(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(3.4, 4.8, 17.2, 14.4, 3.2, 3.2));
        g.draw(new Ellipse2D.Double(7.2, 8.2, 3.0, 3.0));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(4.4, 17.4);
        p.lineTo(9.4, 12.4);
        p.lineTo(13.0, 16.0);
        p.lineTo(15.8, 13.2);
        p.lineTo(19.8, 17.4);
        g.draw(p);
    }

    private static void location(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(12.0, 20.8);
        p.curveTo(7.0, 14.8, 5.4, 11.8, 5.4, 9.2);
        p.curveTo(5.4, 5.6, 8.4, 3.2, 12.0, 3.2);
        p.curveTo(15.6, 3.2, 18.6, 5.6, 18.6, 9.2);
        p.curveTo(18.6, 11.8, 17.0, 14.8, 12.0, 20.8);
        p.closePath();
        g.draw(p);
        g.draw(new Ellipse2D.Double(9.5, 6.7, 5.0, 5.0));
    }

    private static void clock(Graphics2D g) {
        g.draw(new Ellipse2D.Double(3.4, 3.4, 17.2, 17.2));
        g.draw(new Line2D.Double(12.0, 7.0, 12.0, 12.2));
        g.draw(new Line2D.Double(12.0, 12.2, 15.6, 14.4));
    }

    private static void shield(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(12.0, 3.2);
        p.lineTo(19.2, 6.0);
        p.lineTo(19.2, 11.6);
        p.curveTo(19.2, 16.0, 15.8, 19.4, 12.0, 20.8);
        p.curveTo(8.2, 19.4, 4.8, 16.0, 4.8, 11.6);
        p.lineTo(4.8, 6.0);
        p.closePath();
        g.draw(p);
    }

    private static void mic(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(9.0, 3.2, 6.0, 10.2, 3.0, 3.0));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(6.0, 11.2);
        p.curveTo(6.0, 15.2, 8.4, 17.2, 12.0, 17.2);
        p.curveTo(15.6, 17.2, 18.0, 15.2, 18.0, 11.2);
        g.draw(p);
        g.draw(new Line2D.Double(12.0, 17.2, 12.0, 21.0));
        g.draw(new Line2D.Double(9.0, 21.0, 15.0, 21.0));
    }

    private static void grid(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(4.0, 4.0, 6.6, 6.6, 2.0, 2.0));
        g.draw(new RoundRectangle2D.Double(13.4, 4.0, 6.6, 6.6, 2.0, 2.0));
        g.draw(new RoundRectangle2D.Double(4.0, 13.4, 6.6, 6.6, 2.0, 2.0));
        g.draw(new RoundRectangle2D.Double(13.4, 13.4, 6.6, 6.6, 2.0, 2.0));
    }

    private static void play(Graphics2D g) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(8.0, 5.4);
        p.lineTo(19.0, 12.0);
        p.lineTo(8.0, 18.6);
        p.closePath();
        g.fill(p);
    }

    private static void mail(Graphics2D g) {
        g.draw(new RoundRectangle2D.Double(3.4, 5.2, 17.2, 13.6, 3.2, 3.2));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(4.4, 7.0);
        p.lineTo(12.0, 13.0);
        p.lineTo(19.6, 7.0);
        g.draw(p);
    }
}
