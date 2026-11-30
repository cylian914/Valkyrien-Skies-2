package org.valkyrienskies.mod.client.debug.renderer.joint

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.world.phys.AABB
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.ClientShip
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.mod.api.shipWorld
import org.valkyrienskies.mod.api.toMinecraft
import org.valkyrienskies.mod.api.transformPosition
import org.valkyrienskies.mod.client.debug.renderer.VSDebugPacketRenderer
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderUtil
import org.valkyrienskies.mod.common.VSClientGameUtils.transformRenderWithShip
import org.valkyrienskies.mod.common.debug.packet.joint.VSDefaultJointDebugPacket
import java.util.concurrent.ConcurrentHashMap

open class VSDefaultJointDebugRenderer<PACKET : VSDefaultJointDebugPacket> : VSDebugPacketRenderer<PACKET> {
    var jointList: MutableSet<VSJoint> = ConcurrentHashMap.newKeySet()

    override fun handle(packet: PACKET, payloadContext: IPayloadContext) {
        jointList.add(packet.toJoint())
    }

    override fun render(poseStack: PoseStack, multiBufferSource: MultiBufferSource, d: Double, e: Double, f: Double) {
        val j = jointList.iterator()
        while (j.hasNext()) {
            val joint = j.next()
            if (joint == null)
                j.remove()
            renderJoint(joint, poseStack, multiBufferSource, d, e, f)
        }
    }

    open fun cubeSize(): Double = 0.125

    open val color: Color =  Color(1f, 1f, 1f)

    open fun renderJoint(joint: VSJoint, poseStack: PoseStack, multiBufferSource: MultiBufferSource, camX: Double, camY: Double, camZ: Double) {
        joint.render(cubeSize(), poseStack, multiBufferSource, camX, camY, camZ, color.r, color.g, color.b, color.a)
    }

    override fun clear() {
        jointList.clear()
    }

    data class Color(val r: Float, val g: Float, val b: Float, val a: Float = 1f)

    /*
    enum class VSJointTypeWithColor(val r: Float, val g: Float, val b: Float, val a: Float = 1f) {
        FIXED(1f, 0f, 0f),
        DISTANCE(1f, .5f, .5f),
        PRISMATIC(0f, 0f, .5f),
        SPHERICAL(0f, 1f, 0f),
        REVOLUTE(0f, .5f, 0f),
        GEAR(0f, 1f, 0f),
        RACK_AND_PINION(1f, .5f, .5f),
        D6(0f, 1f, 1f)
    }
     */
}


