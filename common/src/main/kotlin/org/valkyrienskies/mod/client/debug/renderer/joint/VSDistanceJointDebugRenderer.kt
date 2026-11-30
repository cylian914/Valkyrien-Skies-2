package org.valkyrienskies.mod.client.debug.renderer.joint

import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.neoforged.neoforge.network.handling.IPayloadContext
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.mod.common.debug.packet.joint.VSDefaultJointDebugPacket

class VSDistanceJointDebugRenderer : VSDefaultJointDebugRenderer<VSDefaultJointDebugPacket>() {
    override val color: Color = Color(1f, .5f, .5f)
}
