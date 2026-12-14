package com.compacthq.drdonut;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import java.util.*;

/**
 * Builds ONE cached replacement texture per original mob texture, sized to match it.
 * - 64x64 originals (humanoid layout: zombie, skeleton, piglin, player-like): skin is used 1:1,
 *   so head/body/limbs line up exactly.
 * - Other sizes: the skin is nearest-neighbour scaled to the original size (STRETCHED, not
 *   model-aware). Per-model UV maps are NOT implemented yet.
 */
public final class SkinTextures {
    private static final Identifier SKIN = Identifier.fromNamespaceAndPath(DrDonutMobs.ID, "textures/skin.png");
    private static final Map<Identifier, Identifier> CACHE = new HashMap<>();
    private static NativeImage skin;
    private static boolean failed;

    public static Identifier replace(Identifier original) {
        if (failed) return null;
        Identifier hit = CACHE.get(original);
        if (hit != null) return hit;
        try {
            if (skin == null) {
                var res = Minecraft.getInstance().getResourceManager().getResourceOrThrow(SKIN);
                try (var in = res.open()) { skin = NativeImage.read(in); }
            }
            int w = 64, h = 64;
            var orig = Minecraft.getInstance().getResourceManager().getResource(original);
            if (orig.isPresent()) try (var in = orig.get().open(); NativeImage o = NativeImage.read(in)) { w = o.getWidth(); h = o.getHeight(); }
            NativeImage out = new NativeImage(w, h, false);
            for (int y = 0; y < h; y++) for (int x = 0; x < w; x++)
                out.setPixel(x, y, skin.getPixel(x * skin.getWidth() / w, y * skin.getHeight() / h));
            Identifier id = Identifier.fromNamespaceAndPath(DrDonutMobs.ID, "gen/" + original.getNamespace() + "/" + original.getPath().replace('/', '_'));
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> id.toString(), out));
            CACHE.put(original, id);
            return id;
        } catch (Exception e) {
            failed = true;
            DrDonutMobs.LOG.error("Missing/invalid assets/drdonutmobs/textures/skin.png - transformation disabled", e);
            return null;
        }
    }
}
