package com.movinghorse.wattbar;

/** Monotonic foreground samples, limited by both age and count. */
final class Meter {
    final long[] time = new long[60];
    final double[] power = new double[60];
    int size;
    double mean = Double.NaN, peak = Double.NaN;
    private int source, status;

    // FLC-AN00 reports both current and charge counter in milli-units.
    // Guard against firmware switching back to the standard micro-units.
    static int microamps(String model, int raw, int counter) {
        if ("FLC-AN00".equalsIgnoreCase(model) && counter > 0 && counter <= 6000
                && Math.abs((long)raw) <= 30000) return raw * 1000;
        return raw;
    }

    static double watts(int mv, int ua) {
        if (mv < 2000 || mv > 20000 || Math.abs((long)ua) > 30000000) return Double.NaN;
        return mv * Math.abs((double)ua) / 1e9;
    }

    void add(long now, int plug, int state, double value) {
        if (size > 0 && (source != plug || status != state ||
                now <= time[size-1] || now - time[size-1] > 2500)) size = 0;
        source = plug;
        status = state;
        int remove = 0;
        while (remove < size && (size-remove >= 60 || now-time[remove] >= 60000)) remove++;
        if (remove > 0) {
            size -= remove;
            System.arraycopy(time, remove, time, 0, size);
            System.arraycopy(power, remove, power, 0, size);
        }
        time[size] = now;
        power[size++] = value;
        double sum = 0;
        int count = 0;
        peak = 0;
        for (int i=0; i<size; i++) {
            if (!Double.isFinite(power[i])) continue;
            peak = Math.max(peak, power[i]);
            sum += power[i];
            count++;
        }
        mean = count == 0 ? Double.NaN : sum/count;
        if (count == 0) peak = Double.NaN;
    }
}
