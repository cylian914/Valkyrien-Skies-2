package org.valkyrienskies.mod.client.debug.renderer.joint;

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSSphericalJoint
import org.valkyrienskies.mod.api.shipWorld
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderUtil
import org.valkyrienskies.mod.common.debug.packet.joint.VSSphericalJointDebugPacket

class VSSphericalJointDebugRenderer : VSDefaultJointDebugRenderer<VSSphericalJointDebugPacket>() {

    override fun renderJoint(
        joint: VSJoint, poseStack: PoseStack, multiBufferSource: MultiBufferSource, camX: Double, camY: Double,
        camZ: Double
    ) {
        super.renderJoint(joint, poseStack, multiBufferSource, camX, camY, camZ)
        val castedJoint: VSSphericalJoint = joint as VSSphericalJoint
        joint.limitCone?.render(joint.pose0, castedJoint.shipId0?.let { Minecraft.getInstance().shipWorld?.loadedShips?.getById(it)},
            poseStack, multiBufferSource, camX, camY, camZ)
    }

    override val color: Color = Color(0f, 1f, 0f)
}
