package com.njdaeger.tickerkicker;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldInitEvent;
import org.bukkit.event.world.WorldUnloadEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class TickerKicker extends JavaPlugin implements Listener {

    private final List<UUID> overriddenWorlds = new ArrayList<>();
    private final Map<UUID, List<Long>> overriddenChunks = new HashMap<>();
    private TickerOverrider overrider;

    @Override
    public void onEnable() {
        saveResource("config.yml", false);

        Bukkit.getPluginManager().registerEvents(this, this);

        var version = Bukkit.getServer().getMinecraftVersion();
        getLogger().info("Bukkit version: " + version);
        var config = new TickerConfig(getConfig());

        this.overrider = switch (version) {
            default -> new TickerListOverrideV1(config, getLogger());
        };

        var worlds = Bukkit.getServer().getWorlds();

        for (var world : worlds) {
            overrider.overrideWorld(world);
            overriddenWorlds.add(world.getUID());
            overriddenChunks.put(world.getUID(), new ArrayList<>());
            getLogger().info("Overrode world Tile Ticker for: " + world.getName());
        }
    }

    @Override
    public void onDisable() {
    }

    @EventHandler
    public void onUnload(WorldUnloadEvent e) {
        overriddenWorlds.remove(e.getWorld().getUID());
        overriddenChunks.remove(e.getWorld().getUID());
    }

    @EventHandler
    public void onInit(WorldInitEvent e) {
        if (overriddenWorlds.contains(e.getWorld().getUID())) return;
        overrider.overrideWorld(e.getWorld());
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent e) {
        var foundChunkList = overriddenChunks.get(e.getWorld().getUID());
        if (foundChunkList != null) {
            if (!foundChunkList.contains(e.getChunk().getChunkKey())) {
                foundChunkList.add(e.getChunk().getChunkKey());
                overrider.overrideChunk(e.getChunk());
            }
        }
    }

    @EventHandler
    public void onChunkUnload(ChunkUnloadEvent e) {
        var foundChunkList = overriddenChunks.get(e.getWorld().getUID());
        if (foundChunkList != null) {
            foundChunkList.remove(e.getChunk().getChunkKey());
        }
    }

}
