package com.xxsx.batchworlds;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(value = BatchWorldManagerMod.MOD_ID, dist = Dist.CLIENT)
public final class BatchWorldManagerMod {
    public static final String MOD_ID = "xxsx_batch_worlds";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public BatchWorldManagerMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.addListener(BatchWorldKeyHandler::onScreenKeyPressed);
        NeoForge.EVENT_BUS.addListener(BatchWorldKeyHandler::onScreenRenderPost);
        LOGGER.info("Batch World Manager client mod initialized.");
    }
}
