package org.valkyrienskies.mod.common.blockentity

import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import org.joml.Quaterniond
import org.joml.Vector3d
import org.joml.Vector3f
import org.valkyrienskies.core.api.util.PhysTickOnly
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Axis
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Drive
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Drive.SLERP
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Drive.SWING
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Drive.TWIST
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Drive.Y
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6JointDrive
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Motion
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Motion.FREE
import org.valkyrienskies.core.internal.joints.VSD6Joint.D6Motion.LOCKED
import org.valkyrienskies.core.internal.joints.VSD6Joint.DrivePosition
import org.valkyrienskies.core.internal.joints.VSD6Joint.DriveVelocity
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.mod.api.toFloat
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.dimensionId
import org.valkyrienskies.mod.util.putQuatd
import org.valkyrienskies.mod.util.putVector3d
import java.util.EnumMap
import kotlin.Float.Companion

@OptIn(PhysTickOnly::class)
class TestHingeBlockEntity(blockPos: BlockPos, blockState: BlockState) : BlockEntity(
    ValkyrienSkiesMod.TEST_HINGE_BLOCK_ENTITY_TYPE, blockPos, blockState
) {
    var otherHingePos: BlockPos? = null
    @Volatile
    var constraintId: VSJointId? = null

    var hingeConstraint: VSD6Joint? = null

    private var makeConstraint = false

    override fun saveAdditional(tag: CompoundTag, provider: HolderLookup.Provider) {
        super.saveAdditional(tag, provider)
        val h = hingeConstraint ?: return

        tag.putLong("shipId0", h.shipId0 ?: -1)
        tag.putLong("shipId1", h.shipId1 ?: -1)
        tag.putVector3d("pos0", h.pose0.pos)
        tag.putVector3d("pos1", h.pose1.pos)
        tag.putQuatd("rot0", h.pose0.rot)
        tag.putQuatd("rot1", h.pose1.rot)
    }

    override fun loadAdditional(tag: CompoundTag, provider: HolderLookup.Provider) {
        super.loadAdditional(tag, provider)
        makeConstraint = true
    }

    fun makeConstrain() {
        if (hingeConstraint == null)
            return
        if (constraintId != null)
            ValkyrienSkiesMod.getOrCreateGTPA(level?.dimensionId!!).removeJoint(constraintId!!);
        var drives = EnumMap<D6Drive, D6JointDrive>(D6Drive::class.java)
        drives.put(
            SLERP, D6JointDrive(
                Float.MAX_VALUE, 0f,
                Float.MAX_VALUE, true
            )
        )
        var limit = EnumMap<D6Axis, D6Motion>(D6Axis::class.java)
        limit.put(D6Axis.TWIST, FREE)
        limit.put(D6Axis.SWING1, LOCKED)
        limit.put(D6Axis.SWING2, LOCKED)
        hingeConstraint = VSD6Joint(
            hingeConstraint!!.shipId0, hingeConstraint!!.pose0,
            hingeConstraint!!.shipId1, hingeConstraint!!.pose1,
            maxForceTorque = null, drives = drives,
            drivePosition = DrivePosition(
                VSJointPose(hingeConstraint!!.pose1.pos, Quaterniond().rotateX(Math.toRadians(rot), Quaterniond()))),
            motions = limit,
            driveVelocity = DriveVelocity(Vector3f(0f, 0f, 0f), Vector3f(0f, 0f, 0f))
        )
    }

    fun tick() {
        if (!dirty && !makeConstraint) return
        if (level !is ServerLevel) return
        makeConstraint = false
        dirty = false

        makeConstrain()
        if (hingeConstraint == null)
            return
        val level = level as ServerLevel
        ValkyrienSkiesMod.getOrCreateGTPA(level.dimensionId).addJoint(hingeConstraint!!, 4) {
            constraintId = it
        }
    }

    companion object {
        var rot: Double = 0.0
        var dirty: Boolean = false;
    }
}

