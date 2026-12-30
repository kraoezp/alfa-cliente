package me.cliente;

import java.util.ArrayDeque;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static void draw(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        long now = System.currentTimeMillis();
        boolean l = mc.options.keyAttack.isDown(), r = mc.options.keyUse.isDown();
        if (l && !wasLeft) LEFT.add(now);
        if (r && !wasRight) RIGHT.add(now);
        wasLeft = l;
        wasRight = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();

        begin(g, "info");
        int y = 4;
        y = line(g, "ALFA CLIENT", y);
        if (Config.on("Ping") && mc.getConnection() != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) y = line(g, "Ping: " + info.getLatency() + " ms", y);
        }
        if (Config.on("FPS")) y = line(g, "FPS: " + mc.getFps(), y);
        if (Config.on("Coordenadas")) y = line(g, String.format("XYZ: %.1f / %.1f / %.1f",
            mc.player.getX(), mc.player.getY(), mc.player.getZ()), y);
        if (Config.on("CPS")) y = line(g, "CPS: " + LEFT.size() + " | " + RIGHT.size(), y);
        if (Config.on("Reloj")) y = line(g, java.time.LocalTime.now().format(
            java.time.format.DateTimeFormatter.ofPattern("HH:mm")), y);
        if (Config.on("Direccion")) y = line(g, "Mirando: " + mc.player.getDirection().getName(), y);
        if (Config.on("Memoria")) {
            Runtime rt = Runtime.getRuntime();
            y = line(g, "RAM: " + (rt.totalMemory() - rt.freeMemory()) / 1048576 + " MB", y);
        }
        if (Config.on("Pociones")) for (var e : mc.player.getActiveEffects()) {
            y = line(g, e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1)
                + (e.isInfiniteDuration() ? "" : " (" + e.getDuration() / 20 + "s)"), y);
        }
        g.pose().popMatrix();
        begin(g, "teclas");
        if (Config.on("Teclas")) {
            y = 130;
            key(g, mc.options.keyUp, "W", 26, y, 20);
            key(g, mc.options.keyLeft, "A", 4, y + 22, 20);
            key(g, mc.options.keyDown, "S", 26, y + 22, 20);
            key(g, mc.options.keyRight, "D", 48, y + 22, 20);
            key(g, mc.options.keyJump, "---", 4, y + 44, 64);
        }
        g.pose().popMatrix();
        begin(g, "pvp");
        if (Config.on("PvP")) pvp(g, mc);
        g.pose().popMatrix();
        begin(g, "armadura");
        if (Config.on("Armadura")) armor(g, mc);
        g.pose().popMatrix();
        if (Config.on("Mira") && mc.options.getCameraType().isFirstPerson()) {
            int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
            g.fill(cx - 7, cy, cx - 3, cy + 1, 0xFFFF2040);
            g.fill(cx + 4, cy, cx + 8, cy + 1, 0xFFFF2040);
            g.fill(cx, cy - 7, cx + 1, cy - 3, 0xFFFF2040);
            g.fill(cx, cy + 4, cx + 1, cy + 8, 0xFFFF2040);
        }
    }

    private static void begin(GuiGraphicsExtractor g, String k) {
        g.pose().pushMatrix();
        g.pose().translate(Config.pos(k), Config.pos(k + "y"));
    }

    // Contadores de objetos clave para Crystal PvP y BoxPvP
    private static void pvp(GuiGraphicsExtractor g, Minecraft mc) {
        Item[] items = {Items.TOTEM_OF_UNDYING, Items.END_CRYSTAL, Items.OBSIDIAN,
            Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE};
        var inv = mc.player.getInventory();
        int y = 4, x = g.guiWidth() - 46;
        for (Item item : items) {
            int n = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (s.is(item)) n += s.getCount();
            }
            g.fill(x, y, x + 42, y + 18, 0x90101014);
            g.fill(x + 40, y, x + 42, y + 18, 0xFFFF2040);
            g.item(new ItemStack(item), x + 2, y + 1);
            g.text(mc.font, String.valueOf(n), x + 21, y + 5, n == 0 ? 0xFFFF5555 : 0xFFFFFFFF);
            y += 20;
        }
    }

    private static void armor(GuiGraphicsExtractor g, Minecraft mc) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        int x = g.guiWidth() / 2 + 100, y = g.guiHeight() - 20;
        for (EquipmentSlot slot : slots) {
            ItemStack s = mc.player.getItemBySlot(slot);
            if (s.isEmpty()) continue;
            g.item(s, x, y);
            if (s.getMaxDamage() > 0) {
                int pct = 100 * (s.getMaxDamage() - s.getDamageValue()) / s.getMaxDamage();
                g.text(mc.font, pct + "%", x - 2, y - 10, pct < 25 ? 0xFFFF4040 : 0xFFFFFFFF);
            }
            x += 26;
        }
    }

    private static int line(GuiGraphicsExtractor g, String s, int y) {
        var font = Minecraft.getInstance().font;
        g.fill(2, y - 2, font.width(s) + 10, y + 9, 0x90101014);
        g.fill(2, y - 2, 4, y + 9, 0xFFFF2040);
        g.text(font, s, 7, y, 0xFFFFFFFF);
        return y + 11;
    }

    private static void key(GuiGraphicsExtractor g, KeyMapping k, String label, int x, int y, int w) {
        g.fill(x, y, x + w, y + 20, k.isDown() ? 0xB0FFFFFF : 0x80000000);
        g.text(Minecraft.getInstance().font, label, x + w / 2 - 3 * label.length(), y + 6,
            k.isDown() ? 0xFF000000 : 0xFFFFFFFF);
    }
}
