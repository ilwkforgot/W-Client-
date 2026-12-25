package client.mixin;

import client.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @Inject(method = "hasOutline", at = @At("HEAD"), cancellable = true)
    private void purple$esp(Entity e, CallbackInfoReturnable<Boolean> cir) {
        MinecraftClient mc = (MinecraftClient) (Object) this;
        if (e == mc.player) return;
        if ((e instanceof PlayerEntity && Module.PLAYER_ESP.active(mc))
                || (e instanceof MobEntity && Module.MOB_ESP.active(mc))
                || (e instanceof ItemEntity && Module.ITEM_OUTLINER.active(mc))) {
            cir.setReturnValue(true);
        }
    }
}
