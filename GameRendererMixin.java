package client.mixin;

import client.Module;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void purple$fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return; // leave the held-item FOV alone
        float fov = cir.getReturnValue();
        if (Module.CUSTOM_FOV.on) fov += 20f;
        if (Module.ZOOM.on) fov /= 4f;
        cir.setReturnValue(fov);
    }
}
