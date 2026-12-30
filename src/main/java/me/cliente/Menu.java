package me.cliente;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class Menu extends Screen {
    public Menu() { super(Component.literal("Alfa Client")); }

    private int left() { return width / 2 - 130; }
    private int top() { return height / 2 - 110; }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left(), y = top();
        g.fill(x - 1, y - 1, x + 261, y + 221, 0xFFFF2040);
        g.fill(x, y, x + 260, y + 220, 0xF00C0C10);
        g.fill(x, y, x + 260, y + 30, 0xFF1A0A10);
        g.text(font, "α  ALFA CLIENT", x + 10, y + 11, 0xFFFF2040);
        for (int i = 0; i < Config.MODULES.length; i++) {
            String m = Config.MODULES[i];
            int cx = x + 8 + (i % 2) * 124, cy = y + 36 + (i / 2) * 24;
            boolean hover = g.mouseX() >= cx && g.mouseX() < cx + 120 && g.mouseY() >= cy && g.mouseY() < cy + 22;
            boolean on = Config.on(m);
            g.fill(cx, cy, cx + 120, cy + 22, hover ? 0xFF2A2A34 : 0xFF18181F);
            g.fill(cx, cy, cx + 3, cy + 22, on ? 0xFFFF2040 : 0xFF555560);
            g.text(font, m, cx + 10, cy + 7, 0xFFFFFFFF);
            g.fill(cx + 92, cy + 7, cx + 112, cy + 15, on ? 0xFFFF2040 : 0xFF44444E);
            int knob = on ? cx + 104 : cx + 92;
            g.fill(knob, cy + 6, knob + 8, cy + 16, 0xFFFFFFFF);
        }
        g.fill(x + 8, y + 204, x + 252, y + 217, 0xFFFF2040);
        g.text(font, "EDITAR HUD", x + 100, y + 207, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        for (int i = 0; i < Config.MODULES.length; i++) {
            int cx = left() + 8 + (i % 2) * 124, cy = top() + 36 + (i / 2) * 24;
            if (e.x() >= cx && e.x() < cx + 120 && e.y() >= cy && e.y() < cy + 22) {
                Config.toggle(Config.MODULES[i]);
                return true;
            }
        }
        if (e.x() >= left() + 8 && e.x() < left() + 252 && e.y() >= top() + 204 && e.y() < top() + 217) {
            minecraft.gui.setScreen(new HudEditor());
            return true;
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
