package com.example.creeperday;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class CreeperDayPlugin extends JavaPlugin {
    private static final int TICKS_PER_CHECK = 200;
    private static final int MIN_RADIUS = 16;
    private static final int MAX_RADIUS = 32;

    @Override
    public void onEnable() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (World world : getServer().getWorlds()) {
                    if (!isDaytime(world)) {
                        continue;
                    }
                    for (Player player : world.getPlayers()) {
                        trySpawnCreeperNear(player);
                    }
                }
            }
        }.runTaskTimer(this, TICKS_PER_CHECK, TICKS_PER_CHECK);
    }

    private boolean isDaytime(World world) {
        long time = world.getTime();
        return time >= 0 && time < 12300;
    }

    private void trySpawnCreeperNear(Player player) {
        World world = player.getWorld();
        Location playerLocation = player.getLocation();
        int xOffset = randomOffset();
        int zOffset = randomOffset();
        int targetX = playerLocation.getBlockX() + xOffset;
        int targetZ = playerLocation.getBlockZ() + zOffset;

        Block highest = world.getHighestBlockAt(targetX, targetZ);
        if (highest.getType() == Material.WATER || highest.getType() == Material.LAVA) {
            return;
        }

        Location spawnLocation = highest.getLocation().add(0, 1, 0);
        if (!isAir(spawnLocation)) {
            return;
        }

        if (!isAir(spawnLocation.clone().add(0, 1, 0))) {
            return;
        }

        world.spawnEntity(spawnLocation, EntityType.CREEPER, CreatureSpawnEvent.SpawnReason.NATURAL);
    }

    private boolean isAir(Location location) {
        return location.getBlock().getType() == Material.AIR;
    }

    private int randomOffset() {
        int radius = ThreadLocalRandom.current().nextInt(MIN_RADIUS, MAX_RADIUS + 1);
        return ThreadLocalRandom.current().nextBoolean() ? radius : -radius;
    }
}
