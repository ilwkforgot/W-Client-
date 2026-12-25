package client;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;

public final class Features {
    private static boolean jumpWasDown, sprintHeld, walkHeld, flying, stepSet, jumpSet, lit;

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.world == null) {
            flying = stepSet = jumpSet = lit = false;
            return;
        }

        if (Module.COORD_SNAPPER.on) { // one click copies, then switches off
            String pos = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
            mc.keyboard.setClipboard(pos);
            p.sendMessage(net.minecraft.text.Text.literal("Copied " + pos), true);
            Module.COORD_SNAPPER.on = false;
        }

        // Keys held by the mod are released once when the module turns off.
        if (Module.TOGGLE_SPRINT.active(mc)) { mc.options.sprintKey.setPressed(true); sprintHeld = true; }
        else if (sprintHeld) { mc.options.sprintKey.setPressed(false); sprintHeld = false; }
        if (Module.AUTO_WALK.active(mc)) { mc.options.forwardKey.setPressed(true); walkHeld = true; }
        else if (walkHeld) { mc.options.forwardKey.setPressed(false); walkHeld = false; }

        if (Module.FULLBRIGHT.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            lit = true;
        } else if (lit) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            lit = false;
        }

        boolean step = Module.STEP.active(mc);
        if (step != stepSet) {
            p.getAttributeInstance(EntityAttributes.STEP_HEIGHT).setBaseValue(step ? 1.25 : 0.6);
            stepSet = step;
        }
        boolean high = Module.HIGH_JUMP.active(mc);
        if (high != jumpSet) {
            p.getAttributeInstance(EntityAttributes.JUMP_STRENGTH).setBaseValue(high ? 0.8 : 0.42);
            jumpSet = high;
        }

        if (Module.FLIGHT.active(mc)) {
            p.getAbilities().allowFlying = true;
            flying = true;
        } else if (flying) {
            boolean creative = p.isCreative() || p.isSpectator();
            p.getAbilities().allowFlying = creative;
            if (!creative) p.getAbilities().flying = false;
            flying = false;
        }

        boolean jump = mc.options.jumpKey.isPressed();
        boolean jumpPressed = jump && !jumpWasDown;
        jumpWasDown = jump;

        Vec3d v = p.getVelocity();
        if (Module.AIR_JUMP.active(mc) && jumpPressed && !p.isOnGround()) {
            p.setVelocity(v.x, 0.42, v.z);
        }
        if (Module.LONG_JUMP.active(mc) && jumpPressed && p.isOnGround()) {
            double yaw = Math.toRadians(p.getYaw());
            p.setVelocity(-Math.sin(yaw) * 0.9, p.getVelocity().y, Math.cos(yaw) * 0.9);
        }
        v = p.getVelocity();
        if (Module.SPIDER.active(mc) && p.horizontalCollision) p.setVelocity(v.x, 0.2, v.z);
        v = p.getVelocity();
        if (Module.FAST_CLIMB.active(mc) && p.isClimbing() && p.horizontalCollision) p.setVelocity(v.x, 0.35, v.z);
        v = p.getVelocity();
        if (Module.JESUS.active(mc) && p.isTouchingWater() && !p.isSneaking()) p.setVelocity(v.x, 0.11, v.z);

        boolean moving = forward(mc) != 0 || sideways(mc) != 0;
        v = p.getVelocity();
        if (Module.WATER_SPEED.active(mc) && p.isTouchingWater() && moving) {
            setHorizontal(mc, p, 0.35);
        } else if (Module.MOVEMENT_SPEED.active(mc) && p.isOnGround() && moving) {
            setHorizontal(mc, p, 0.5);
        }

        if (Module.ELYTRA_FLY.active(mc) && p.isGliding() && mc.options.forwardKey.isPressed()) {
            p.setVelocity(p.getRotationVector().multiply(1.2));
        }

        Entity ride = p.getVehicle();
        if (Module.BOAT_FLY.active(mc) && ride != null && isBoat(ride)) {
            Vec3d b = ride.getVelocity();
            ride.setVelocity(b.x, jump ? 0.4 : 0.0, b.z);
        }

        if (Module.NO_FALL.active(mc) && p.fallDistance > 2f) {
            p.networkHandler.sendPacket(new PlayerMoveC2SPacket.OnGroundOnly(true, p.horizontalCollision));
        }

        if (Module.AUTO_TOTEM.active(mc)) autoTotem(mc, p);
        if (Module.AUTO_TOOL.active(mc)) autoTool(mc, p);
    }

    private static boolean isBoat(Entity e) {
        String key = e.getType().getTranslationKey();
        return key.contains("boat") || key.contains("raft");
    }

    private static float forward(MinecraftClient mc) {
        return (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
    }

    private static float sideways(MinecraftClient mc) {
        return (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
    }

    /** Sets speed in the direction of the movement keys. */
    private static void setHorizontal(MinecraftClient mc, ClientPlayerEntity p, double speed) {
        float f = forward(mc), s = sideways(mc);
        double len = Math.sqrt(f * f + s * s);
        double yaw = Math.toRadians(p.getYaw());
        double x = (s * Math.cos(yaw) - f * Math.sin(yaw)) / len;
        double z = (f * Math.cos(yaw) + s * Math.sin(yaw)) / len;
        p.setVelocity(x * speed, p.getVelocity().y, z * speed);
    }

    private static void autoTotem(MinecraftClient mc, ClientPlayerEntity p) {
        if (mc.currentScreen != null || p.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;
        for (int i = 0; i < 36; i++) {
            if (!p.getInventory().getStack(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? 36 + i : i;
            mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, 40, SlotActionType.SWAP, p);
            return;
        }
    }

    private static void autoTool(MinecraftClient mc, ClientPlayerEntity p) {
        if (!mc.options.attackKey.isPressed() || !(mc.crosshairTarget instanceof BlockHitResult hit)) return;
        BlockState state = mc.world.getBlockState(hit.getBlockPos());
        if (state.isAir()) return;
        int best = p.getInventory().getSelectedSlot();
        float speed = p.getInventory().getStack(best).getMiningSpeedMultiplier(state);
        for (int i = 0; i < 9; i++) {
            float s = p.getInventory().getStack(i).getMiningSpeedMultiplier(state);
            if (s > speed) { speed = s; best = i; }
        }
        p.getInventory().setSelectedSlot(best);
    }
}
