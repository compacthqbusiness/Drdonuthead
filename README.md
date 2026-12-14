# DrDonut Mobs (Fabric, client-side) — UNTESTED SOURCE

**Status: source only. Not compiled, not run.** The author's sandbox could not reach Fabric/Mojang
servers. Class/method names assume recent Mojang-mapped (unobfuscated) Minecraft and WILL need
adjusting for 26.3 — the first `./gradlew build` will show exactly where.

## Setup
1. Put DrDonut's skin as `src/main/resources/assets/drdonutmobs/textures/skin.png` (64x64).
   (Not included: no access to his skin.) Without it the mod logs an error and does nothing.
2. Fill `loader_version` and `fabric_api_version` in `gradle.properties` from https://fabricmc.net/develop
3. Check `build.gradle` plugin id matches that page for 26.x.
4. `./gradlew build` -> `build/libs/drdonutmobs-1.0.0.jar` -> drop in `.minecraft/mods` with Fabric API.

## Commands
`/head on|off|toggle|status`, `/head exclude <mob>` (toggles, e.g. `/head exclude villager`).
Config: `config/drdonutmobs.json` (`enabled`, `excluded`). Persists across restarts.
Toggling affects existing and new mobs immediately (texture is chosen per frame, cached per texture).

## What works / doesn't (by design of this version)
- Hooks all living-entity renderers in one mixin: vanilla + modded mobs that extend LivingEntityRenderer.
- Models, animations, hitboxes, AI untouched (texture swap only). Client-only; others won't see it.
- 64x64 humanoid-layout mobs map exactly. All other mobs get the skin STRETCHED to their texture size —
  proper per-model UV maps are NOT implemented.
- Non-living entities (boats, minecarts) and mobs with custom render layers (e.g. some overlay/eyes layers) are not retextured.
