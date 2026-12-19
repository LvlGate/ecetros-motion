// SPDX-License-Identifier: GPL-3.0-only
// LvlGate, 2026-12-19. Indexed variant of the Ecetros Motion clip timeline.
package com.ecetros.motion;

import java.util.TreeSet;

/**
 * Shared immutable time index for callers that interpolate their own channel values.
 * Rows are sorted key times, including duplicates. A cursor is a primitive array offset.
 */
public final class Timeline {
    private static final int MAX_INDICES = 1_000_000;
    private final int stride;
    private final float[] times;
    private final int[] offsets;

    public Timeline(float[][] tracks) {
        stride = tracks.length;
        var unique = new TreeSet<Float>();
        for (float[] keys : tracks) {
            float last = Float.NEGATIVE_INFINITY;
            for (float t : keys) {
                if (!Float.isFinite(t) || t < last) throw new IllegalArgumentException("Invalid key order");
                unique.add(t == 0 ? 0f : t);
                last = t;
            }
        }
        if ((unique.size() + 1L) * stride > MAX_INDICES) {
            times = null;
            offsets = null;
            return;
        }
        times = new float[unique.size()];
        int i = 0;
        for (float t : unique) times[i++] = t;
        offsets = new int[(times.length + 1) * stride];
        for (int j = 0; j < stride; j++) {
            float[] keys = tracks[j];
            int next = 0;
            for (i = 0; i < times.length; i++) {
                while (next < keys.length && keys[next] <= times[i]) next++;
                offsets[(i + 1) * stride + j] = next;
            }
        }
    }

    /** Returns -1 for a large clip. In that case use the original channel search. */
    public int cursor(float seconds) {
        if (times == null) return -1;
        if (Float.isNaN(seconds)) seconds = 0;
        int lo = 0, hi = times.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (times[mid] > seconds) hi = mid;
            else lo = mid + 1;
        }
        return lo * stride;
    }

    /** Index of the first key strictly after the sample time. */
    public int next(int cursor, int channel) {
        if (channel < 0 || channel >= stride) throw new IndexOutOfBoundsException(channel);
        return offsets[cursor + channel];
    }
}
