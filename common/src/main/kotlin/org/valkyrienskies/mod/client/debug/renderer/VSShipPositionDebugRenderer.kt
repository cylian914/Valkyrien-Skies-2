package org.valkyrienskies.mod.client.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.mod.common.debug.packet.VSShipPositionDebugPacket
import java.util.concurrent.CopyOnWriteArrayList

class VSShipPositionDebugRenderer : VSAbstractVSShipPositionRenderer<VSShipPositionDebugPacket>() {
    override fun handle(packet: VSShipPositionDebugPacket, payloadContext: IPayloadContext) {
        var poses: Positions =  shipMap.computeIfAbsent(packet.shipId) {
            Positions(CopyOnWriteArrayList())
        }

        poses.add(PositionNodeWithString(packet.worldPos, Minecraft.getInstance().level?.gameTime ?: 0, packet.infos?.split("\n") ))
    }


    var distanceReached: Float = 0.0f;
    var lastCenterPos: Vec3? = null

    override fun preRender(shipId: ShipId, positions: Positions) {
        distanceReached = 0.0f;
        lastCenterPos = null
    }

    override fun postRender(shipId: ShipId, positions: Positions) {
        distanceReached = 0.0f;
        lastCenterPos = null
    }


    override fun renderAtPos(shipId: ShipId, positions: Positions, pos: PositionNode, poseStack: PoseStack, bufferSource: MultiBufferSource, d: Double, e: Double, f: Double) {
        val vertexConsumer: VertexConsumer = bufferSource.getBuffer(RenderType.lines())
        val posForCam: AABB = pos.worldPos.move(-d, -e, -f)
        LevelRenderer.renderLineBox(poseStack, vertexConsumer, posForCam.deflate(0.00125 * (Minecraft.getInstance().level!!.gameTime - pos.gameTime)),
            250.0f / 255.0f, 194.0f / 255.0f, 19.0f / 255.0f, 1.0f)
        if ((lastCenterPos == null || lastCenterPos!!.distanceTo(posForCam.center) > 1) && (pos as PositionNodeWithString).infos != null) {
            VSDebugRenderUtil.renderListString(pos.worldPos.center, pos.infos!!, poseStack, bufferSource)
        }
        if (lastCenterPos != null) {
            VSDebugRenderUtil.renderLine(poseStack, bufferSource, lastCenterPos!!.toVector3f(), posForCam.center.toVector3f(), 250.0f / 255.0f, 194.0f / 255.0f, 19.0f / 255.0f, 1.0f)
        }
        lastCenterPos = posForCam.center
    }

    class PositionNodeWithString(worldPos: AABB, gameTime: Long, var infos: List<String>?) : PositionNode(worldPos, gameTime)
}
