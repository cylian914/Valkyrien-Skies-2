package org.valkyrienskies.mod.forge.mixin.compat.create.block;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.spongepowered.asm.mixin.Dynamic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.util.VectorConversionsMCKt;

@Mixin(CrushingWheelBlock.class)
public class MixinCrushingWheelBlock {
    @Unique
    Vector3d transform(final Vector3d in, BlockPos blockPosInside, Level levelInside) {
        final Ship ship = VSGameUtilsKt.getShipManagingPos(levelInside, blockPosInside);
        if (ship != null) {
            return ship.getWorldToShip().transformPosition(in);
        }
        return in;
    }

    @WrapOperation(
            method = "entityInside",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getX()D"
            ), require = 0 //sable compat
    )
    double getXPos(final Entity entity, Operation<Double> original,
        @Local(argsOnly = true) BlockPos blockPosInside, @Local(argsOnly = true) Level levelInside) {
        final Vector3d vector3d = new Vector3d(original.call(entity), entity.getY(), entity.getZ());
        transform(vector3d, blockPosInside, levelInside);
        return vector3d.x;
    }

    @WrapOperation(
            method = "entityInside",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getY()D"
            ), require = 0 //sable compat
    )
    double getYPos(final Entity entity, Operation<Double> original,
        @Local(argsOnly = true) BlockPos blockPosInside, @Local(argsOnly = true) Level levelInside) {
        final Vector3d vector3d = new Vector3d(entity.getX(), original.call(entity), entity.getZ());
        transform(vector3d, blockPosInside, levelInside);
        return vector3d.y;
    }

    @WrapOperation(
            method = "entityInside",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getZ()D"
            ), require = 0 //sable compat
    )
    double getZPos(final Entity entity, Operation<Double> original,
        @Local(argsOnly = true) BlockPos blockPosInside, @Local(argsOnly = true) Level levelInside) {
        final Vector3d vector3d = new Vector3d(entity.getX(), entity.getY(), original.call(entity));
        transform(vector3d, blockPosInside, levelInside);
        return vector3d.z;
    }

    @Dynamic("sable compat cause they spam overwrite for no reason")
    @WrapOperation(
        method = "entityInside",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;position()Lnet/minecraft/world/phys/Vec3;"),
        require = 0
    )
    Vec3 positionForSable(final Entity entity, Operation<Vec3> original,
        @Local(argsOnly = true) BlockPos blockPosInside, @Local(argsOnly = true) Level levelInside) {
        return VectorConversionsMCKt.toMinecraft(
            transform(
                VectorConversionsMCKt.toJOML(original.call(entity)),
                blockPosInside, levelInside
            )
        );
    }
}
