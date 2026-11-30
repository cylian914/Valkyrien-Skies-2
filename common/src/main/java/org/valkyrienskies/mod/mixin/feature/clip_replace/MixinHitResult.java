package org.valkyrienskies.mod.mixin.feature.clip_replace;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.mixinducks.feature.clip_replace.HitResultDuck;

@Mixin(HitResult.class)
public abstract class MixinHitResult implements HitResultDuck {
    @Shadow
    public abstract Vec3 getLocation();

    Vec3 locationInShip = null;
    Ship locationShip = null;
    boolean getLocationReturnTransformPos = true;

    @WrapMethod(method = "getLocation")
    private Vec3 useTransformLocationPos(Operation<Vec3> original) {
        return getLocationReturnTransformPos?original.call():getLocationInShip((vars) -> original.call());
    }

    @Override
    public Vec3 getLocationInShip(Operation<Vec3> original) {
        return locationInShip == null?(original==null?getLocation():original.call(this)): locationInShip;
    }

    @Override
    public void _setGetLocationReturnTransformPos(boolean b) {
        getLocationReturnTransformPos = b;
    }

    @Override
    public void _setLocationInShip(Vec3 pos) {
        locationInShip = pos;
    }

    @Override
    public Ship getShip() {
        return locationShip;
    }

    @Override
    public void _setShip(Ship ship) {
        locationShip = ship;
    }
}
