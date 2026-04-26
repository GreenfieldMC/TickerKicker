package com.njdaeger.tickerkicker;

import net.minecraft.world.level.chunk.status.ChunkStatus;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftChunk;
import org.bukkit.craftbukkit.CraftWorld;

import java.util.logging.Logger;

public class TickerListOverrideV1 implements TickerOverrider {

    private final TickerConfig config;
    private final Logger logger;

    public TickerListOverrideV1(TickerConfig config, Logger logger) {
        this.config = config;
        this.logger = logger;
    }

    @Override
    public void overrideWorld(World world) throws RuntimeException {
        try {
            var craftWorld = (CraftWorld) world;
            var serverLevel = craftWorld.getHandle();

            var betField = serverLevel.getClass().getSuperclass().getDeclaredField("blockEntityTickers");
            betField.setAccessible(true);
            var pbetField = serverLevel.getClass().getSuperclass().getDeclaredField("pendingBlockEntityTickers");
            pbetField.setAccessible(true);

            //set the fields to our own implementation
            betField.set(serverLevel, new TickerList(config, logger));
            pbetField.set(serverLevel, new TickerList(config, logger));
        } catch (IllegalAccessException | NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void overrideChunk(Chunk chunk) throws RuntimeException {
        var craftChunk = (CraftChunk) chunk;
        var chunkAccess = craftChunk.getHandle(ChunkStatus.FULL);

        try {
            var beField = chunkAccess.getClass().getField("blockEntities");
            beField.setAccessible(true);

            beField.set(chunkAccess, new BlockEntityMap(config, logger));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
