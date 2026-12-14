package com.compacthq.drdonut.mixin;

import com.compacthq.drdonut.*;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** UNVERIFIED against 26.3: method name/signature and RenderType factory may differ. Check on first build. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true, require = 0)
    private void drdonut$swap(LivingEntityRenderState state, boolean visible, boolean translucent, boolean glowing,
                              CallbackInfoReturnable<RenderType> cir) {
        if (!Config.enabled) return;
        if (state.entityType != null && Config.excluded.contains(BuiltInRegistries.ENTITY_TYPE.getKey(state.entityType).toString())) return;
        Identifier orig = ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) (Object) this).getTextureLocation(state);
        Identifier repl = SkinTextures.replace(orig);
        if (repl != null) cir.setReturnValue(RenderTypes.entityCutoutNoCull(repl));
    }
}
