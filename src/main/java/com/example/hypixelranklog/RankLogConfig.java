package com.example.hypixelranklog;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Config for the rank logger. Stored at config/hypixelranklog.json.
 */
public final class RankLogConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH =
            FabricLoader.getInstance().getConfigDir().resolve("hypixelranklog.json");

    /** Ranks whose join/leave events are logged. Hypixel staff ranks by default. */
    public List<String> trackedRanks = new ArrayList<>(List.of(
            "Admin", "Game Master", "Moderator", "Helper", "Owner", "Youtuber", "MVP++"
    ));

    /**
     * Template for the local log message.
     * {rank} = matched rank, {player} = player name, {event} = JOIN/LEAVE.
     */
    public String template = "[RankLog] {player} ({rank}) {event} the network";

    /** Prefix sent in the chat channel (client-side local log). */
    public String channelPrefix = "&2[RankLog] ";

    public boolean enabled = true;

    private static RankLogConfig instance;

    private RankLogConfig() {
    }

    public static RankLogConfig get() {
        if (instance == null) {
            instance = new RankLogConfig();
        }
        return instance;
    }

    public static void load() {
        if (Files.exists(PATH)) {
            try {
                instance = GSON.fromJson(Files.readString(PATH), RankLogConfig.class);
            } catch (IOException | com.google.gson.JsonParseException e) {
                HypixelRankLogMod.LOGGER.warn("Could not read config, using defaults", e);
                instance = new RankLogConfig();
            }
        }
        if (instance == null) {
            instance = new RankLogConfig();
        }
        if (instance.trackedRanks == null) {
            instance.trackedRanks = new ArrayList<>(List.of("Admin", "Game Master", "Moderator", "Helper"));
        }
        if (instance.template == null || instance.template.isBlank()) {
            instance.template = "[RankLog] {player} ({rank}) {event} the network";
        }
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(PATH.getParent());
            Files.writeString(PATH, GSON.toJson(get()));
        } catch (IOException e) {
            HypixelRankLogMod.LOGGER.warn("Could not save config", e);
        }
    }
}
