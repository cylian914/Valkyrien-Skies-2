package org.valkyrienskies.mod.common.debug.packet.joint

import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.neoforged.neoforge.network.handling.IPayloadHandler
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.internal.joints.VSFixedJoint
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.client.debug.renderer.joint.VSDefaultJointDebugRenderer
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.debug.packet.VSDebugPacketInfo
import org.valkyrienskies.mod.common.debug.packet.VSExtraStreamCodecs
import org.valkyrienskies.mod.common.debug.packet.VSExtraStreamCodecs.ShipAndPose
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

open class VSDefaultJointDebugPacket(val type: VSJointType, var jointId: VSJointId,
    val shipId0 : ShipId?,
    val pose0: VSJointPose,
    val shipId1 : ShipId?,
    val pose1: VSJointPose,
    val maxForceTorque: VSJointMaxForceTorque?,
    val compliance: Double) : CustomPacketPayload {

    constructor(jointId: VSJointId, joint: VSJoint) :
        this(joint.jointType, jointId, joint.shipId0, joint.pose0, joint.shipId1, joint.pose1, joint.maxForceTorque, joint.compliance)

    open fun toJoint() : VSJoint {
        return VSFixedJoint(shipId0, pose0, shipId1, pose1, maxForceTorque, compliance)
    }

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    companion object {
        val data: VSDebugPacketInfo<VSDefaultJointDebugPacket> = VSDebugPacketInfo(
            ValkyrienSkiesMod.of("default_joint_debug"),
            StreamCodec.composite(
                VSExtraStreamCodecs.VSJointType_CODEC,
                { p -> p.type },
                ByteBufCodecs.VAR_INT,
                VSDefaultJointDebugPacket::jointId,
                VSExtraStreamCodecs.VSShipAndPos_CODEC,
                { p -> ShipAndPose(p.shipId0, p.pose0) },
                VSExtraStreamCodecs.VSShipAndPos_CODEC,
                { p -> ShipAndPose(p.shipId1, p.pose1) },
                ByteBufCodecs.optional(VSExtraStreamCodecs.VSJointMaxForceTorque_CODEC),
                { packet -> Optional.ofNullable(packet.maxForceTorque) },
                ByteBufCodecs.DOUBLE,
                VSDefaultJointDebugPacket::compliance,
                { t, id, sp0, sp1, mft, c -> VSDefaultJointDebugPacket(t, id, sp0.shipid, sp0.pos, sp1.shipid, sp1.pos, mft.getOrNull(), c)}
            ),
            {IPayloadHandler{ p, ctx ->
                (VSDebugRenderers.DEFAULT_JOINT_DEBUG_RENDERER.renderer as VSDefaultJointDebugRenderer<VSDefaultJointDebugPacket>).handle(p, ctx)
            }}
        )
    }
}
