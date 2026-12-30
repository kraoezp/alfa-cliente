package me.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class AlfaClient implements ClientModInitializer {
    public static KeyMapping zoom;

    @Override
    public void onInitializeClient() {
        Config.load();
        Commands.register();
        KeyMapping menu = register("key.alfaclient.menu", InputConstants.KEY_H);
        zoom = register("key.alfaclient.zoom", InputConstants.KEY_C);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("alfaclient", "hud"), Hud::draw);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player != null && Config.on("Sprint") && mc.options.keyUp.isDown()) {
                mc.options.keySprint.setDown(true);
            }
            while (menu.consumeClick()) {
                if (mc.gui.screen() == null) mc.gui.setScreen(new Menu());
            }
        });
    }

    private static KeyMapping register(String name, int key) {
        return KeyMappingHelper.registerKeyMapping(
            new KeyMapping(name, InputConstants.Type.KEYBOARD, key, KeyMapping.Category.MISC));
    }
}
