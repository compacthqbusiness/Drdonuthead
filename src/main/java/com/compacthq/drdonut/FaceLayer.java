package com.compacthq.drdonut;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Draws the high-res face image as a quad on the front of EVERY living mob, independent of the
 * mob's own texture layout (so it works on vanilla and modded mobs alike). Models, hitboxes and
 * behaviour are untouched. One quad per mob, one shared 512x512 texture -> negligible cost.
 *
 * UNVERIFIED against 26.3: the submit(...) signature and the vertex-builder calls follow the
 * 1.21.9+ collector-based renderer API and may need small adjustments on first build.
 */
public class FaceLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier FACE = Identifier.fromNamespaceAndPath(DrDonutMobs.ID, "textures/face.png");

    public FaceLayer(RenderLayerParent<S, M> parent) { super(parent); }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
        if (!Config.enabled || state.isInvisible) return;
        if (state.entityType != null
                && Config.excluded.contains(BuiltInRegistries.ENTITY_TYPE.getKey(state.entityType).toString())) return;

        float w = state.boundingBoxWidth, h = state.boundingBoxHeight;
        // Face size: follows hitbox width, but never tiny on thin mobs nor bigger than the mob is tall.
        float s = (float) Math.min(Math.max(w * Config.faceSize, h * 0.35), h * 0.9);
        // Layer space is vertically flipped and origin sits 1.501 above the feet: up is -Y, front is -Z.
        float cy = 1.501f - (float) (h * Config.faceHeight);
        float z = -(w * 0.5f) - (float) Config.faceOffset;
        float half = s * 0.5f;

        collector.submitCustomGeometry(pose, RenderTypes.entityCutoutNoCull(FACE), (entry, vc) -> {
            // viewer's right = +X, down = +Y (v increases downward)
            vertex(vc, entry, -half, cy - half, z, 0f, 0f, light);
            vertex(vc, entry, -half, cy + half, z, 0f, 1f, light);
            vertex(vc, entry,  half, cy + half, z, 1f, 1f, light);
            vertex(vc, entry,  half, cy - half, z, 1f, 0f, light);
        });
    }

    private static void vertex(com.mojang.blaze3d.vertex.VertexConsumer vc, PoseStack.Pose p,
                               float x, float y, float z, float u, float v, int light) {
        vc.addVertex(p, x, y, z).setColor(-1).setUv(u, v)
          .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0f, 0f, -1f);
    }
}
