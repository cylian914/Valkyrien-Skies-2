package org.valkyrienskies.mod.mixinducks.feature.clip_replace;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.phys.Vec3;
import org.valkyrienskies.core.api.ships.Ship;

public interface HitResultDuck {
    Vec3 getLocationInShip(Operation<Vec3> originalHit);
    default Vec3 getLocationInShip() {
        return this.getLocationInShip(null);
    }
    Ship getShip();

    void _setGetLocationReturnTransformPos(boolean b);
    void _setLocationInShip(Vec3 pos);
    void _setShip(Ship pos);
}
