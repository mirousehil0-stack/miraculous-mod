package com.miraculous.mod;

import net.minecraft.block.BlockState;
import net.minecraft.registry.RegistryKey;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tracks blocks destroyed by Cataclysm, Creepers, TNT, and other explosions
 * so the Miraculous Ladybug wave can restore them accurately.
 */
public class MiraculousRepairTracker {
    private static final int MAX_TRACKED_PER_WORLD = 2048;
    private static final Map<RegistryKey<World>, LinkedHashMap<BlockPos, BlockState>> DAMAGED_BLOCKS = new HashMap<>();

    public static void recordDamage(World world, BlockPos pos, BlockState originalState) {
        if (originalState.isAir()) {
            return;
        }
        BlockPos immutable = pos.toImmutable();
        LinkedHashMap<BlockPos, BlockState> map = DAMAGED_BLOCKS.computeIfAbsent(
                world.getRegistryKey(), k -> new LinkedHashMap<>()
        );
        // Preserve the earliest original state if a position is hit repeatedly
        if (!map.containsKey(immutable)) {
            if (map.size() >= MAX_TRACKED_PER_WORLD) {
                var it = map.entrySet().iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            map.put(immutable, originalState);
        }
    }

    public static int restoreNearby(World world, BlockPos center, double radius) {
        LinkedHashMap<BlockPos, BlockState> map = DAMAGED_BLOCKS.get(world.getRegistryKey());
        if (map == null || map.isEmpty()) {
            return 0;
        }
        double rSq = radius * radius;
        int restored = 0;
        List<BlockPos> toRemove = new ArrayList<>();

        for (Map.Entry<BlockPos, BlockState> entry : map.entrySet()) {
            BlockPos pos = entry.getKey();
            if (pos.getSquaredDistance(center) <= rSq) {
                world.setBlockState(pos, entry.getValue());
                toRemove.add(pos);
                restored++;
            }
        }
        for (BlockPos pos : toRemove) {
            map.remove(pos);
        }
        return restored;
    }
}
