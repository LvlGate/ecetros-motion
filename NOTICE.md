# Provenance and changes

Derived from [Epic Fight](https://github.com/Antikythera-Studios/epicfight), by the Epic Fight Team and contributors. The [upstream credits](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/gradle.properties) list Yesman, Gui, Asan, Wayfarer (aka squoshi), Fori, Ellet and MikihinaSann.

Source branch: `1.21.1-fabric`

Source commit: `866a2a1e4268d0d7897c6a5be4ef1e58e47d7443`

[Upstream source directory](https://github.com/Antikythera-Studios/epicfight/tree/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/src/main/java/yesman/epicfight/api/animation) · [GPL text](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/LICENSE) · [Redistribution terms](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/README.md) · [Asset restrictions](https://github.com/Antikythera-Studios/epicfight/blob/866a2a1e4268d0d7897c6a5be4ef1e58e47d7443/LICENSE-ASSETS)

## 2026-12-19 — LvlGate

- Added Timeline for direct, allocation-free key index lookup with host-side interpolation. This extends the original source snapshot at 7f0b41c.
- Adapted AnimationClip and TransformSheet into generic Java classes. Kept a shared timestamp lookup and per-joint sampling. Replaced destructive resampling with a bounded table of key indices. Added deterministic duplicate-time handling and separate local time sampling.
- Reworked Keyframe as an immutable record. Adapted Pose to immutable sparse maps and caller-supplied blending. The host supplies interpolation instead of bundling the upstream transform, entity and rendering stack.
- Changed the package to com.ecetros.motion and the project name to Ecetros Motion. Added standalone build scripts and synthetic tests.
- No upstream commit history, game resources, native binaries, dependencies, upstream mod metadata or original art are included. No code from the upstream 26.2 branch is included.

For the modifications here that LvlGate has authority to license, LvlGate grants the Epic Fight project a non-exclusive, royalty-free, worldwide license to use, copy, modify and distribute them with attribution to LvlGate. This supplemental grant covers code modifications only. The GNU GPL v3 remains applicable.
