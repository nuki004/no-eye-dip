# No Eye Dip

**Stops your camera from sinking when you sneak.** A tiny client-side Fabric mod for Minecraft 1.21.11.

[中文说明](README_zh.md)

When you crouch in vanilla, your hitbox shrinks to `0.6 × 1.5` and your eye height drops from `1.62` to `1.27`, so the first-person camera dives toward the ground. This mod keeps the eye height at `1.62` while sneaking — hitbox, sneaking mechanics and server-side checks are untouched.

## Features

- Camera stays at standing height while sneaking, with no jarring transition in either direction
- Crosshair raycast stays aligned with what you actually see (no "see it but can't hit it")
- Hitbox remains the vanilla `0.6 × 1.5`, so nothing about movement or collision changes
- Client-side only — works on any server, no Fabric API required
- One class, one mixin, ~3 KB

## Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) `0.16+` for Minecraft `1.21.11`.
2. Drop `no-eye-dip-1.0.0.jar` into `.minecraft/mods`.
3. Launch and sneak — the view no longer dips.

## How it works

In `PlayerLikeEntity.POSE_DIMENSIONS`, the crouching pose is defined as:

```
0.6 × 1.5, eye height 1.27
```

`Entity#reinitDimensions()` copies that eye height into `standingEyeHeight`, and `Camera#updateEyeHeight()` smoothly lerps the camera Y toward `Entity#getStandingEyeHeight()` every frame. That is the dip you see.

The mod injects at the tail of `PlayerLikeEntity#getBaseDimensions(EntityPose)`. When the pose is `CROUCHING` and the entity is a `PlayerEntity`, it returns the same dimensions with the eye height scaled back to its standing value. Width, height, attachments and the `fixed` flag are preserved, so:

- the camera has nothing to lerp down to
- `Entity#getEyeHeight(pose)`, `getEyeY()` and eye-based raycasts all stay consistent
- the collision box is untouched

## Tweaking

Want a *smaller* dip instead of none? Lower the ratio in `PlayerLikeEntityMixin`:

```java
float standingEyeHeight = 1.62F / 1.27F * crouching.eyeHeight();
```

For example `1.45F / 1.27F` keeps a subtle dip of about 10 cm.

## Building

Requires **JDK 25** (Loom 1.19.6 refuses to load on older JVMs) and Gradle 9.x — the wrapper handles Gradle. The produced jar targets Java 21.

```bash
./gradlew build
# output: build/libs/no-eye-dip-1.0.0.jar
```

Built against Loom `1.19.6`, Yarn `1.21.11+build.6`, Fabric Loader `0.20.1`.

## Project layout

```
src/main/java/cc/noeyedip/mixin/PlayerLikeEntityMixin.java   # all the logic
src/main/resources/fabric.mod.json
src/main/resources/noeyedip.mixins.json
src/main/resources/assets/noeyedip/icon.png
```

## License

[MIT](LICENSE)
