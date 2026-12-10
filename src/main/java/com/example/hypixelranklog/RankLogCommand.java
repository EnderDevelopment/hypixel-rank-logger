package com.example.hypixelranklog;

import com.mojang.brigadier.Command;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import com.mojang.brigadier.arguments.StringArgumentType;

/**
 * Client-side commands to manage the rank logger at runtime.
 * /ranklog status | toggle | ranks | add <rank> | remove <rank> | template <text>
 */
public final class RankLogCommand {
    private RankLogCommand() {
    }

    public static void init() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                literal("ranklog")
                        .then(literal("status").executes(ctx -> {
                            RankLogConfig c = RankLogConfig.get();
                            ctx.getSource().sendFeedback(Component.literal(
                                    "RankLog " + (c.enabled ? "enabled" : "disabled")
                                            + " | tracking " + c.trackedRanks.size() + " ranks"
                                            + " | template: " + c.template));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(literal("toggle").executes(ctx -> {
                            RankLogConfig c = RankLogConfig.get();
                            c.enabled = !c.enabled;
                            RankLogConfig.save();
                            ctx.getSource().sendFeedback(Component.literal(
                                    "RankLog is now " + (c.enabled ? "enabled" : "disabled")));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(literal("ranks").executes(ctx -> {
                            ctx.getSource().sendFeedback(Component.literal(
                                    "Tracked ranks: " + String.join(", ", RankLogConfig.get().trackedRanks)));
                            return Command.SINGLE_SUCCESS;
                        }))
                        .then(literal("add")
                                .then(argument("rank", StringArgumentType.word()).executes(ctx -> {
                                    String rank = StringArgumentType.getString(ctx, "rank");
                                    RankLogConfig c = RankLogConfig.get();
                                    if (!c.trackedRanks.contains(rank)) {
                                        c.trackedRanks.add(rank);
                                        RankLogConfig.save();
                                    }
                                    ctx.getSource().sendFeedback(Component.literal("Now tracking: " + rank));
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(literal("remove")
                                .then(argument("rank", StringArgumentType.word()).executes(ctx -> {
                                    String rank = StringArgumentType.getString(ctx, "rank");
                                    RankLogConfig c = RankLogConfig.get();
                                    c.trackedRanks.remove(rank);
                                    RankLogConfig.save();
                                    ctx.getSource().sendFeedback(Component.literal("No longer tracking: " + rank));
                                    return Command.SINGLE_SUCCESS;
                                })))
                        .then(literal("template")
                                .then(argument("template", StringArgumentType.greedyString()).executes(ctx -> {
                                    String t = StringArgumentType.getString(ctx, "template");
                                    RankLogConfig c = RankLogConfig.get();
                                    c.template = t;
                                    RankLogConfig.save();
                                    ctx.getSource().sendFeedback(Component.literal("Template set to: " + t));
                                    return Command.SINGLE_SUCCESS;
                                })))));
    }
}
