package com.azure.ultimatetitles;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;

public class UltimateTitles implements ModInitializer {
    public static final String MOD_ID = "ultimate_titles";

    @Override
    public void onInitialize() {
        ServerLifecycleEvents.SERVER_STARTED.register(TitleStorage::load);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> TitleStorage.save());

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> applyTitle(handler.getPlayer()));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> applyTitle(newPlayer));

        registerCommands();
        registerChatFormatting();
    }

    private static void registerCommands() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("titul")
                    .executes(context -> {
                        context.getSource().sendSuccess(() -> Component.literal("Использование: /titul <название> [цвет] или /titul clear"), false);
                        return 1;
                    })
                    .then(Commands.literal("clear").executes(context -> {
                        ServerPlayer player = context.getSource().getPlayerOrException();
                        TitleStorage.remove(player.getUUID());
                        player.setCustomName(null);
                        player.setCustomNameVisible(false);
                        context.getSource().sendSuccess(() -> Component.literal("Титул удалён."), false);
                        return 1;
                    }))
