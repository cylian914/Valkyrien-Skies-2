package org.valkyrienskies.mod.mixin.feature.clip_replace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.valkyrienskies.mod.mixinducks.feature.clip_replace.BlockHitResultDuck;

@Mixin(BlockHitResult.class)
public abstract class MixinBlockHitResult extends MixinHitResult implements BlockHitResultDuck {
    @Shadow
    public abstract BlockPos getBlockPos();

    private BlockPos blockPosInShip = null;
    private boolean getBlockPosReturnTransformPos = false;

    @Override
    public void _setGetBlockPosReturnTransformPos(boolean b) {
        getBlockPosReturnTransformPos = b;
    }

    @WrapMethod(method = "getBlockPos")
    private BlockPos useTransformBlockPos(Operation<BlockPos> original) {
        return getBlockPosReturnTransformPos?original.call():getBlockPosInShip((vars) -> original.call());
    }

    @Override
    public BlockPos getBlockPosInShip(Operation<BlockPos> original) {
        return blockPosInShip == null?(original==null?getBlockPos():original.call(this)): blockPosInShip;
    }

    @Override
    public void _setBlockPosInShip(BlockPos pos) {
        blockPosInShip = pos;
    }
}
