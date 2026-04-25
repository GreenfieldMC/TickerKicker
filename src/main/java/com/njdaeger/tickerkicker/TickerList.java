package com.njdaeger.tickerkicker;

import net.minecraft.world.level.block.entity.TickingBlockEntity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.logging.Logger;

public class TickerList extends ArrayList<TickingBlockEntity> {

    private final TickerConfig config;
    private final Logger logger;

    public TickerList(TickerConfig config, Logger logger) {
        super();
        this.config = config;
        this.logger = logger;
    }

    @Override
    public boolean add(TickingBlockEntity o) {
        var materialName = o.getType().toLowerCase();
        if (config.getDisallowTicksFor().contains(materialName)) return false;
        return super.add(o);
    }

    @Override
    public boolean addAll(Collection<? extends TickingBlockEntity> c) {
        if (config.enableExcessiveTickLogging() && (size() > config.getExcessiveTickThreshold() || c.size() > config.getExcessiveTickThreshold())) {
            var typeAndCount = new HashMap<String, Integer>();
            stream().forEach(t -> {
                var type = t.getType();
                typeAndCount.put(type, typeAndCount.getOrDefault(type, 0) + 1);
            });
            c.stream().forEach(t -> {
                var type = t.getType();
                typeAndCount.put(type, typeAndCount.getOrDefault(type, 0) + 1);
            });
            typeAndCount.forEach((type, count) -> {
                if (count > config.getExcessiveTickThreshold()) {
                    logger.warning("Excessive ticking detected for type: " + type + " with count: " + count);
                }
            });
        }

        boolean isModified = false;
        for (TickingBlockEntity o : c) {
            if (add(o)) {
                isModified = true;
            }
        }
        return isModified;
    }
}