package org.valkyrienskies.mod.common.debug.packet.joint

import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.neoforged.neoforge.network.handling.IPayloadHandler
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.internal.joints.VSFixedJoint
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType.FIXED
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.client.debug.renderer.joint.VSDefaultJointDebugRenderer
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.debug.packet.VSDebugPacketInfo

class VSFixedJointDebugPacket(
    id: VSJointId,
    shipId0: ShipId?,
    pose0: VSJointPose,
    shipId1: ShipId?,
    pose1: VSJointPose,
    maxForceTorque: VSJointMaxForceTorque?,
    compliance: Double
) : VSDefaultJointDebugPacket(
    FIXED,
    id,
    shipId0,
    pose0,
    shipId1,
    pose1,
    maxForceTorque,
    compliance
) {
    constructor(basePacket: VSDefaultJointDebugPacket) :
        this(basePacket.jointId, basePacket.shipId0, basePacket.pose0, basePacket.shipId1, basePacket.pose1, basePacket.maxForceTorque, basePacket.compliance)

    constructor(jointId: VSJointId, joint: VSFixedJoint):
        this(jointId, joint.shipId0, joint.pose0, joint.shipId1, joint.pose1, joint.maxForceTorque, joint.compliance)

    override fun toJoint(): VSFixedJoint {
        return VSFixedJoint(shipId0, pose0, shipId1, pose1, maxForceTorque, compliance)
    }

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    companion object {
        val data: VSDebugPacketInfo<VSFixedJointDebugPacket> = VSDebugPacketInfo(
            ValkyrienSkiesMod.of("fixed_joint_debug"),
            StreamCodec.composite(
                VSDefaultJointDebugPacket.data.codec,
                { p: VSFixedJointDebugPacket -> (p as VSDefaultJointDebugPacket) },
                { p: VSDefaultJointDebugPacket -> VSFixedJointDebugPacket(p)}
            ),
            {IPayloadHandler{packet, ctx ->
                (VSDebugRenderers.DEFAULT_JOINT_DEBUG_RENDERER.renderer as VSDefaultJointDebugRenderer<VSDefaultJointDebugPacket>).handle(packet as VSDefaultJointDebugPacket, ctx)
            }}
        )
    }

}
