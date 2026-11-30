package org.valkyrienskies.mod.mixin.feature.conduit_fix;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

@Mixin(ConduitBlockEntity.class)
public class ConduitMixin extends BlockEntity {

    public ConduitMixin(final BlockEntityType<?> blockEntityType, final BlockPos blockPos,
        final BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
    }

    @WrapOperation(
        method = "applyEffects",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;closerThan(Lnet/minecraft/core/Vec3i;D)Z"
        ),
        require = 0
    )
    private static boolean closerThan(BlockPos instance, Vec3i vec3i, double v, Operation<Boolean> original, @Local Level level) {
        return VSGameUtilsKt.closerThenInclShips(level, instance, vec3i, v, original);
    }

    @WrapOperation(
        method = "updateDestroyTarget",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/core/BlockPos;closerThan(Lnet/minecraft/core/Vec3i;D)Z"
        ),
        require = 0
    )
    private static boolean closerThan2(BlockPos instance, Vec3i vec3i, double v, Operation<Boolean> original, @Local(argsOnly = true) Level level) {
        return VSGameUtilsKt.closerThenInclShips(level, instance, vec3i, v, original);
    }
}
