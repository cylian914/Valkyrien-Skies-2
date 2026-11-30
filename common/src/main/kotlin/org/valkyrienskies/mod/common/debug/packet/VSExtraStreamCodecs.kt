package org.valkyrienskies.mod.common.debug.packet

import io.netty.buffer.ByteBuf
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.api.toMinecraft
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

object VSExtraStreamCodecs {
    val AABB_CODEC: StreamCodec<FriendlyByteBuf, AABB> = StreamCodec.composite(
        ByteBufCodecs.DOUBLE,
        AABB::minX,
        ByteBufCodecs.DOUBLE,
        AABB::minY,
        ByteBufCodecs.DOUBLE,
        AABB::minZ,
        ByteBufCodecs.DOUBLE,
        AABB::maxX,
        ByteBufCodecs.DOUBLE,
        AABB::maxY,
        ByteBufCodecs.DOUBLE,
        AABB::maxZ,
    ) { minX: Double, minY: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double ->
        AABB(minX, minY, minZ, maxX, maxY, maxZ)
    }

    val VSJointType_CODEC: StreamCodec<ByteBuf, VSJointType> =
        ByteBufCodecs.idMapper(VSJointType.entries::get, VSJointType::ordinal)

    val Vec3_CODEC: StreamCodec<ByteBuf, Vec3> = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, {v -> v.x},
        ByteBufCodecs.DOUBLE, {v -> v.y},
        ByteBufCodecs.DOUBLE, {v -> v.z},
        {x, y, z -> Vec3(x, y, z)}
    )

    val Vector3d_CODEC: StreamCodec<ByteBuf, Vector3d> = Vec3_CODEC.map(
        Vec3::toJOML,
        Vector3d::toMinecraft
    )

    val Vector3dc_CODEC: StreamCodec<ByteBuf, Vector3dc> = Vector3d_CODEC.map(
        {v -> v as Vector3dc},
        {v -> v as Vector3d}
        )

    val Quaterniond_CODEC: StreamCodec<ByteBuf, Quaterniond> = StreamCodec.composite(
        ByteBufCodecs.DOUBLE, {v -> v.x},
        ByteBufCodecs.DOUBLE, {v -> v.y},
        ByteBufCodecs.DOUBLE, {v -> v.z},
        ByteBufCodecs.DOUBLE, {v -> v.w},
        {x, y, z, w -> Quaterniond(x, y, z, w)}
    )

    val Quaterniondc_CODEC: StreamCodec<ByteBuf, Quaterniondc> = Quaterniond_CODEC.map(
        {q -> q as Quaterniondc},
        {q -> q as Quaterniond}
    )

    val VSJointPose_CODEC: StreamCodec<ByteBuf, VSJointPose> = StreamCodec.composite(
        Vector3dc_CODEC, VSJointPose::pos,
        Quaterniondc_CODEC, VSJointPose::rot,
        {pos, rot -> VSJointPose(pos, rot)}
    )

    val VSJointMaxForceTorque_CODEC: StreamCodec<ByteBuf, VSJointMaxForceTorque> = StreamCodec.composite(
        ByteBufCodecs.FLOAT,
        VSJointMaxForceTorque::maxForce,
        ByteBufCodecs.FLOAT,
        VSJointMaxForceTorque::maxTorque,
        {f, t -> VSJointMaxForceTorque(f, t)}
    )

    data class ShipAndPose(val shipid: ShipId?, val pos: VSJointPose)

    val VSShipAndPos_CODEC: StreamCodec<ByteBuf, ShipAndPose> = StreamCodec.composite(
        ByteBufCodecs.optional(ByteBufCodecs.VAR_LONG),
        {sp -> Optional.ofNullable(sp.shipid)},
        VSJointPose_CODEC,
        ShipAndPose::pos,
        {s, p -> ShipAndPose(s.getOrNull(), p)}
    )

    val LinearLimitPair_CODEC: StreamCodec<ByteBuf, VSD6Joint.LinearLimitPair> = StreamCodec.composite(
        ByteBufCodecs.FLOAT,
        VSD6Joint.LinearLimitPair::lowerLimit,
        ByteBufCodecs.FLOAT,
        VSD6Joint.LinearLimitPair::upperLimit,
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.restitution)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l-> Optional.ofNullable(l.bounceThreshold)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.stiffness)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.damping)},
        { l, u, r, b, s, d ->
            VSD6Joint.LinearLimitPair(l, u, r.getOrNull(), b.getOrNull(), s.getOrNull(), d.getOrNull())
        }
    )

    val LimitCone_CODEC: StreamCodec<ByteBuf, VSD6Joint.LimitCone> = StreamCodec.composite(
        ByteBufCodecs.FLOAT,
        VSD6Joint.LimitCone::yLimitAngle,
        ByteBufCodecs.FLOAT,
        VSD6Joint.LimitCone::zLimitAngle,
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.restitution)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l-> Optional.ofNullable(l.bounceThreshold)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.stiffness)},
        ByteBufCodecs.optional(ByteBufCodecs.FLOAT),
        { l -> Optional.ofNullable(l.damping)},
        { y, z, r, b, s, d ->
            VSD6Joint.LimitCone(y, z, r.getOrNull(), b.getOrNull(), s.getOrNull(), d.getOrNull())
        }
    )
}
