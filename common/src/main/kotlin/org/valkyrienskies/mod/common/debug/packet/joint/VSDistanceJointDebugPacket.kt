package org.valkyrienskies.mod.common.debug.packet.joint

import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.neoforged.neoforge.network.handling.IPayloadHandler
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.internal.joints.VSDistanceJoint
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType.DISTANCE
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderers
import org.valkyrienskies.mod.client.debug.renderer.joint.VSDistanceJointDebugRenderer
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.debug.packet.VSDebugPacketInfo
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

class VSDistanceJointDebugPacket(
    id: VSJointId,
    shipId0: ShipId?,
    pose0: VSJointPose,
    shipId1: ShipId?,
    pose1: VSJointPose,
    maxForceTorque: VSJointMaxForceTorque?,
    compliance: Double,

    val minDistance: Float? = null,
    val maxDistance: Float? = null,
    val tolerance: Float? = null,
    val stiffness: Float? = null,
    val damping: Float? = null,
) : VSDefaultJointDebugPacket(
    DISTANCE,
    id,
    shipId0,
    pose0,
    shipId1,
    pose1,
    maxForceTorque,
    compliance
) {

    constructor(base: VSDefaultJointDebugPacket,
        minDistance: Float? = null,
        maxDistance: Float? = null,
        tolerance: Float? = null,
        stiffness: Float? = null,
        damping: Float? = null) :
        this(base.jointId, base.shipId0, base.pose0, base.shipId1,
            base.pose1, base.maxForceTorque, base.compliance,
            minDistance, maxDistance, tolerance,
            stiffness, damping)

    constructor(jointId: VSJointId, distanceJoint: VSDistanceJoint) :
        this(jointId, distanceJoint.shipId0, distanceJoint.pose0, distanceJoint.shipId1,
            distanceJoint.pose1, distanceJoint.maxForceTorque, distanceJoint.compliance,
            distanceJoint.minDistance, distanceJoint.maxDistance, distanceJoint.tolerance,
            distanceJoint.stiffness, distanceJoint.damping)

    override fun toJoint(): VSDistanceJoint {
        return VSDistanceJoint(shipId0, pose0, shipId1, pose1, maxForceTorque, compliance, minDistance, maxDistance, tolerance, stiffness, damping)
    }

    override fun type(): Type<out CustomPacketPayload> {
        return data.type
    }

    companion object {
        val data: VSDebugPacketInfo<VSDistanceJointDebugPacket> = VSDebugPacketInfo(
            ValkyrienSkiesMod.of("distance_joint_debug"),
            StreamCodec.composite(
                VSDefaultJointDebugPacket.data.codec,
                { p -> p as VSDefaultJointDebugPacket },
                ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
                {p -> Optional.ofNullable(p.minDistance)},
                ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
                {p -> Optional.ofNullable(p.maxDistance)},
                ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
                {p -> Optional.ofNullable(p.tolerance)},
                ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
                {p -> Optional.ofNullable(p.stiffness)},
                ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
                {p -> Optional.ofNullable(p.damping)},
                {data, mind, maxd, t, s, d -> VSDistanceJointDebugPacket(data, mind.getOrNull(), mind.getOrNull(), t.getOrNull(), s.getOrNull(), d.getOrNull())}
            ),
            {IPayloadHandler{packet, ctx ->
                (VSDebugRenderers.DISTANCE_JOINT_DEBUG_RENDER.renderer as VSDistanceJointDebugRenderer).handle(packet, ctx)
            }}
        )
    }
}
