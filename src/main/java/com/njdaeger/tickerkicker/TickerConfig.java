package com.njdaeger.tickerkicker;

import org.bukkit.configuration.ConfigurationSection;

import java.util.List;

public class TickerConfig {

    private final List<String> disallowTicksFor;

    private final boolean enableExcessiveTickLogging;

    private final long excessiveTickThreshold;

    public TickerConfig(ConfigurationSection config) {
        this.disallowTicksFor = config.getStringList("disallowTicksFor").stream().map(String::toLowerCase).toList();
        this.enableExcessiveTickLogging = config.getBoolean("enableExcessiveTickLogging", false);
        this.excessiveTickThreshold = config.getLong("excessiveTickThreshold", 1000L);
    }

    public List<String> getDisallowTicksFor() {
        return disallowTicksFor;
    }

    public boolean enableExcessiveTickLogging() {
        return enableExcessiveTickLogging;
    }

    public long getExcessiveTickThreshold() {
        return excessiveTickThreshold;
    }

}
