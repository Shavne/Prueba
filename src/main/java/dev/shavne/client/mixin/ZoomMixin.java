package dev.shavne.client.mixin;

import dev.shavne.client.Config;
import dev.shavne.client.VortexClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void vortex$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (changing && Config.data.zoom && VortexClient.zoomKey.isPressed())
            cir.setReturnValue(cir.getReturnValue() / Config.data.zoomFactor);
    }
}
