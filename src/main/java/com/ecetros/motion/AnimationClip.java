// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Epic Fight by the Epic Fight Team and contributors.
// Modified by LvlGate on 2026-12-19. See NOTICE.md for the pinned source and changes.
package com.ecetros.motion;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeSet;

/** One shared time lookup per pose. Baking stores indices, preserving the original curves. */
public final class AnimationClip<T> {
    private static final int MAX_INDICES = 1_000_000;
    private final float duration;
    private final Map<String, TransformSheet<T>> tracks;
    private final float[] times;
    private final Map<String, int[]> offsets = new LinkedHashMap<>();

    public AnimationClip(float duration, Map<String, TransformSheet<T>> tracks) {
        if (!Float.isFinite(duration) || duration < 0) throw new IllegalArgumentException("Invalid duration");
        this.duration = duration;
        this.tracks = Map.copyOf(tracks);
        var timestamps = new TreeSet<Float>();
        for (var sheet : this.tracks.values()) {
            for (var key : sheet.frames()) timestamps.add(key.time());
        }
        if ((long) (timestamps.size() + 1) * tracks.size() > MAX_INDICES) {
            times = new float[0];
            return;
        }
        times = new float[timestamps.size()];
        int i = 0;
        for (float time : timestamps) times[i++] = time;
        this.tracks.forEach((name, sheet) -> {
            int[] indices = new int[times.length + 1];
            for (int j = 0; j < times.length; j++) indices[j + 1] = sheet.firstAfter(times[j]);
            offsets.put(name, indices);
        });
    }

    /** Negative time is relative to the end. A host with a playback clock can use sampleLocal. */
    public Pose<T> sample(float seconds) {
        return sampleLocal(seconds < 0 ? duration + seconds : seconds);
    }

    public Pose<T> sampleLocal(float time) {
        float seconds = Float.isNaN(time) ? 0 : time;
        int begin = 0, end = times.length;
        while (begin < end) {
            int mid = begin + (end - begin) / 2;
            if (times[mid] > seconds) end = mid;
            else begin = mid + 1;
        }
        var result = new LinkedHashMap<String, T>();
        for (var entry : tracks.entrySet()) {
            var sheet = entry.getValue();
            int[] indices = offsets.get(entry.getKey());
            result.put(entry.getKey(), indices == null ? sheet.sample(seconds)
                    : sheet.sample(seconds, indices[begin]));
        }
        return new Pose<>(result);
    }
}
