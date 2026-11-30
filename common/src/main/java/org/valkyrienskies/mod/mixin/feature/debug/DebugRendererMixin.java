package org.valkyrienskies.mod.mixin.feature.debug;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers;
import org.valkyrienskies.mod.client.debug.renderer.VSShipPositionDebugRenderer;

@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    private boolean enable = true;

    @Inject(method = "render", at = @At("TAIL"))
    private void renderVSDebug(PoseStack poseStack, BufferSource bufferSource, double d, double e, double f,
        CallbackInfo ci) {
        if (!enable)
            return;
        for (VSDebugRenderers renderer : VSDebugRenderers.getEntries()) {
            renderer.getRenderer().render(poseStack, bufferSource, d, e, f);
        }
    }

    @Inject(method = "clear", at = @At("TAIL"))
    private void renderVSDebug(CallbackInfo ci) {
        for (VSDebugRenderers renderer : VSDebugRenderers.getEntries()) {
            renderer.getRenderer().clear();
        }
    }
}
