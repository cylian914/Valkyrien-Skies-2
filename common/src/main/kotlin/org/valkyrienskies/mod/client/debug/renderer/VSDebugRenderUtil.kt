package org.valkyrienskies.mod.client.debug.renderer

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.renderer.LevelRenderer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.debug.DebugRenderer
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Vector3f
import kotlin.math.cos
import kotlin.math.sin

object VSDebugRenderUtil {
    fun renderLine(
        poseStack: PoseStack, bufferSource: MultiBufferSource, pos1: Vector3f, pos2: Vector3f,
        camX: Float, camY: Float, camZ: Float, r: Int = 255, g: Int = 255, b: Int = 255, a: Float = 1f
    ) = renderLine(poseStack, bufferSource, pos1, pos2, camX, camY, camZ, r / 255.0f, g / 255.0f, b / 255.0f, a)

    fun renderLine(
        poseStack: PoseStack, bufferSource: MultiBufferSource, pos1: Vector3f, pos2: Vector3f,
        camX: Float, camY: Float, camZ: Float, r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
    ) = renderLine(poseStack, bufferSource, pos1.sub(camX, camY, camZ, Vector3f()), pos2.sub(camX, camY, camZ, Vector3f()),r, g, b, a)

    fun renderLine(
        poseStack: PoseStack, bufferSource: MultiBufferSource, pos1: Vector3f, pos2: Vector3f,
        r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f
    ) {
        val p: Pose = poseStack.last()
        val vconsumer: VertexConsumer = bufferSource.getBuffer(RenderType.lines())
        vconsumer.addVertex(p, pos1).setColor(r, g, b, a).setNormal(p, 0f, 0f, 0f)
        vconsumer.addVertex(p, pos2).setColor(r, g, b, a).setNormal(p, 0f, 0f, 0f)
    }

    fun renderEmptyBox(
        poseStack: PoseStack, bufferSource: MultiBufferSource, aabb: AABB, r: Int, g: Int = 255, b: Int = 255,
        a: Float = 1f
    ) = renderEmptyBox(
        poseStack, bufferSource.getBuffer(RenderType.lines()), aabb, r / 255f, g / 255f, b / 255f, a
    )

    fun renderEmptyBox(
        poseStack: PoseStack, bufferSource: MultiBufferSource, aabb: AABB, r: Float = 1f, g: Float = 1f, b: Float = 1f,
        a: Float = 1f
    ) = renderEmptyBox(poseStack, bufferSource.getBuffer(RenderType.lines()), aabb, r, g, b, a)

    fun renderEmptyBox(
        poseStack: PoseStack, vertexConsumer: VertexConsumer, aabb: AABB, r: Float = 1f, g: Float = 1f, b: Float = 1f,
        a: Float = 1f
    ) = LevelRenderer.renderLineBox(poseStack, vertexConsumer, aabb, r, g, b, a)

    /** render it facing the X axis, angle & offset in radiant*/
    fun renderCircleLine(poseStack: PoseStack, multiBufferSource: MultiBufferSource, x: Float, y: Float, z: Float, radius: Float,
        r: Float = 1f, g: Float = 1f, b: Float = 1f, a: Float = 1f, limitAngle: Float = (Math.PI*2).toFloat(), offset: Float = 0f, resolution: Int = 10) {
        val vertexConsumer = multiBufferSource.getBuffer(RenderType.lines())
        val pose = poseStack.last()

        var angle: Float = offset
        val step: Float = limitAngle / resolution
        vertexConsumer.addVertex(pose, x, y + (radius * Mth.sin(angle)), z + (radius * Mth.cos(angle))).setColor(r, g, b, a).setNormal(0f, 0f, 0f)
        angle += step
        for (i in 0..<(resolution - 1)) {
            vertexConsumer.addVertex(pose, x, y + (radius * Mth.sin(angle)), z + (radius * Mth.cos(angle))).setColor(r, g, b, a).setNormal(0f, 0f, 0f)
            vertexConsumer.addVertex(pose, x, y + (radius * Mth.sin(angle)), z + (radius * Mth.cos(angle))).setColor(r, g, b, a).setNormal(0f, 0f, 0f)
            angle += step
        }
        vertexConsumer.addVertex(pose, x, y + (radius * Mth.sin(limitAngle + offset)), z + (radius * Mth.cos(limitAngle + offset))).setColor(r, g, b, a).setNormal(0f, 0f, 0f)
    }

    fun renderListString(pos: Vec3, strings: List<String>, poseStack: PoseStack, multiBufferSource: MultiBufferSource, color: Int = -1) {
        val f: Double = pos.x() + 0.5
        val h: Double = pos.z() + 0.5

        var g: Double = pos.y() + 1.3
        for ((count, str) in strings.asReversed().withIndex()) {
            g += count * 0.15
            DebugRenderer.renderFloatingText(poseStack, multiBufferSource, str, f, g, h, color, 0.02f, true, 0.0f, true)
        }
    }
}
