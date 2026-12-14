# DrDonut Mobs (Fabric, client-side) — UNTESTED SOURCE

**Status: source only. Not compiled, not run.** Class/method names follow the recent Mojang-mapped,
collector-based renderer API and WILL likely need small fixes for 26.3 — the first `./gradlew build`
shows exactly where (`FaceLayer.java` and the registration line in `DrDonutMobs.java`).

## What it does
Draws a high-res face image (`src/main/resources/assets/drdonutmobs/textures/face.png`, 512x512,
rounded edges) on the front of EVERY living mob's head area as a smooth quad — not pixel art, not
tied to each mob's texture layout, so it works on vanilla and modded mobs. Mob models, animations,
hitboxes and AI are untouched. Swap `face.png` for any square PNG (transparent corners OK).

## Setup
1. Fill `loader_version` and `fabric_api_version` in `gradle.properties` from https://fabricmc.net/develop
2. Check the plugin line in `build.gradle` matches that page for 26.x.
3. `./gradlew build` -> `build/libs/drdonutmobs-1.0.0.jar` -> `.minecraft/mods` with Fabric API.

## Commands
`/head on|off|toggle|status`, `/head exclude <mob>` (toggles, e.g. `/head exclude villager`).
Takes effect on existing and new mobs immediately.

## Config (`config/drdonutmobs.json`)
`enabled`, `excluded` (list like `"minecraft:villager"`), `faceSize` (x hitbox width, default 1.0),
`faceHeight` (0-1 of mob height, default 0.82), `faceOffset` (blocks in front, default 0.02).
Placement is based on each mob's hitbox, so tweak these if some mobs look off.

## Limits (honest)
- Client-only: other players don't see it.
- The face is placed from hitbox size, not the real head bone, so on odd shapes (spiders, ghasts,
  slimes, fish, dragons, bosses) it may float slightly off the head — tune with the config.
- It's a flat quad (looks 3D as you walk around because it sits on the mob, but is paper-thin).
- Source photo is only ~150px of face; it's smoothed up to 512x512, but real detail needs a bigger photo.
- Non-"living entity" renderers (boats, minecarts, item frames) are not covered.
