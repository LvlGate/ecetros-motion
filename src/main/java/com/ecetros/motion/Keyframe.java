// SPDX-License-Identifier: GPL-3.0-only
// Adapted from Epic Fight by the Epic Fight Team and contributors.
// Modified by LvlGate on 2026-12-19. See NOTICE.md for the pinned source and changes.
package com.ecetros.motion;

import java.util.Objects;

/** A timestamp in seconds and a caller-owned immutable value. */
public record Keyframe<T>(float time, T value) {
    public Keyframe {
        if (!Float.isFinite(time) || time < 0) throw new IllegalArgumentException("Invalid key time");
        if (time == 0) time = 0; // Canonicalize negative zero for sorted timelines.
        Objects.requireNonNull(value);
    }
}
