package org.valkyrienskies.mod.common.debug.packet.joint;

import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.neoforged.neoforge.network.handling.IPayloadHandler
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType
import org.valkyrienskies.core.internal.joints.VSSphericalJoint
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.client.debug.renderer.joint.VSSphericalJointDebugRenderer
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.debug.packet.VSDebugPacketInfo
import org.valkyrienskies.mod.common.debug.packet.VSExtraStreamCodecs
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class VSSphericalJointDebugPacket(
    id: VSJointId,
    shipId0: ShipId?,
    pose0: VSJointPose,
    shipId1: ShipId?,
    pose1: VSJointPose,
    maxForceTorque: VSJointMaxForceTorque?,
    compliance: Double,

    val limitCone: VSD6Joint.LimitCone?
) : VSDefaultJointDebugPacket(
    VSJointType.SPHERICAL,
    id,
    shipId0,
    pose0,
    shipId1,
    pose1,
    maxForceTorque,
    compliance
) {
    constructor(basePacket: VSDefaultJointDebugPacket, limitCone: VSD6Joint.LimitCone?) : this(basePacket.jointId, basePacket.shipId0, basePacket.pose0, basePacket.shipId1, basePacket.pose1, basePacket.maxForceTorque, basePacket.compliance, limitCone)

    constructor(jointId: VSJointId, joint: VSSphericalJoint) : this(jointId, joint.shipId0, joint.pose0, joint.shipId1, joint.pose1, joint.maxForceTorque, joint.compliance, joint.limitCone)

    override fun toJoint(): VSSphericalJoint {
        return VSSphericalJoint(shipId0, pose0, shipId1, pose1, maxForceTorque, compliance, limitCone);
    }

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    companion object {
        val data: VSDebugPacketInfo<VSSphericalJointDebugPacket> = VSDebugPacketInfo(
            ValkyrienSkiesMod.of("spherical_joint_debug"),
            StreamCodec.composite(
                VSDefaultJointDebugPacket.data.codec,
                {p -> p as VSDefaultJointDebugPacket},
                ByteBufCodecs.optional(VSExtraStreamCodecs.LimitCone_CODEC),
                {p -> Optional.ofNullable(p.limitCone)},
                { d, l -> VSSphericalJointDebugPacket(d, l.getOrNull())}
            ),
            {IPayloadHandler{ packet, ctx ->
                (VSDebugRenderers.SPHERICAL_JOINT_DEBUG_RENDER.renderer as VSSphericalJointDebugRenderer).handle(packet, ctx)
            }}
        )
    }
}
