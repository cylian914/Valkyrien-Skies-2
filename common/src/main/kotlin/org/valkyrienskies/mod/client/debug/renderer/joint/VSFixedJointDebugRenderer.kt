package org.valkyrienskies.mod.client.debug.renderer.joint

import org.valkyrienskies.mod.common.debug.packet.joint.VSFixedJointDebugPacket

class VSFixedJointDebugRenderer : VSDefaultJointDebugRenderer<VSFixedJointDebugPacket>() {
    override val color: Color = Color(1f, 0f, 0f)
}
