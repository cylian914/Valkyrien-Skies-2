package org.valkyrienskies.mod.mixinducks.feature.clip_replace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public interface BlockHitResultDuck extends HitResultDuck {
    BlockPos getBlockPosInShip(Operation<BlockPos> original);
    default BlockPos getBlockPosInShip() {
        return this.getBlockPosInShip(null);
    }

    void _setGetBlockPosReturnTransformPos(boolean b);
    void _setBlockPosInShip(BlockPos pos);
}
