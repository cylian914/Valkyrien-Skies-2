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
import org.valkyrienskies.core.internal.joints.VSJointType.PRISMATIC
import org.valkyrienskies.core.internal.joints.VSPrismaticJoint
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.client.debug.renderer.joint.VSPrismaticJointDebugRenderer
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.debug.packet.VSDebugPacketInfo
import org.valkyrienskies.mod.common.debug.packet.VSExtraStreamCodecs
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class VSPrismaticJointDebugPacket(
    id: VSJointId,
    shipId0: ShipId?,
    pose0: VSJointPose,
    shipId1: ShipId?,
    pose1: VSJointPose,
    maxForceTorque: VSJointMaxForceTorque?,
    compliance: Double,

    val linearLimitPair: VSD6Joint.LinearLimitPair?
) : VSDefaultJointDebugPacket(
    PRISMATIC,
    id,
    shipId0,
    pose0,
    shipId1,
    pose1,
    maxForceTorque,
    compliance
) {

    constructor(base: VSDefaultJointDebugPacket, linearLimitPair: VSD6Joint.LinearLimitPair?) :
        this(base.jointId, base.shipId0, base.pose0, base.shipId1, base.pose1, base.maxForceTorque, base.compliance,
            linearLimitPair)

    constructor(jointId: VSJointId, joint: VSPrismaticJoint) : this(jointId, joint.shipId0, joint.pose0, joint.shipId1, joint.pose1, joint.maxForceTorque, joint.compliance, joint.linearLimitPair)

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    override fun toJoint(): VSPrismaticJoint {
        return VSPrismaticJoint(shipId0, pose0, shipId1, pose1, maxForceTorque, compliance, linearLimitPair)
    }

    companion object {
        val data: VSDebugPacketInfo<VSPrismaticJointDebugPacket> = VSDebugPacketInfo(
            ValkyrienSkiesMod.of("prismatic_joint_debug"),
            StreamCodec.composite(
                VSDefaultJointDebugPacket.data.codec,
                {p -> p as VSDefaultJointDebugPacket},
                ByteBufCodecs.optional(VSExtraStreamCodecs.LinearLimitPair_CODEC),
                {p -> Optional.ofNullable(p.linearLimitPair)},
                {d, l -> VSPrismaticJointDebugPacket(d, l.getOrNull())}
            ),
            {IPayloadHandler{ packet, ctx ->
                (VSDebugRenderers.PRISMATIC_JOINT_DEBUG_RENDER.renderer as VSPrismaticJointDebugRenderer).handle(packet, ctx)
            }}
        )
    }
}
