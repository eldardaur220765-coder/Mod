package com.megam.buddy.command;

import java.util.List;
import java.util.UUID;

import com.megam.buddy.entity.BuddyEntity;
import com.megam.buddy.registry.ModEntities;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class BuddyCommands {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("buddy")
                .then(Commands.literal("summon").executes(context -> summon(context.getSource())))
                .then(Commands.literal("follow").executes(context -> setFollowing(context.getSource(), true)))
                .then(Commands.literal("stay").executes(context -> setFollowing(context.getSource(), false)))
                .then(Commands.literal("come").executes(context -> come(context.getSource())))
                .then(Commands.literal("say")
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(context -> say(context.getSource(),
                                        StringArgumentType.getString(context, "message")))))
                .then(Commands.literal("help").executes(context -> help(context.getSource()))));
    }

    private static int summon(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        BuddyEntity buddy = ModEntities.BUDDY.get().create(level);
        if (buddy == null) {
            source.sendFailure(Component.literal("Не удалось создать Buddy."));
            return 0;
        }
        buddy.moveTo(player.getX() + 1.5D, player.getY(), player.getZ() + 1.5D,
                player.getYRot(), 0.0F);
        buddy.setOwner(player.getUUID());
        buddy.setFollowing(true);
        buddy.setCustomName(Component.literal("Buddy"));
        buddy.setCustomNameVisible(true);
        level.addFreshEntity(buddy);
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("[Buddy] Привет, " + player.getName().getString() + "! Я теперь твой спутник."), false);
        return 1;
    }

    private static int setFollowing(CommandSourceStack source, boolean following)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BuddyEntity buddy = findBuddy(player);
        if (buddy == null) {
            source.sendFailure(Component.literal("Сначала призови Buddy: /buddy summon"));
            return 0;
        }
        buddy.setFollowing(following);
        source.sendSuccess(() -> Component.literal(following
                ? "Buddy теперь следует за тобой."
                : "Buddy останется здесь."), false);
        return 1;
    }

    private static int come(CommandSourceStack source) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        BuddyEntity buddy = findBuddy(player);
        if (buddy == null) {
            return summon(source);
        }
        if (buddy.distanceToSqr(player) > 24.0D * 24.0D) {
            buddy.teleportTo(player.getX() + 1.0D, player.getY(), player.getZ() + 1.0D);
        }
        buddy.setFollowing(true);
        source.sendSuccess(() -> Component.literal("Buddy возвращается к тебе."), false);
        return 1;
    }

    private static int say(CommandSourceStack source, String message)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (findBuddy(player) == null) {
            source.sendFailure(Component.literal("Сначала призови Buddy: /buddy summon"));
            return 0;
        }
        player.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("[Buddy] " + message), false);
        return 1;
    }

    private static int help(CommandSourceStack source) {
        source.sendSuccess(() -> Component.literal(
                "Buddy: /buddy summon, /buddy follow, /buddy stay, /buddy come, /buddy say <текст>, /buddy help. "
                + "Напиши @Buddy в чате, чтобы обратиться к спутнику."), false);
        return 1;
    }

    private static BuddyEntity findBuddy(ServerPlayer player) {
        UUID owner = player.getUUID();
        List<BuddyEntity> buddies = player.serverLevel().getEntitiesOfClass(
                BuddyEntity.class, player.getBoundingBox().inflate(256.0D),
                entity -> owner.equals(entity.getOwnerUUID()));
        return buddies.isEmpty() ? null : buddies.get(0);
    }

    private BuddyCommands() {}
}
