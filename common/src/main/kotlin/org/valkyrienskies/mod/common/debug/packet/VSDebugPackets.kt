package org.valkyrienskies.mod.common.debug.packet

import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import org.valkyrienskies.core.internal.joints.VSDistanceJoint
import org.valkyrienskies.core.internal.joints.VSFixedJoint
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSJointAndId
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointType
import org.valkyrienskies.core.internal.joints.VSPrismaticJoint
import org.valkyrienskies.core.internal.joints.VSSphericalJoint
import org.valkyrienskies.mod.common.debug.packet.joint.VSDefaultJointDebugPacket
import org.valkyrienskies.mod.common.debug.packet.joint.VSDistanceJointDebugPacket
import org.valkyrienskies.mod.common.debug.packet.joint.VSFixedJointDebugPacket
import org.valkyrienskies.mod.common.debug.packet.joint.VSPrismaticJointDebugPacket
import org.valkyrienskies.mod.common.debug.packet.joint.VSSphericalJointDebugPacket
import java.util.function.BiFunction
import java.util.function.Function

enum class VSDebugPackets(val data: VSDebugPacketInfo<out CustomPacketPayload>) {
    POSITION_DEBUG_PACKET(VSShipPositionDebugPacket.data),

    DEFAULT_JOINT_DEBUG_PACKET(VSDefaultJointDebugPacket.data),
    FIXED_JOINT_DEBUG_PACKET(VSFixedJointDebugPacket.data),
    DISTANCE_JOINT_DEBUG_PACKET(VSDistanceJointDebugPacket.data),
    PRISMATIC_JOINT_DEBUG_PACKET(VSPrismaticJointDebugPacket.data),
    SPHERICAL_JOINT_DEBUG_PACKET(VSSphericalJointDebugPacket.data)
}

fun VSJoint.toDebugPacket(jointId: VSJointId) = VSJointToPacket.get(jointId,this)

fun VSJointAndId.toDebugPacket() = this.joint.toDebugPacket(this.jointId)

enum class VSJointToPacket(val constructor: BiFunction<VSJointId, VSJoint, VSDefaultJointDebugPacket>) {
    DEFAULT({id, joint -> VSDefaultJointDebugPacket(id, joint)}),
    FIXED({id, joint -> VSFixedJointDebugPacket(id, joint as VSFixedJoint)}),
    DISTANCE({id, joint -> VSDistanceJointDebugPacket(id, joint as VSDistanceJoint)}),
    PRISMATIC({id, joint -> VSPrismaticJointDebugPacket(id, joint as VSPrismaticJoint)}),
    SPHERICAL({id, joint -> VSSphericalJointDebugPacket(id, joint as VSSphericalJoint)}),
    REVOLUTE(DEFAULT.constructor),
    GEAR(DEFAULT.constructor),
    RACK_AND_PINION(DEFAULT.constructor),
    D6(DEFAULT.constructor);

    fun get(jointId: VSJointId, joint: VSJoint): VSDefaultJointDebugPacket =
        constructor.apply(jointId, joint)

    companion object {
        fun get(type: VSJointType): VSJointToPacket {
            val ordinal: Int = type.ordinal + 1
            if (ordinal > VSJointToPacket.entries.size)
                return DEFAULT
            return VSJointToPacket.entries[ordinal]
        }

        fun get(jointId: VSJointId, joint: VSJoint): VSDefaultJointDebugPacket =
            Companion.get(joint.jointType).get(jointId, joint)
    }
}
