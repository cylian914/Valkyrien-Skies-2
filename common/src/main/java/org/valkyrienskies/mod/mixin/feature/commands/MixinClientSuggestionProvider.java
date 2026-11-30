package org.valkyrienskies.mod.mixin.feature.commands;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientSuggestionProvider;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.mixinducks.feature.clip_replace.HitResultDuck;

@Mixin(ClientSuggestionProvider.class)
public abstract class MixinClientSuggestionProvider implements MixinSharedSuggestionProvider {
    @Shadow
    @Final
    private Minecraft minecraft;
    private boolean useInShipLocation = false;

    @WrapOperation(method = "getAbsoluteCoordinates", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/phys/HitResult;getLocation()Lnet/minecraft/world/phys/Vec3;"))
    private Vec3 useShipLocation(HitResult instance, Operation<Vec3> original) {
        if (useInShipLocation) {
            return ((HitResultDuck)instance).getLocationInShip();
        }
        return original.call(instance);
    }

    @Override
    public void useInShipLocation() {
        useInShipLocation = true;
    }

    @Override
    public void disableInShipLocation() {
        useInShipLocation = false;
    }

    @Override
    public Ship getSuggestedShip() {
        Ship ship = ((HitResultDuck)minecraft.hitResult).getShip();
        if (ship == null)
            return MixinSharedSuggestionProvider.super.getSuggestedShip();
        return ship;
    }
}
