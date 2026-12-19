// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Epic Fight by the Epic Fight Team and contributors.
// Modified by LvlGate on 2026-12-19. See NOTICE.md for the pinned source and changes.
package com.ecetros.motion;

import java.util.List;
import java.util.Objects;

/** Ordered keyframes for one joint or channel. Equal timestamps represent cuts. */
public final class TransformSheet<T> {
    @FunctionalInterface
    public interface Curve<T> {
        T interpolate(T before, T from, T to, T after, float fraction);
    }

    private final List<Keyframe<T>> frames;
    private final Curve<T> curve;

    public TransformSheet(List<Keyframe<T>> frames, Curve<T> curve) {
        this.frames = List.copyOf(frames);
        this.curve = Objects.requireNonNull(curve);
        if (frames.isEmpty()) throw new IllegalArgumentException("Empty track");
        for (int i = 1; i < frames.size(); i++) {
            if (time(i) < time(i - 1)) throw new IllegalArgumentException("Unsorted track");
        }
    }

    public List<Keyframe<T>> frames() { return frames; }
    private float time(int i) { return frames.get(i).time(); }
    private T value(int i) { return frames.get(i).value(); }

    // Upper bound keeps the last key at a discontinuity.
    int firstAfter(float seconds) {
        int begin = 0, end = frames.size();
        while (begin < end) {
            int mid = begin + (end - begin) / 2;
            if (time(mid) > seconds) end = mid;
            else begin = mid + 1;
        }
        return begin;
    }

    T sample(float seconds, int next) {
        if (next == 0) return value(0);
        if (next == frames.size()) return value(next - 1);
        int prev = next - 1;
        float span = time(next) - time(prev);
        float delta = Math.clamp((seconds - time(prev)) / span, 0f, 1f);
        return curve.interpolate(value(Math.max(0, prev - 1)), value(prev),
                value(next), value(Math.min(next + 1, frames.size() - 1)), delta);
    }

    public T sample(float seconds) {
        if (Float.isNaN(seconds)) seconds = 0;
        return sample(seconds, firstAfter(seconds));
    }
}
