package com.anticheatdetector.analysis;

import com.anticheatdetector.tracking.PlayerSample;

/** Cálculos contra a hitbox 0,6 x 1,8 (mais margem). */
public final class Geometry {
    private Geometry() {}

    public static float wrap(float deg) {
        deg %= 360;
        return deg >= 180 ? deg - 360 : deg < -180 ? deg + 360 : deg;
    }

    /** Distância do olho do atacante ao ponto mais próximo da hitbox da vítima. */
    public static double reach(PlayerSample a, PlayerSample v) {
        double dx = Math.max(0, Math.abs(a.x - v.x) - 0.4);
        double dz = Math.max(0, Math.abs(a.z - v.z) - 0.4);
        double dy = Math.max(0, Math.max(v.y - 0.1 - a.eyeY(), a.eyeY() - (v.y + 1.9)));
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Diferença horizontal, em graus, entre a mira e o centro do alvo. */
    public static float yawError(PlayerSample a, PlayerSample v) {
        float wanted = (float) Math.toDegrees(Math.atan2(-(v.x - a.x), v.z - a.z));
        return wrap(wanted - a.yaw);
    }

    public static boolean rayHits(PlayerSample a, PlayerSample v, double margin) {
        double yaw = Math.toRadians(a.yaw), pitch = Math.toRadians(a.pitch);
        double[] o = { a.x, a.eyeY(), a.z };
        double[] d = { -Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch) };
        double[] min = { v.x - 0.3 - margin, v.y - margin, v.z - 0.3 - margin };
        double[] max = { v.x + 0.3 + margin, v.y + 1.8 + margin, v.z + 0.3 + margin };
        double near = 0, far = 8;
        for (int i = 0; i < 3; i++) {
            if (Math.abs(d[i]) < 1e-6) {
                if (o[i] < min[i] || o[i] > max[i]) return false;
                continue;
            }
            double t1 = (min[i] - o[i]) / d[i], t2 = (max[i] - o[i]) / d[i];
            near = Math.max(near, Math.min(t1, t2));
            far = Math.min(far, Math.max(t1, t2));
        }
        return near <= far;
    }
}
