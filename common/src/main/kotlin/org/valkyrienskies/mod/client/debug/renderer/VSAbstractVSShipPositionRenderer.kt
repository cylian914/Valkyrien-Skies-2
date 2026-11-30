package org.valkyrienskies.mod.client.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.common.debug.packet.VSShipPositionDebugPacket
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

abstract class VSAbstractVSShipPositionRenderer<PACKET : CustomPacketPayload> : VSDebugPacketRenderer<PACKET> {
    var shipMap: MutableMap<ShipId, Positions> = ConcurrentHashMap()

    override fun render(poseStack: PoseStack, bufferSource: MultiBufferSource, d: Double, e: Double, f: Double) {
        shipMap.forEach { (shipid, pos) ->
            preRender(shipid, pos)
            for (pn in pos.positionList) {
                renderAtPos(shipid, pos, pn, poseStack, bufferSource, d, e, f)
            }
            pos.removeExpired()
            postRender(shipid, pos)
        }
    }

    abstract fun preRender(shipId: ShipId, positions: Positions)

    abstract fun postRender(shipId: ShipId, positions: Positions)

    abstract fun renderAtPos(shipId: ShipId, positions: Positions, pos: PositionNode, poseStack: PoseStack, bufferSource: MultiBufferSource, d: Double, e: Double, f: Double)

    class Positions(var positionList: MutableList<PositionNode>) {
        fun add(pos: PositionNode) {
            positionList.add(pos)
        }

        fun removeExpired() {
            while (positionList.isNotEmpty() && positionList.first().gameTime + 200 < (Minecraft.getInstance().level!!.gameTime)) {
                val pos = positionList.removeFirst()
            }

        }
    }

    override fun clear() {
        shipMap.clear()
    }

    open class PositionNode(val worldPos: AABB, val gameTime: Long)

}
