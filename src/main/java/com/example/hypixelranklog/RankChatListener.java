package com.example.hypixelranklog;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Watches incoming chat on the Hypixel network and logs tracked rank
 * join/leave events into the local chat with the configured template.
 */
public final class RankChatListener {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    // Hypixel join/leave patterns, e.g. "Admin xX_Player_Xx joined the network!" / "... left!"
    private static final String JOIN_TOKEN = "joined the network";
    private static final String LEAVE_TOKEN = "left the network";

    private RankChatListener() {
    }

    public static void init() {
        ClientReceiveMessageEvents.GAME.register(RankChatListener::onGameMessage);
        ClientReceiveMessageEvents.CHAT.register((message, signed, profile, bound, instant) ->
                onGameMessage(message, false));
    }

    private static void onGameMessage(Component message, boolean overlay) {
        RankLogConfig config = RankLogConfig.get();
        if (!config.enabled || overlay) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null || mc.getCurrentServer() == null) {
            return;
        }
        String serverIp = mc.getCurrentServer().ip == null ? "" : mc.getCurrentServer().ip.toLowerCase();
        if (!serverIp.contains("hypixel")) {
            return;
        }

        String text = message.getString();
        for (String rank : config.trackedRanks) {
            String event = detectEvent(text, rank);
            if (event != null) {
                String player = extractPlayer(text, rank);
                log(config, rank, player, event);
                return;
            }
        }
    }

    private static String detectEvent(String text, String rank) {
        if (!text.contains(rank)) {
            return null;
        }
        if (text.contains(JOIN_TOKEN)) {
            return "JOIN";
        }
        if (text.contains(LEAVE_TOKEN)) {
            return "LEAVE";
        }
        return null;
    }

    private static String extractPlayer(String text, String rank) {
        int idx = text.indexOf(rank);
        if (idx < 0) {
            return "unknown";
        }
        String after = text.substring(idx + rank.length());
        // Player name is the next non-space token after the rank tag.
        after = after.stripLeading();
        int end = 0;
        while (end < after.length() && !Character.isWhitespace(after.charAt(end))) {
            end++;
        }
        String name = after.substring(0, end);
        return name.isEmpty() ? "unknown" : name;
    }

    private static void log(RankLogConfig config, String rank, String player, String event) {
        String line = config.template
                .replace("{rank}", rank)
                .replace("{player}", player)
                .replace("{event}", event);
        String stamp = "[" + LocalDateTime.now().format(TIME) + "] ";
        Component out = Component.literal(stamp + line)
                .withStyle(event.equals("JOIN") ? ChatFormatting.GREEN : ChatFormatting.RED);
        HypixelRankLogMod.LOGGER.info(line);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendSystemMessage(out);
        }
    }
}
