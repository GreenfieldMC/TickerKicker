package com.njdaeger.tickerkicker;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public class BlockEntityMap extends Object2ObjectOpenHashMap<BlockPos, BlockEntity> {

    private final TickerConfig config;
    private final Logger logger;

    public BlockEntityMap(TickerConfig config, Logger logger) {
        super();
        this.config = config;
        this.logger = logger;
    }

    @Override
    public BlockEntity put(BlockPos blockPos, BlockEntity blockEntity) {

        var bet = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType());
        if (bet != null && config.getDisallowTicksFor().contains(bet.toString().toLowerCase())) {
            if (config.enableExcessiveTickLogging()) {
                var typeAndCount = new HashMap<String, Integer>();
                values().stream().forEach(be -> {
                    var type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
                    if (type != null) {
                        typeAndCount.put(type.toString(), typeAndCount.getOrDefault(type.toString(), 0) + 1);
                    }
                });
                typeAndCount.forEach((type, count) -> {
                    if (count > config.getExcessiveTickThreshold()) {
                        logger.warning("Excessive ticking detected for type: " + type + " with count: " + count);
                    }
                });
            }
            return null;
        }

        return super.put(blockPos, blockEntity);
    }

    @Override
    public void putAll(Map<? extends BlockPos, ? extends BlockEntity> m) {
        if (config.enableExcessiveTickLogging() && (size() > config.getExcessiveTickThreshold() || m.size() > config.getExcessiveTickThreshold())) {
            var typeAndCount = new HashMap<String, Integer>();
            values().stream().forEach(be -> {
                var type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
                if (type != null) {
                    typeAndCount.put(type.toString(), typeAndCount.getOrDefault(type.toString(), 0) + 1);
                }
            });
            m.values().stream().forEach(be -> {
                var type = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(be.getType());
                if (type != null) {
                    typeAndCount.put(type.toString(), typeAndCount.getOrDefault(type.toString(), 0) + 1);
                }
            });
            typeAndCount.forEach((type, count) -> {
                if (count > config.getExcessiveTickThreshold()) {
                    logger.warning("Excessive ticking detected for type: " + type + " with count: " + count);
                }
            });
        }
        super.putAll(m);
    }
}
