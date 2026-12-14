package com.compacthq.drdonut;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import org.slf4j.*;

public class DrDonutMobs implements ClientModInitializer {
    public static final String ID = "drdonutmobs";
    public static final Logger LOG = LoggerFactory.getLogger(ID);

    @Override
    public void onInitializeClient() {
        Config.load();
        // Add the face layer to every living-entity renderer (vanilla + modded), as they are created.
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> helper.register(new FaceLayer<>(renderer)));
        ClientCommandRegistrationCallback.EVENT.register((d, ctx) -> d.register(
            ClientCommandManager.literal("head")
                .then(ClientCommandManager.literal("on").executes(c -> set(c.getSource(), true)))
                .then(ClientCommandManager.literal("off").executes(c -> set(c.getSource(), false)))
                .then(ClientCommandManager.literal("toggle").executes(c -> set(c.getSource(), !Config.enabled)))
                .then(ClientCommandManager.literal("status").executes(c -> {
                    c.getSource().sendFeedback(Component.literal("DrDonut Mobs: " + (Config.enabled ? "ENABLED" : "DISABLED")));
                    return 1;
                }))
                .then(ClientCommandManager.literal("exclude")
                    .then(ClientCommandManager.argument("mob", StringArgumentType.word()).executes(c -> {
                        String id = StringArgumentType.getString(c, "mob");
                        if (!id.contains(":")) id = "minecraft:" + id;
                        boolean removed = !Config.excluded.add(id);
                        if (removed) Config.excluded.remove(id);
                        Config.save();
                        c.getSource().sendFeedback(Component.literal(id + (removed ? " is no longer excluded" : " is now excluded")));
                        return 1;
                    })))));
    }

    private static int set(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource src, boolean on) {
        Config.enabled = on; Config.save(); // takes effect next frame for ALL mobs, existing and new
        src.sendFeedback(Component.literal("DrDonut Mobs: " + (on ? "ENABLED" : "DISABLED")));
        return 1;
    }
}
