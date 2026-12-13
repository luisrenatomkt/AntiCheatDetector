package com.anticheatdetector.analysis;

public final class Stats {
    private Stats() {}

    public static double mean(double[] v, int n) {
        double s = 0;
        for (int i = 0; i < n; i++) s += v[i];
        return n == 0 ? 0 : s / n;
    }

    public static double stdDev(double[] v, int n) {
        double m = mean(v, n), s = 0;
        for (int i = 0; i < n; i++) s += (v[i] - m) * (v[i] - m);
        return n == 0 ? 0 : Math.sqrt(s / n);
    }
}
