package org.valkyrienskies.mod.mixin.feature.debug;

import java.util.List;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.common.VSGameUtilsKt;
import org.valkyrienskies.mod.common.debug.packet.VSShipPositionDebugPacket;
import org.valkyrienskies.mod.common.debug.packet.VSShipPositionDebugPacket.ShipListWithUpdateTime;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
    @Shadow
    public abstract PlayerList getPlayerList();

    @Shadow
    private int tickCount;

    @Inject(method = "tickServer", at = @At("TAIL"))
    private void sendPositionDebug(BooleanSupplier booleanSupplier, CallbackInfo ci) {
        getPlayerList().getPlayers().forEach((p) -> {
            UUID id = p.getGameProfile().getId();
            ShipListWithUpdateTime shipListening = VSShipPositionDebugPacket.Companion.getListener().get(id);
            if (shipListening == null)
                return;
            for (Long shipid : shipListening.getShipList()) {
                Ship ship = VSGameUtilsKt.getShipObjectWorld(p.level()).getLoadedShips().getById(shipid);
                if (ship == null) {
                    shipListening.getShipList().remove(shipid);
                    continue;
                }
                if (tickCount%shipListening.getUpdateTime() != 0 && !(Math.abs(ship.getPrevTickTransform().getPositionInWorld().distance(ship.getTransform().getPositionInWorld())) > 0.5))
                    continue;
                p.connection.send(new ClientboundCustomPayloadPacket(new VSShipPositionDebugPacket(ship, shipListening.getShowInfo() ?
                        List.of("[" + ship.getId() + "] " + ship.getSlug())
                    :null)));
            }
        });
    }
}
