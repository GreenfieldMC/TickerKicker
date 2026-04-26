package com.njdaeger.tickerkicker;

import org.bukkit.Chunk;
import org.bukkit.World;

public interface TickerOverrider {

    void overrideWorld(World world) throws RuntimeException;

    void overrideChunk(Chunk chunk) throws RuntimeException;

}
