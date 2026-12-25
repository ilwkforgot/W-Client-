package client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class WPlusClient implements ClientModInitializer {
    public static boolean showHud = true;

    /** "W" followed by a plus emblem. */
    public static void drawLogo(net.minecraft.client.gui.DrawContext ctx,
                                net.minecraft.client.font.TextRenderer font, int x, int y) {
        ctx.drawTextWithShadow(font, "W", x, y + 1, 0xFFFFFFFF);
        ctx.fill(x + 11, y, x + 14, y + 9, 0xFFC08CFF);   // upright bar
        ctx.fill(x + 8, y + 3, x + 17, y + 6, 0xFFC08CFF); // cross bar
    }

    @Override
    public void onInitializeClient() {
        KeyBinding open = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Open menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("wplusclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.wasPressed()) mc.setScreen(new MenuScreen());
            Features.tick(mc);
        });

        HudElementRegistry.addLast(Identifier.of("wplusclient", "hud"), (ctx, tickCounter) -> {
            var mc = net.minecraft.client.MinecraftClient.getInstance();
            if (Module.CROSSHAIR.on) {
                int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
                ctx.fill(cx - 6, cy, cx + 7, cy + 1, 0xFFC08CFF);
                ctx.fill(cx, cy - 6, cx + 1, cy + 7, 0xFFC08CFF);
            }
            if (!showHud) return;
            WPlusClient.drawLogo(ctx, mc.textRenderer, 4, 4);
            int y = 18;
            for (Module m : Module.values()) {
                if (!m.active(mc)) continue;
                ctx.drawTextWithShadow(mc.textRenderer, m.label, 4, y, 0xFFC08CFF);
                y += 10;
            }
            if (Module.WEATHER_NOTIFIER.on && mc.world != null) {
                String sky = mc.world.isThundering() ? "Thunder" : mc.world.isRaining() ? "Rain" : "Clear";
                ctx.drawTextWithShadow(mc.textRenderer, "Weather: " + sky, 4, y, 0xFFFFFFFF);
            }
        });

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> BoxEsp.render());
    }
}
