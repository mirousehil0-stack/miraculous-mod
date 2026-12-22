package com.miraculous.mod.mixin;

import com.miraculous.mod.MiraculousRepairTracker;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.explosion.ExplosionImpl;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Intercepts all explosions (Creeper, TNT, Ghast fireballs, etc.) right before blocks are destroyed,
 * saving their original states so Miraculous Ladybug can restore them!
 */
@Mixin(ExplosionImpl.class)
public abstract class ExplosionRepairMixin {
    @Shadow @Final private ServerWorld world;

    @Inject(method = "destroyBlocks(Ljava/util/List;)V", at = @At("HEAD"))
    private void miraculous$recordExplodedBlocks(List<BlockPos> positions, CallbackInfo ci) {
        if (this.world == null || positions == null || positions.isEmpty()) {
            return;
        }
        for (BlockPos pos : positions) {
            BlockState state = this.world.getBlockState(pos);
            if (!state.isAir() && state.getHardness(this.world, pos) >= 0) {
                MiraculousRepairTracker.recordDamage(this.world, pos, state);
            }
        }
    }
}
