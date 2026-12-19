// SPDX-License-Identifier: GPL-3.0-only
package com.ecetros.motion;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

public final class MotionTest {
    private static final TransformSheet.Curve<Float> LINEAR = (a, b, c, d, t) -> b + (c - b) * t;

    private static void equal(float expected, float actual) {
        if (Float.compare(expected, actual) != 0) throw new AssertionError(expected + " != " + actual);
    }

    private static void reject(Runnable operation) {
        try { operation.run(); } catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected invalid input to be rejected");
    }

    public static void main(String[] args) {
        var x = new TransformSheet<>(List.of(new Keyframe<>(0f, 0f), new Keyframe<>(2f, 4f)), LINEAR);
        var y = new TransformSheet<>(List.of(new Keyframe<>(1f, 5f), new Keyframe<>(1f, 8f),
                new Keyframe<>(3f, 16f)), (a,b,c,d,t) -> b + (c-b)*t*t);
        var z = new TransformSheet<>(List.of(new Keyframe<>(2f, 7f)), LINEAR);
        var clip = new AnimationClip<>(3, Map.of("x", x, "y", y, "z", z));
        equal(2, clip.sample(1).joints().get("x"));
        equal(5, clip.sampleLocal(-1).joints().get("y"));
        equal(8, clip.sample(1).joints().get("y"));
        equal(10, clip.sample(-1).joints().get("y"));
        equal(0, clip.sample(Float.NaN).joints().get("x"));
        equal(7, clip.sample(99).joints().get("z"));
        if (!new AnimationClip<>(0, Map.of()).sample(0).joints().isEmpty()) throw new AssertionError();

        var random = new Random(13);
        for (int i = 0; i < 10_000; i++) {
            float t = random.nextFloat() * 6f - 1f;
            var pose = clip.sampleLocal(t);
            equal(x.sample(t), pose.joints().get("x"));
            equal(y.sample(t), pose.joints().get("y"));
        }
        var blend = new Pose<>(Map.of("a", 4f)).blend(new Pose<>(Map.of("b", 8f)), .25f,
                0f, (from, to, weight) -> from + (to - from) * weight);
        equal(3, blend.joints().get("a"));
        equal(2, blend.joints().get("b"));
        reject(() -> new Keyframe<>(Float.NaN, 1f));
        reject(() -> new TransformSheet<>(List.of(), LINEAR));
        reject(() -> new TransformSheet<>(List.of(new Keyframe<>(2, 1f), new Keyframe<>(0, 4f)), LINEAR));
        var large = new TransformSheet<>(IntStream.range(0, 1000)
                .mapToObj(i -> new Keyframe<>((float)i, (float)i)).toList(), LINEAR);
        var tracks = new java.util.HashMap<String, TransformSheet<Float>>();
        for (int i = 0; i < 1000; i++) tracks.put("joint" + i, large);
        equal(100.5f, new AnimationClip<>(999, tracks).sample(100.5f).joints().get("joint3"));
        System.out.println("PASS: clip, cut, sparse blend, validation, bounded fallback, 10000 timeline comparisons");
    }
}
