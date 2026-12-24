package com.azure.ultimatetitles;

import net.minecraft.server.permissions.Permissions;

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
                    .then(Commands.argument("title", StringArgumentType.word())
                            .executes(context -> setOwnTitle(context.getSource().getPlayerOrException(),
                                    StringArgumentType.getString(context, "title"), 0xFFFFFF, context.getSource()))
                            .then(Commands.argument("color", StringArgumentType.word())
                                    .executes(context -> {
                                        ServerPlayer player = context.getSource().getPlayerOrException();
                                        String title = StringArgumentType.getString(context, "title");
                                        String colorName = StringArgumentType.getString(context, "color");
                                        try {
                                            return setOwnTitle(player, title, Colors.parse(colorName), context.getSource());
                                        } catch (IllegalArgumentException exception) {
                                            context.getSource().sendFailure(Component.literal(exception.getMessage()));
                                            return 0;
                                        }
                                    }))));

            dispatcher.register(Commands.literal("titul")
                    .then(Commands.argument("player", net.minecraft.commands.arguments.EntityArgument.player())
                            .then(Commands.argument("title", StringArgumentType.word())
                                    .then(Commands.argument("color", StringArgumentType.word())
                                            .requires(UltimateTitles::isAdmin)
                                            .executes(context -> {
                                                ServerPlayer target = net.minecraft.commands.arguments.EntityArgument.getPlayer(context, "player");
                                                String title = StringArgumentType.getString(context, "title");
                                                String color = StringArgumentType.getString(context, "color");
                                                try {
                                                    TitleStorage.put(target.getUUID(), new TitleData(title, Colors.parse(color)));
                                                    applyTitle(target);
                                                    context.getSource().sendSuccess(() -> Component.literal("Титул игрока " + target.getName().getString() + " обновлён."), true);
                                                    return 1;
                                                } catch (IllegalArgumentException exception) {
                                                    context.getSource().sendFailure(Component.literal(exception.getMessage()));
                                                    return 0;
                                                }
                                            })))));

            dispatcher.register(Commands.literal("announce")
                    .requires(UltimateTitles::isAdmin)
                    .then(Commands.argument("message", StringArgumentType.greedyString())
                            .executes(context -> {
                                String message = StringArgumentType.getString(context, "message");
                                MutableComponent announcement = Component.literal("★ ОБЪЯВЛЕНИЕ ★\n")
                                        .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFD700)))
                                        .append(Component.literal(message).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF))));
                                context.getSource().getServer().getPlayerList().broadcastSystemMessage(announcement, false);
                                return 1;
                            })));
        });
    }

    private static boolean isAdmin(net.minecraft.commands.CommandSourceStack source) {
        return source.permissions().hasPermission(LevelBasedPermissionSet.GAMEMASTER);
    }

    private static int setOwnTitle(ServerPlayer player, String title, int color, net.minecraft.commands.CommandSourceStack source) {
        if (title.length() > 32) {
            source.sendFailure(Component.literal("Титул не должен быть длиннее 32 символов."));
            return 0;
        }
        TitleStorage.put(player.getUUID(), new TitleData(title, color));
        applyTitle(player);
        source.sendSuccess(() -> Component.literal("Титул установлен: " + title), false);
        return 1;
    }

    public static void applyTitle(ServerPlayer player) {
        TitleData data = TitleStorage.get(player.getUUID());
        if (data == null) {
            player.setCustomName(null);
            player.setCustomNameVisible(false);
            return;
        }
        MutableComponent label = Component.literal("[" + data.title() + "] ")
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(data.color())))
                .append(player.getName());
        player.setCustomName(label);
        player.setCustomNameVisible(true);
    }

    private static void registerChatFormatting() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            TitleData data = TitleStorage.get(sender.getUUID());
            if (data == null) return true;

            MutableComponent prefix = Component.literal("[" + data.title() + "] ")
                    .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(data.color())));
            MutableComponent formatted = prefix.append(sender.getName())
                    .append(Component.literal(": "))
                    .append(Component.literal(message.signedContent()));
            sender.level().getServer().getPlayerList().broadcastSystemMessage(formatted, false);
            return false;
        });
    }
}
