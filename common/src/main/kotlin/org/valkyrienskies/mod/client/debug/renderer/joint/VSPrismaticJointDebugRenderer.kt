package org.valkyrienskies.mod.client.debug.renderer.joint;

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.logging.LogUtils
import net.fabricmc.loader.impl.lib.sat4j.core.Vec
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.world.phys.AABB
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.ClientShip
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSPrismaticJoint
import org.valkyrienskies.mod.api.shipWorld
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.api.toMinecraft
import org.valkyrienskies.mod.api.transformPosition
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderUtil
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.common.VSClientGameUtils.transformRenderWithShip
import org.valkyrienskies.mod.common.debug.packet.joint.VSPrismaticJointDebugPacket

class VSPrismaticJointDebugRenderer : VSDefaultJointDebugRenderer<VSPrismaticJointDebugPacket>() {
    override fun renderJoint(
        joint: VSJoint, poseStack: PoseStack, multiBufferSource: MultiBufferSource, d: Double, e: Double, f: Double
    ) {
        super.renderJoint(joint, poseStack, multiBufferSource, d, e, f)
        val castedJoint: VSPrismaticJoint = joint as VSPrismaticJoint
        castedJoint.linearLimitPair?.render(
            joint.pose0,
            Minecraft.getInstance().shipWorld?.loadedShips?.getById(joint.shipId0!!), cubeSize(),
            poseStack, multiBufferSource, d, e, f
        )
    }

    override val color: Color = Color(0f, 0f, .5f)
}
