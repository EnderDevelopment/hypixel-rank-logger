package com.example.hypixelranklog;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HypixelRankLogMod implements ModInitializer {
    public static final String MOD_ID = "hypixelranklog";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        RankLogConfig.load();
        RankChatListener.init();
        RankLogCommand.init();
        LOGGER.info("[HypixelRankLog] initialized with {} tracked ranks", RankLogConfig.get().trackedRanks.size());
    }
}
