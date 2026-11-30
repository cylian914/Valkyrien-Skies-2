package org.valkyrienskies.mod.client.debug.renderer

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import org.valkyrienskies.mod.client.debug.renderer.joint.VSDistanceJointDebugRenderer
import org.valkyrienskies.mod.client.debug.renderer.joint.VSDefaultJointDebugRenderer
import org.valkyrienskies.mod.client.debug.renderer.joint.VSPrismaticJointDebugRenderer
import org.valkyrienskies.mod.client.debug.renderer.joint.VSSphericalJointDebugRenderer

enum class VSDebugRenderers(val renderer: VSDebugPacketRenderer<out CustomPacketPayload>) {
    POSITION_DEBUG_RENDERER(VSShipPositionDebugRenderer()),

    DEFAULT_JOINT_DEBUG_RENDERER(VSDefaultJointDebugRenderer()),
    DISTANCE_JOINT_DEBUG_RENDER(VSDistanceJointDebugRenderer()),
    PRISMATIC_JOINT_DEBUG_RENDER(VSPrismaticJointDebugRenderer()),
    SPHERICAL_JOINT_DEBUG_RENDER(VSSphericalJointDebugRenderer()),
}
