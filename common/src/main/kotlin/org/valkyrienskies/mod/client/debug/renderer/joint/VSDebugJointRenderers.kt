package org.valkyrienskies.mod.client.debug.renderer.joint

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.simibubi.create.api.registry.SimpleRegistry.Multi
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.world.phys.AABB
import org.joml.Quaterniondc
import org.joml.Quaternionf
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.ClientShip
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.mod.api.shipWorld
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.api.toMinecraft
import org.valkyrienskies.mod.api.transformPosition
import org.valkyrienskies.mod.client.debug.renderer.VSDebugRenderUtil
import org.valkyrienskies.mod.common.VSClientGameUtils.transformRenderWithShip

fun VSJoint.render(
    cubesize: Double, poseStack: PoseStack, multiBufferSource: MultiBufferSource,
    camX: Double, camY: Double, camZ: Double, r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
) {
    var pos1: Vector3d = Vector3d(this.pose0.pos)
    var ship1: ClientShip? = null
    if (this.shipId0 != null)
        ship1 = Minecraft.getInstance().shipWorld?.loadedShips?.getById(this.shipId0!!)
    var aabb1: AABB = AABB(pos1.toMinecraft(), pos1.toMinecraft()).inflate(cubesize)

    var pos2: Vector3d = Vector3d(this.pose1.pos)
    var ship2: ClientShip? = null
    if (this.shipId1 != null)
        ship2 = Minecraft.getInstance().shipWorld?.loadedShips?.getById(this.shipId1!!)
    var aabb2: AABB = AABB(pos2.toMinecraft(), pos2.toMinecraft()).inflate(cubesize)


    poseStack.pushPose()
    var renderAABB: AABB = aabb1
    if (ship1 != null) {
        transformRenderWithShip(
            ship1.renderTransform, poseStack,
            renderAABB.center.x(), renderAABB.center.y(), renderAABB.center.z(),
            camX, camY, camZ
        )
        renderAABB = renderAABB.move(renderAABB.center.multiply(-1.0, -1.0, -1.0))
    } else
        renderAABB = renderAABB.move(-camX, -camY, -camZ)
    VSDebugRenderUtil.renderEmptyBox(poseStack, multiBufferSource, renderAABB, r, g, b, a)

    poseStack.popPose()
    poseStack.pushPose()
    renderAABB = aabb2
    if (ship2 != null) {
        transformRenderWithShip(
            ship2.renderTransform, poseStack,
            renderAABB.center.x(), renderAABB.center.y(), renderAABB.center.z(),
            camX, camY, camZ
        )
        renderAABB = renderAABB.move(renderAABB.center.multiply(-1.0, -1.0, -1.0))
    } else
        renderAABB = renderAABB.move(-camX, -camY, -camZ)
    VSDebugRenderUtil.renderEmptyBox(poseStack, multiBufferSource, renderAABB, r, g, b, a)
    poseStack.popPose()

    VSDebugRenderUtil.renderLine(
        poseStack, multiBufferSource,
        (ship1?.renderTransform?.shipToWorld?.transformPosition(aabb1.center) ?: aabb1.center).toVector3f(),
        (ship2?.renderTransform?.shipToWorld?.transformPosition(aabb2.center) ?: aabb2.center).toVector3f(),
        camX.toFloat(), camY.toFloat(), camZ.toFloat(), r, g, b, a
    )
}

fun VSD6Joint.LinearLimitPair.render(
    renderPos: VSJointPose, ship: ClientShip?, cubesize: Double,
    poseStack: PoseStack, bufferSource: MultiBufferSource, camX: Double, camY: Double, camZ: Double
) =
    this.render(
        renderPos, ship, cubesize / 2, cubesize * 1.1, cubesize * 1.1, poseStack,
        bufferSource.getBuffer(RenderType.lines()), camX, camY, camZ
    )

fun VSD6Joint.LinearLimitPair.render(
    renderPos: VSJointPose, ship: ClientShip?,
    cubesizeX: Double, cubesizeY: Double, cubesizeZ: Double,
    poseStack: PoseStack, vertexConsumer: VertexConsumer, camX: Double, camY: Double, camZ: Double,
    r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
) {

    var rot: Quaterniondc = renderPos.rot
    var v1: Vector3d =
        rot.transform(Vector3d(this.lowerLimit.toDouble(), 0.0, 0.0)).add(renderPos.pos)
    var v2: Vector3d =
        rot.transform(Vector3d(this.upperLimit.toDouble(), 0.0, 0.0)).add(renderPos.pos)
    val inflation = rot.transform(cubesizeX, cubesizeY, cubesizeY, Vector3d())
    val aabb = AABB(v1.toMinecraft(), v2.toMinecraft()).inflate(inflation.x, inflation.y, inflation.z)
    var renderAABB = aabb.toJOML().toMinecraft()
    poseStack.pushPose()
    if (ship != null) {
        transformRenderWithShip(
            ship.renderTransform, poseStack,
            renderAABB.center.x(), renderAABB.center.y(), renderAABB.center.z(),
            camX, camY, camZ
        )
        renderAABB = renderAABB.move(renderAABB.center.multiply(-1.0, -1.0, -1.0))
    } else
        renderAABB = renderAABB.move(-camX, -camY, -camZ)
    VSDebugRenderUtil.renderEmptyBox(poseStack, vertexConsumer, renderAABB, r, g, b, a)
    poseStack.popPose()
}

fun VSD6Joint.LimitCone.render(
    renderPos: VSJointPose, ship: ClientShip?,
    poseStack: PoseStack, vertexConsumer: MultiBufferSource, camX: Double, camY: Double, camZ: Double,
    r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
) {
    var rot: Quaterniondc = renderPos.rot
    var pos = renderPos.pos
    poseStack.pushPose()
    poseStack.mulPose(Quaternionf(rot))
    if (ship != null) {
        transformRenderWithShip(
            ship.renderTransform, poseStack,
            pos.x(), pos.y(), pos.z(),
            camX, camY, camZ
        )
    } else {
        poseStack.translate(-camX, -camY, -camZ)
        poseStack.translate(pos.x(), pos.y(), pos.z())
    }
    VSDebugRenderUtil.renderCircleLine(poseStack, vertexConsumer, 0f, 0f, 0f, 1f, r, g, b, a, this.yLimitAngle)
    poseStack.mulPose(Quaternionf().rotateZ(90f))
    VSDebugRenderUtil.renderCircleLine(poseStack, vertexConsumer, 0f, 0f, 0f, 1f, r, 0f, 0f, a, this.zLimitAngle)
    poseStack.popPose()
}
