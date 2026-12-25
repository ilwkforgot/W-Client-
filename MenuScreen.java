package client;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final String[] CATEGORIES = {"Combat", "Movement", "Visual", "World", "Utility", "Anti-Cheat Off"};
    private static final int PURPLE = 0xFFC08CFF, PANEL = 0xEE130F1C, ROW_ON = 0xFF2C1F42, ROW = 14, TOP = 24;
    private String search = "";

    public MenuScreen() { super(Text.literal("W+ Client")); }

    private int columnWidth() { return Math.min(100, (width - 8) / CATEGORIES.length); }
    private int columnX(int i) { return (width - columnWidth() * CATEGORIES.length) / 2 + i * columnWidth(); }

    private List<Module> modules(String category) {
        List<Module> out = new ArrayList<>();
        for (Module m : Module.values()) {
            if (m.category.equals(category) && m.label.toLowerCase().contains(search.toLowerCase())) out.add(m);
        }
        return out;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer,
                search.isEmpty() ? "Search modules..." : search, width / 2, 8, 0xFFAAAAAA);

        WPlusClient.drawLogo(ctx, textRenderer, 6, 6);

        int w = columnWidth() - 4;
        for (int i = 0; i < CATEGORIES.length; i++) {
            int x = columnX(i);
            List<Module> list = modules(CATEGORIES[i]);
            ctx.fill(x, TOP, x + w, TOP + 18 + list.size() * ROW, PANEL);
            ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(CATEGORIES[i], w - 8), x + 4, TOP + 4, 0xFFFFFFFF);
            ctx.fill(x, TOP + 15, x + w, TOP + 16, PURPLE);
            int y = TOP + 18;
            for (Module m : list) {
                if (m.on) {
                    ctx.fill(x, y, x + w, y + ROW, ROW_ON);
                    ctx.fill(x + 1, y + 3, x + 3, y + ROW - 3, PURPLE);
                }
                boolean locked = !m.anywhere && client.world != null && !client.isInSingleplayer();
                int color = locked ? 0xFF666666 : m.on ? PURPLE : 0xFFFFFFFF;
                ctx.drawTextWithShadow(textRenderer, textRenderer.trimToWidth(m.label, w - 8), x + 6, y + 3, color);
                y += ROW;
            }
        }

        int hx = width / 2 - 25, hy = height - 22;
        ctx.fill(hx, hy, hx + 50, hy + 16, PANEL);
        ctx.drawCenteredTextWithShadow(textRenderer, "HUD", width / 2, hy + 4,
                WPlusClient.showHud ? PURPLE : 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        if (my >= height - 22 && my < height - 6 && Math.abs(mx - width / 2.0) <= 25) {
            WPlusClient.showHud = !WPlusClient.showHud;
            return true;
        }
        for (int i = 0; i < CATEGORIES.length; i++) {
            int x = columnX(i), y = TOP + 18;
            for (Module m : modules(CATEGORIES[i])) {
                if (mx >= x && mx < x + columnWidth() - 4 && my >= y && my < y + ROW) {
                    m.on = !m.on;
                    return true;
                }
                y += ROW;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean charTyped(CharInput input) {
        search += Character.toString(input.codepoint());
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == 259 && !search.isEmpty()) { // backspace
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
