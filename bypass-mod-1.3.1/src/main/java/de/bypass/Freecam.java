package de.bypass;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

/** Freie Kamera durch Waende: dein Spieler steht still, nur die Kamera fliegt (W/A/S/D, Leertaste hoch, Shift runter). */
final class Freecam {
    private static final Minecraft mc = Minecraft.getInstance();
    static boolean on;
    private static Entity cam;
    private static double x, y, z;
    private static float yaw, pitch, savedYaw, savedPitch;
    private static long last;

    static void toggle() {
        if (on) {
            disable();
        } else {
            enable();
        }
    }

    private static void enable() {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            return;
        }
        Vec3 e = p.getEyePosition();
        x = e.x;
        y = e.y;
        z = e.z;
        yaw = savedYaw = p.getYRot();
        pitch = savedPitch = p.getXRot();
        last = System.nanoTime();
        make();
        place();
        on = true;
    }

    static void disable() {
        on = false;
        if (mc.player != null && mc.getCameraEntity() == cam) {
            mc.setCameraEntity(mc.player);
        }
        cam = null;
    }

    private static void make() {
        cam = new EndCrystal(EntityType.END_CRYSTAL, mc.level);
        mc.setCameraEntity(cam);
    }

    private static void place() {
        cam.setPos(x, y - cam.getEyeHeight(), z);
        cam.setYRot(yaw);
        cam.setXRot(pitch);
        cam.setOldPosAndRot();
    }

    private static boolean key(int k) {
        long w = GLFW.glfwGetCurrentContext();
        return w != 0 && GLFW.glfwGetKey(w, k) == GLFW.GLFW_PRESS;
    }

    /** Vor jedem Tick: Bewegungstasten fuer den echten Spieler loeschen. */
    static void preTick() {
        if (!on) {
            return;
        }
        var o = mc.options;
        o.keyUp.setDown(false);
        o.keyDown.setDown(false);
        o.keyLeft.setDown(false);
        o.keyRight.setDown(false);
        o.keyJump.setDown(false);
        o.keyShift.setDown(false);
        o.keySprint.setDown(false);
    }

    static void frame() {
        if (!on) {
            return;
        }
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            on = false;
            cam = null;
            return;
        }
        if (cam == null || cam.level() != mc.level) {
            make();
        } else if (mc.getCameraEntity() != cam) {
            mc.setCameraEntity(cam);
        }
        // Mausbewegung geht an die Kamera, der Spieler behaelt seine Blickrichtung
        yaw += p.getYRot() - savedYaw;
        pitch = Mth.clamp(pitch + (p.getXRot() - savedPitch), -90f, 90f);
        p.setYRot(savedYaw);
        p.setXRot(savedPitch);
        long now = System.nanoTime();
        double dt = Math.min(0.1, (now - last) / 1.0e9);
        last = now;
        if (mc.screen == null) {
            double yr = Math.toRadians(yaw), pr = Math.toRadians(pitch);
            double fx = -Math.sin(yr) * Math.cos(pr), fy = -Math.sin(pr), fz = Math.cos(yr) * Math.cos(pr);
            double rx = -Math.cos(yr), rz = -Math.sin(yr);
            double f = (key(GLFW.GLFW_KEY_W) ? 1 : 0) - (key(GLFW.GLFW_KEY_S) ? 1 : 0);
            double r = (key(GLFW.GLFW_KEY_D) ? 1 : 0) - (key(GLFW.GLFW_KEY_A) ? 1 : 0);
            double u = (key(GLFW.GLFW_KEY_SPACE) ? 1 : 0) - (key(GLFW.GLFW_KEY_LEFT_SHIFT) ? 1 : 0);
            double vx = fx * f + rx * r, vy = fy * f + u, vz = fz * f + rz * r;
            double len = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (len > 0) {
                double s = Cfg.freecamSpeed * dt / len;
                x += vx * s;
                y += vy * s;
                z += vz * s;
            }
        }
        place();
    }

    private Freecam() {
    }
}
