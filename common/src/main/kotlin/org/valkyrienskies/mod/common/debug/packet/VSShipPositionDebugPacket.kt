package org.valkyrienskies.mod.common.debug.packet

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.network.handling.IPayloadHandler
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.api.toMinecraft
import org.valkyrienskies.mod.client.debug.renderer.VSDebugPacketRenderer
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.command.arguments.ShipArgument
import java.util.UUID

class VSShipPositionDebugPacket(val shipId: ShipId, val worldPos: AABB, var infos: String?) : CustomPacketPayload {

    constructor(ship: Ship, infos: List<String>?) : this(
        ship, AABB.unitCubeFromLowerCorner(ship.worldAABB.center(Vector3d()).toMinecraft()).move(-0.5, -0.5, -0.5).deflate(0.75), infos
    )

    constructor(ship: Ship, worldBlockPos: AABB, infos: List<String>?) : this(ship.id, worldBlockPos, infos?.joinToString("\n") ?: "")

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    data class ShipListWithUpdateTime(var shipList: MutableList<ShipId>, var updateTime: Int, var showInfo: Boolean)


    companion object {
        fun handleCommand(ctx: CommandContext<CommandSourceStack>, showInfo: Boolean = false, updateTime: Int = 200): Int {
            val shipId: ShipId = ShipArgument.getShip(ctx, "ship").id
            val list = listener.computeIfAbsent(ctx.source.player!!.gameProfile.id!!) {
                ShipListWithUpdateTime(ArrayList(), updateTime, showInfo)
            }
            list.showInfo = showInfo
            list.updateTime = updateTime

            if (list.shipList.contains(shipId))
                list.shipList.remove(shipId)
            else
                list.shipList.add(shipId)
            return 0;
        }

        val data: VSDebugPacketInfo<VSShipPositionDebugPacket> =
            VSDebugPacketInfo(
                ValkyrienSkiesMod.of("vs_ship_position_debug"),
                StreamCodec.composite(
                    ByteBufCodecs.VAR_LONG,
                    VSShipPositionDebugPacket::shipId,
                    VSExtraStreamCodecs.AABB_CODEC,
                    VSShipPositionDebugPacket::worldPos,
                    ByteBufCodecs.STRING_UTF8,
                    VSShipPositionDebugPacket::infos
                ) { shipId: Long, worldBlockPos: AABB, showInfo ->
                    VSShipPositionDebugPacket(shipId, worldBlockPos, showInfo)
                },
                {IPayloadHandler{ packet, ctx ->
                    (VSDebugRenderers.POSITION_DEBUG_RENDERER.renderer as VSDebugPacketRenderer<VSShipPositionDebugPacket>).handle(packet, ctx)
                }},
                { vs ->
                    vs.then(literal("debug")
                        .then(literal("pos")
                            .then(argument("ship", ShipArgument.ships())
                                .then(argument("showInfo", BoolArgumentType.bool())
                                    .then(argument("updateTime", IntegerArgumentType.integer(0))
                                        .executes { ctx ->
                                            handleCommand(ctx, BoolArgumentType.getBool(ctx, "showInfo"), IntegerArgumentType.getInteger(ctx, "updateTime"))
                                        }
                                    ).executes { ctx ->
                                        handleCommand(ctx, BoolArgumentType.getBool(ctx, "showInfo"))
                                    }
                                ).executes(VSShipPositionDebugPacket::handleCommand)
                            )
                        )
                    )
                }
            )

        val listener: MutableMap<UUID, ShipListWithUpdateTime> = HashMap()
    }
}
