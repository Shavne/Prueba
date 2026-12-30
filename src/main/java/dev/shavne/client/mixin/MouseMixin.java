package dev.shavne.client.mixin;

import dev.shavne.client.Clicks;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void vortex$click(long window, int button, int action, int mods, CallbackInfo ci) {
        if (button == 0 && action == 1) Clicks.add();
    }
}
