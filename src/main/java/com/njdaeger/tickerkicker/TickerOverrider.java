package com.njdaeger.tickerkicker;

import org.bukkit.World;

public interface TickerOverrider {

    void overrideWorld(World world) throws RuntimeException;

}
