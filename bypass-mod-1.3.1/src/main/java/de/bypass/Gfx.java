package de.bypass;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** Zeichnen von Weltlinien/Saeulen im HUD-Layer. */
final class Gfx {
    static Proj proj(float partial) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.level == null) {
            return null;
        }
        Entity cam = mc.getCameraEntity() != null ? mc.getCameraEntity() : p;
        var eye = cam.getEyePosition(partial);
        return new Proj(eye.x, eye.y, eye.z, cam.getViewYRot(partial), cam.getViewXRot(partial), mc.options.fov().get(),
            mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
    }

    /** Linie in GUI-Koordinaten, an den Bildschirmrand geschnitten (Liang-Barsky). */
    static void line(GuiGraphics g, double x0, double y0, double x1, double y1, int color) {
        Minecraft mc = Minecraft.getInstance();
        double w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        double dx = x1 - x0, dy = y1 - y0;
        double t0 = 0, t1 = 1;
        double[] p = {-dx, dx, -dy, dy};
        double[] q = {x0, w - x0, y0, h - y0};
        for (int i = 0; i < 4; i++) {
            if (p[i] == 0) {
                if (q[i] < 0) {
                    return;
                }
            } else {
                double r = q[i] / p[i];
                if (p[i] < 0) {
                    if (r > t1) {
                        return;
                    }
                    t0 = Math.max(t0, r);
                } else {
                    if (r < t0) {
                        return;
                    }
                    t1 = Math.min(t1, r);
                }
            }
        }
        double ax = x0 + dx * t0, ay = y0 + dy * t0, bx = x0 + dx * t1, by = y0 + dy * t1;
        int n = (int) Math.min(4000, Math.ceil(Math.max(Math.abs(bx - ax), Math.abs(by - ay))));
        if (n <= 0) {
            g.fill((int) ax, (int) ay, (int) ax + 1, (int) ay + 1, color);
            return;
        }
        for (int i = 0; i <= n; i++) {
            int x = (int) Math.round(ax + (bx - ax) * i / n);
            int y = (int) Math.round(ay + (by - ay) * i / n);
            g.fill(x, y, x + 1, y + 1, color);
        }
    }

    private static void seg(GuiGraphics g, Proj pr, double x0, double y0, double z0, double x1, double y1, double z1, int color) {
        double[] s = pr.segment(x0, y0, z0, x1, y1, z1);
        if (s != null) {
            line(g, s[0], s[1], s[2], s[3], color);
        }
    }

    /** Saeule ueber einem ganzen Chunk (cx, cz) von bottomY bis topY: 4 Kanten + Ringe alle 16 Bloecke. */
    static void column(GuiGraphics g, Proj pr, int cx, int cz, int bottomY, int topY, int color) {
        double x0 = cx * 16, z0 = cz * 16, x1 = x0 + 16, z1 = z0 + 16;
        double[][] c = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
        for (int i = 0; i < 4; i++) {
            seg(g, pr, c[i][0], bottomY, c[i][1], c[i][0], topY, c[i][1], color);
        }
        for (double y = bottomY; y <= topY + 0.01; y += 16) {
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                seg(g, pr, c[i][0], y, c[i][1], c[j][0], y, c[j][1], color);
            }
        }
        seg(g, pr, x0, topY, z0, x1, topY, z1, color);
        seg(g, pr, x1, topY, z0, x0, topY, z1, color);
    }

    /** Gefuelltes, halbtransparentes Viereck (Weltpunkte); wird an der Kamera-Ebene abgeschnitten. */
    static void fillQuad(GuiGraphics g, Proj pr, double[][] pts, int argb) {
        final double near = 0.1;
        java.util.List<double[]> poly = new java.util.ArrayList<>();
        for (int i = 0; i < pts.length; i++) {
            double[] a = pts[i], b = pts[(i + 1) % pts.length];
            double da = pr.depth(a[0], a[1], a[2]), db = pr.depth(b[0], b[1], b[2]);
            if (da >= near) {
                poly.add(a);
            }
            if ((da >= near) != (db >= near)) {
                double t = (near - da) / (db - da);
                poly.add(new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t});
            }
        }
        if (poly.size() < 3) {
            return;
        }
        int n = poly.size();
        double[][] sp = new double[n][];
        double minY = Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            double[] w = poly.get(i);
            sp[i] = pr.project(w[0], w[1], w[2]);
            if (sp[i] == null) {
                return;
            }
            minY = Math.min(minY, sp[i][1]);
            maxY = Math.max(maxY, sp[i][1]);
        }
        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth(), sh = mc.getWindow().getGuiScaledHeight();
        int y0 = Math.max(0, (int) Math.ceil(minY)), y1 = Math.min(sh - 1, (int) Math.floor(maxY));
        for (int y = y0; y <= y1; y++) {
            double xl = Double.MAX_VALUE, xr = -Double.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                double[] a = sp[i], b = sp[(i + 1) % n];
                if ((a[1] <= y && b[1] >= y) || (b[1] <= y && a[1] >= y)) {
                    double x = a[1] == b[1] ? Math.min(a[0], b[0]) : a[0] + (b[0] - a[0]) * (y - a[1]) / (b[1] - a[1]);
                    xl = Math.min(xl, x);
                    xr = Math.max(xr, x);
                    if (a[1] == b[1]) {
                        xr = Math.max(xr, Math.max(a[0], b[0]));
                    }
                }
            }
            if (xl > xr) {
                continue;
            }
            int x0 = Math.max(0, (int) Math.floor(xl)), x1 = Math.min(sw, (int) Math.ceil(xr));
            if (x1 > x0) {
                g.fill(x0, y, x1, y + 1, argb);
            }
        }
    }

    /** Chunk-Markierung: gefuellte Boden-Flaechen (Deepslate + deine Hoehe), leichte Waende, dazu die Saeule als Linien. */
    static void chunk(GuiGraphics g, Proj pr, int cx, int cz, int bottomY, int topY, int feetY, int color) {
        if (Cfg.fill) {
            double x0 = cx * 16, z0 = cz * 16, x1 = x0 + 16, z1 = z0 + 16;
            int fillCol = (Cfg.fillAlpha << 24) | (color & 0xFFFFFF);
            int wallCol = (Math.max(8, Cfg.fillAlpha / 3) << 24) | (color & 0xFFFFFF);
            fillQuad(g, pr, new double[][] {{x0, bottomY, z0}, {x1, bottomY, z0}, {x1, bottomY, z1}, {x0, bottomY, z1}}, fillCol);
            fillQuad(g, pr, new double[][] {{x0, feetY, z0}, {x1, feetY, z0}, {x1, feetY, z1}, {x0, feetY, z1}}, fillCol);
            double[][] c = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
            for (int i = 0; i < 4; i++) {
                int j = (i + 1) % 4;
                fillQuad(g, pr, new double[][] {{c[i][0], bottomY, c[i][1]}, {c[j][0], bottomY, c[j][1]}, {c[j][0], topY, c[j][1]}, {c[i][0], topY, c[i][1]}}, wallCol);
            }
        }
        column(g, pr, cx, cz, bottomY, topY, 0xFF000000 | (color & 0xFFFFFF));
    }

    private Gfx() {
    }
}
