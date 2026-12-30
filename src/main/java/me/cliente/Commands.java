package me.cliente;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

public class Commands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) -> {
            var root = ClientCommands.literal("alfa").executes(c -> {
                c.getSource().sendFeedback(Component.literal(
                    "§c[Alfa]§f /alfa <modulo> | coords | todo on | todo off. Menu: tecla H"));
                return 1;
            });
            for (String m : Config.MODULES) {
                root.then(ClientCommands.literal(m.toLowerCase()).executes(c -> {
                    Config.toggle(m);
                    c.getSource().sendFeedback(Component.literal(
                        "§c[Alfa]§f " + m + ": " + (Config.on(m) ? "ON" : "OFF")));
                    return 1;
                }));
            }
            var all = ClientCommands.literal("todo");
            for (boolean v : new boolean[] {true, false}) {
                all.then(ClientCommands.literal(v ? "on" : "off").executes(c -> {
                    for (String m : Config.MODULES) Config.set(m, v);
                    return 1;
                }));
            }
            root.then(all);
            root.then(ClientCommands.literal("coords").executes(c -> {
                var p = c.getSource().getPlayer();
                c.getSource().sendFeedback(Component.literal("§c[Alfa]§f XYZ: "
                    + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()));
                return 1;
            }));
            dispatcher.register(root);
        });
    }
}
