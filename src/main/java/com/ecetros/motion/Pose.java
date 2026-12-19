// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Epic Fight by the Epic Fight Team and contributors.
// Modified by LvlGate on 2026-12-19. See NOTICE.md for the pinned source and changes.
package com.ecetros.motion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;

/** A snapshot of joint values, with sparse blending against a supplied rest value. */
public record Pose<T>(Map<String, T> joints) {
    public Pose { joints = Map.copyOf(joints); }

    @FunctionalInterface
    public interface Mixer<T> { T mix(T from, T to, float weight); }

    public Pose<T> blend(Pose<T> target, float weight, T rest, Mixer<T> mixer) {
        Objects.requireNonNull(rest);
        Objects.requireNonNull(mixer);
        if (!Float.isFinite(weight)) throw new IllegalArgumentException("Invalid weight");
        var names = new HashSet<>(joints.keySet());
        names.addAll(target.joints.keySet());
        var result = new HashMap<String, T>();
        float t = Math.clamp(weight, 0f, 1f);
        for (String name : names) {
            result.put(name, mixer.mix(joints.getOrDefault(name, rest),
                    target.joints.getOrDefault(name, rest), t));
        }
        return new Pose<>(result);
    }
}
