package me.cliente;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditor extends Screen {
    private static final String[] KEYS = {"info", "teclas", "pvp", "armadura"};
    private String drag;

    public HudEditor() { super(Component.literal("Editar HUD")); }

    private int baseX(String k) {
        return switch (k) { case "pvp" -> width - 46; case "armadura" -> width / 2 + 100; default -> 4; };
    }

    private int baseY(String k) {
        return switch (k) { case "teclas" -> 130; case "armadura" -> height - 20; default -> 4; };
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        g.text(font, "Arrastra los cuadros rojos. Esc para guardar.", width / 2 - 110, height / 2, 0xFFFFFFFF);
        for (String k : KEYS) {
            int x = baseX(k) + Config.pos(k), y = baseY(k) + Config.pos(k + "y");
            g.fill(x, y, x + 40, y + 14, 0xC0FF2040);
            g.text(font, k, x + 2, y + 3, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        for (String k : KEYS) {
            int x = baseX(k) + Config.pos(k), y = baseY(k) + Config.pos(k + "y");
            if (e.x() >= x && e.x() < x + 40 && e.y() >= y && e.y() < y + 14) {
                drag = k;
                return true;
            }
        }
        drag = null;
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (drag == null) return false;
        Config.move(drag, (int) e.x() - 20 - baseX(drag), (int) e.y() - 7 - baseY(drag));
        return true;
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
