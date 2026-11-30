package org.valkyrienskies.mod.common.command.commands

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.datafixers.util.Function7
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.ClickEvent.Action.SUGGEST_COMMAND
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.HoverEvent.Action
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Vector3d
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.core.api.ships.properties.ShipId
import org.valkyrienskies.core.internal.joints.VSD6Joint
import org.valkyrienskies.core.internal.joints.VSDistanceJoint
import org.valkyrienskies.core.internal.joints.VSFixedJoint
import org.valkyrienskies.core.internal.joints.VSGearJoint
import org.valkyrienskies.core.internal.joints.VSJoint
import org.valkyrienskies.core.internal.joints.VSJoint.Companion.DEFAULT_COMPLIANCE
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.joints.VSJointMaxForceTorque
import org.valkyrienskies.core.internal.joints.VSJointPose
import org.valkyrienskies.core.internal.joints.VSJointType
import org.valkyrienskies.core.internal.joints.VSPrismaticJoint
import org.valkyrienskies.core.internal.joints.VSRackAndPinionJoint
import org.valkyrienskies.core.internal.joints.VSRevoluteJoint
import org.valkyrienskies.core.internal.joints.VSSphericalJoint
import org.valkyrienskies.core.internal.joints.VSSpringJoint
import org.valkyrienskies.mod.api.dimensionId
import org.valkyrienskies.mod.api.getShipById
import org.valkyrienskies.mod.api.getShipManagingBlock
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.common.ValkyrienSkiesMod
import org.valkyrienskies.mod.common.command.arguments.ArgumentUtil.ArgBuilder
import org.valkyrienskies.mod.common.command.arguments.InShipVec3Argument
import org.valkyrienskies.mod.common.command.arguments.RelativeVector3
import org.valkyrienskies.mod.common.command.arguments.RelativeVector3Argument
import org.valkyrienskies.mod.common.command.arguments.ShipArgument
import org.valkyrienskies.mod.common.command.toNiceString
import org.valkyrienskies.mod.common.debug.packet.toDebugPacket
import org.valkyrienskies.mod.common.getShipManagingPos
import org.valkyrienskies.mod.common.util.GameToPhysicsAdapter
import kotlin.reflect.KParameter
import kotlin.reflect.full.primaryConstructor

object JointCommand {
    private const val JOINT_LIST_HEADER = "command.valkyrienskies.joint.list.header"
    private const val NO_JOINT_ON_SHIP = "command.valkyrienskies.joint.list.ship.empty"
    private const val JOINT_ON_SHIP_LIST = "command.valkyrienskies.joint.list.ship.joint"
    private const val JOINT_ON_SHIP_SUCCESS = "command.valkyrienskies.joint.list.ship.success"
    private const val JOINT_INFO_SHIP = "command.valkyrienskies.joint.info.ship"

    fun register(vs: LiteralArgumentBuilder<CommandSourceStack>) {
        vs.then(literal("joint")
            .then(literal("listSupported")
                .executes { ctx ->
                    ctx.source.sendSystemMessage(Component.translatable(JOINT_LIST_HEADER))
                    for (joint in VSJointType.entries) {
                        ctx.source.sendSuccess({ Component.literal("    " + joint.name.lowercase()) }, false)
                    }
                    return@executes 0
                })
            .then(literal("list")
                .then(argument("ship", ShipArgument.ships())
                    .executes { ctx ->
                        val gtpa = ValkyrienSkiesMod.getOrCreateGTPA(ctx.source.level.dimensionId)
                        val shipid = ShipArgument.getShip(ctx, "ship").id
                        val jointIds: Set<VSJointId>? = gtpa.getJointsFromShip(shipid)
                        if (jointIds == null) {
                            ctx.source.sendSuccess({ Component.translatable(NO_JOINT_ON_SHIP)},false)
                            return@executes 0
                        }
                        ctx.source.sendSuccess({ Component.translatable(JOINT_ON_SHIP_SUCCESS)}, false)
                        for (jid in jointIds) {
                            val joint: VSJoint = gtpa.getJointById(jid) ?: continue
                            val pos = (if (joint.shipId1 == shipid) joint.pose1 else joint.pose0).pos
                            ctx.source.sendSuccess({
                                Component.translatable(JOINT_ON_SHIP_LIST, joint.jointType.name.lowercase(), pos.toNiceString())
                                    .withStyle { style ->
                                        style.withClickEvent(ClickEvent(SUGGEST_COMMAND, "/vs joint info $jid"))
                                            .withHoverEvent(HoverEvent(Action.SHOW_TEXT, Component.literal("/vs joint info $jid")))
                                    }
                            }, false)
                        }
                        return@executes jointIds.size
                    }))
            .then(literal("info")
                .then(argument("jid", IntegerArgumentType.integer())
                    .executes { ctx ->
                        val jid = IntegerArgumentType.getInteger(ctx, "jid")
                        val gtpa = ValkyrienSkiesMod.getOrCreateGTPA(ctx.source.level.dimensionId)
                        val joint: VSJoint = gtpa.getJointById(jid) ?: return@executes -1

                        ctx.source.sendSuccess({
                            Component.translatable("command.valkyrienskies.joint.info.jointtype", joint.jointType.name.lowercase())
                        }, false)

                        ctx.source.sendSuccess({
                            Component.translatable(
                                JOINT_INFO_SHIP,
                                joint.pose0.pos.toNiceString(),
                                joint.pose0.rot.toNiceString()
                            ).withStyle{ s ->
                                val b = BlockPos.containing(joint.pose0.pos.x(), joint.pose0.pos.y(), joint.pose0.pos.z())
                                s.withClickEvent(ClickEvent(SUGGEST_COMMAND, "/tp @s ${b.x} ${b.y} ${b.z}"))
                                    .withHoverEvent(HoverEvent(Action.SHOW_TEXT, Component.literal("/tp @s ${b.x} ${b.y} ${b.z}")))
                            }.let { c ->
                                if (joint.shipId0 == null)
                                    c.append(Component.translatable("command.valkyrienskies.joint.info.ground").setStyle(c.style))
                                else {
                                    val ship = ctx.source.level.getShipById(joint.shipId0!!)
                                    if (ship == null)
                                        //trashlin doesn't support assign on condition so need to repeat code
                                        c.append(Component.translatable("command.valkyrienskies.joint.info.ground").setStyle(c.style))
                                    else
                                        c.append(Component.literal("(" + ship.slug + ")").setStyle(c.style))
                                }
                            }
                        }, false)

                        ctx.source.sendSuccess({
                            Component.translatable(
                                JOINT_INFO_SHIP,
                                joint.pose1.pos.toNiceString(),
                                joint.pose1.rot.toNiceString()
                            ).withStyle{ s ->
                                val b = BlockPos.containing(joint.pose1.pos.x(), joint.pose1.pos.y(), joint.pose1.pos.z())
                                s.withClickEvent(ClickEvent(SUGGEST_COMMAND, "/tp @s ${b.x} ${b.y} ${b.z}"))
                                    .withHoverEvent(HoverEvent(Action.SHOW_TEXT, Component.literal("/tp @s ${b.x} ${b.y} ${b.z}")))
                            }.let { c ->
                                if (joint.shipId1 == null)
                                    c.append(Component.translatable("command.valkyrienskies.joint.info.ground").setStyle(c.style))
                                else {
                                    val ship = ctx.source.level.getShipById(joint.shipId1!!)
                                    if (ship == null)
                                    //trashlin doesn't support assign on condition so need to repeat code
                                        c.append(Component.translatable("command.valkyrienskies.joint.info.ground").setStyle(c.style))
                                    else
                                        c.append(Component.literal("(" + ship.slug + ")").setStyle(c.style))
                                }
                            }
                        }, false)

                        if (joint.maxForceTorque != null)
                            ctx.source.sendSuccess({
                                Component.translatable("command.valkyrienskies.joint.info.maxforce",
                                    joint.maxForceTorque!!.maxForce,
                                    joint.maxForceTorque!!.maxTorque
                                )
                            }, false)
                        if (joint.compliance != DEFAULT_COMPLIANCE)
                            ctx.source.sendSuccess({
                                Component.translatable("command.valkyrienskies.joint.info.compliance",
                                    joint.compliance)
                            }, false)

                        //VSJointTypeWithCommandBuilder.get(joint.jointType)?.runInfo(ctx)
                        return@executes 0
                    }))
            .then(literal("remove")
                .then(argument("jid", IntegerArgumentType.integer()).executes { ctx ->
                    ValkyrienSkiesMod.getOrCreateGTPA(ctx.source.level.dimensionId)
                        .removeJoint(
                            IntegerArgumentType.getInteger(ctx, "jid"))
                    return@executes 0
                }))
            .then(jointBranch(literal("add")))
        )
    }

    private val ERROR_INVALID_JOINT_SAME_BODY = SimpleCommandExceptionType(Component.translatable("command.joint.error.samebody"))

    fun buildVSJoint(ctx: CommandContext<CommandSourceStack>, builder: Function7<ShipId?, VSJointPose, ShipId?, VSJointPose, VSJointMaxForceTorque?, Double, Boolean, out VSJoint>): VSJoint {
        val gtpa: GameToPhysicsAdapter = ValkyrienSkiesMod.getOrCreateGTPA(ctx.source!!.level.dimensionId)
        var pos1: Vec3 = Vec3Argument.getVec3(ctx, "pos1")
        var pos2: Vec3 = Vec3Argument.getVec3(ctx, "pos2")

        var ship1: Ship? = ctx.source?.level.getShipManagingPos(pos1)
        var ship2: Ship? = ctx.source?.level.getShipManagingPos(pos2)

        if (ship1 == ship2 )
            throw ERROR_INVALID_JOINT_SAME_BODY.create()
        val invertShip: Boolean = ship2 == null
        if (invertShip) {
            ship2 = ship1
            ship1 = null
        }

        var rot1: RelativeVector3? = null
        var rot2: RelativeVector3? = null
        var maxForce: Float = Float.MAX_VALUE
        var maxTorque: Float = Float.MAX_VALUE
        var compliance: Double = DEFAULT_COMPLIANCE

        try {
            rot1 = RelativeVector3Argument.getRelativeVector3(ctx, if (invertShip) "rot2" else "rot1")
            rot2 = RelativeVector3Argument.getRelativeVector3(ctx, if (invertShip) "rot1" else "rot2")
            maxForce = FloatArgumentType.getFloat(ctx, "maxForce").let { f -> if (f == -1f) maxForce else f }
            maxTorque = FloatArgumentType.getFloat(ctx, "maxTorque").let { f -> if (f == -1f) maxTorque else f }
            compliance = DoubleArgumentType.getDouble(ctx, "compliance").let { d -> if (d == -1.0) compliance else d }
        } catch (_: Exception) {}

        var joint: VSJoint = builder.apply(
            ship1?.id,
            VSJointPose(pos1.toJOML(), rot1?.toEulerRotationFromMCEntity(ctx.source!!.rotation.x.toDouble(), ctx.source!!.rotation.y.toDouble()) ?: Quaterniond()),
            ship2?.id,
            VSJointPose(pos2.toJOML(), rot2?.toEulerRotationFromMCEntity(ctx.source!!.rotation.x.toDouble(), ctx.source!!.rotation.y.toDouble()) ?: Quaterniond()),
            if (maxForce == Float.MAX_VALUE && maxTorque == Float.MAX_VALUE)
                null else VSJointMaxForceTorque(maxForce, maxTorque),
            compliance,
            invertShip
        )
        gtpa.addJoint(joint, 0) { id ->
            ctx.source?.level?.server?.execute {
                ctx.source?.player?.connection?.send(ClientboundCustomPayloadPacket(joint.toDebugPacket(id)))
            }
        }

        return joint
    }


    private val Vector3dArg: ArgBuilder.Argument<Vector3d> = ArgBuilder.Argument("vec3d", InShipVec3Argument.vec3(), { ctx, name -> Vec3Argument.getVec3(ctx, name).toJOML() }, false)
    private val quaterniondArg: ArgBuilder.Argument<Quaterniond> = ArgBuilder.Argument("quad", RelativeVector3Argument.relativeVector3(), { ctx, name -> RelativeVector3Argument.getRelativeVector3(ctx, name).toEulerRotationFromMCEntity(ctx.source!!.rotation.x.toDouble(), ctx.source!!.rotation.y.toDouble()) }, false)
    private val floatArg: ArgBuilder.Argument<Float> = ArgBuilder.Argument("float", FloatArgumentType.floatArg(), FloatArgumentType::getFloat, false)
    private val boolArg: ArgBuilder.Argument<Boolean> = ArgBuilder.Argument("bool", BoolArgumentType.bool(), BoolArgumentType::getBool, false)
    private val intArg: ArgBuilder.Argument<Int> = ArgBuilder.Argument("int", IntegerArgumentType.integer(), IntegerArgumentType::getInteger, false)

    private val d6linearLimitPair: ArgBuilder.Complex<VSD6Joint.LinearLimitPair> = ArgBuilder.Complex("d6linearLimitPair", listOf(
        floatArg.withName("lowerLimit"),
        floatArg.withName("upperLimit"),
        floatArg.withName("restitution").optional(),
        floatArg.withName("bounceThreshold").optional(),
        floatArg.withName("stiffness").optional(),
        floatArg.withName("damping").optional(),
    ), VSD6Joint.LinearLimitPair::class, false)

    private val d6limitCone: ArgBuilder.Complex<VSD6Joint.LimitCone> = ArgBuilder.Complex("d6limitCone", listOf(
        floatArg.withName("yLimitAngle"),
        floatArg.withName("zLimitAngle"),
        floatArg.withName("restitution").optional(),
        floatArg.withName("bounceThreshold").optional(),
        floatArg.withName("stiffness").optional(),
        floatArg.withName("damping").optional(),
    ), VSD6Joint.LimitCone::class, false)
    private val d6angularLimitPair: ArgBuilder.Complex<VSD6Joint.AngularLimitPair> = ArgBuilder.Complex("d6angularLimitPair", listOf(
        floatArg.withName("lowerLimit"),
        floatArg.withName("upperLimit"),
        floatArg.withName("restitution").optional(),
        floatArg.withName("bounceThreshold").optional(),
        floatArg.withName("stiffness").optional(),
        floatArg.withName("damping").optional(),
    ), VSD6Joint.AngularLimitPair::class, false)
    private val d6hinges: ArgBuilder.Complex<VSD6Joint.Hinges> = ArgBuilder.Complex("d6hinges", listOf(
        intArg.withName("hinge0"),
        intArg.withName("hinge1")
    ), VSD6Joint.Hinges::class, false)

    private val base: MutableList<ArgBuilder<*>> = arrayListOf(
        ArgBuilder.Complex("pose0", listOf(
            Vector3dArg.withName("pos"),
            quaterniondArg.withName("rot"),
        ), VSJointPose::class, false),
        ArgBuilder.Complex("pose1", listOf(
            Vector3dArg.withName("pos"),
            quaterniondArg.withName("rot"),
        ), VSJointPose::class, false),
        ArgBuilder.Complex( "maxForceTorque", listOf(
            floatArg.withName("maxForce"),
            floatArg.withName("maxTorque"),
        ), VSJointMaxForceTorque::class, true),
        floatArg.withName("compliance").optional()
    )

    enum class VSJointTypeWithCommandBuilder2(val entry: ArgBuilder<out VSJoint>) {
        FIXED(ArgBuilder.Complex("", base, VSFixedJoint::class, false, ::addShip)),
        DISTANCE(ArgBuilder.Complex("distance", base.also { it.addAll( listOf(
            floatArg.withName("minDistance").optional(),
            floatArg.withName("maxDistance").optional(),
            floatArg.withName("tolerance").optional(),
            floatArg.withName("stiffness").optional(),
            floatArg.withName("damping").optional(),
        ))}, VSDistanceJoint::class, false, ::addShip)),
        SPRING(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            floatArg.withName("restLength").optional(),
            floatArg.withName("stiffness").optional(),
            floatArg.withName("damping").optional(),
        ))}, VSSpringJoint::class, false, ::addShip)),
        PRISMATIC(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            d6linearLimitPair.withName("linearLimitPair").optional()
        ))}, VSPrismaticJoint::class, false)),
        SPHERICAL(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            d6limitCone.withName("limitCone").optional()
        ))}, VSSphericalJoint::class, false, ::addShip)),
        REVOLUTE(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            d6angularLimitPair.withName("angularLimitPair").optional(),
            ArgBuilder.Complex("driveVelocity", listOf(
                floatArg.withName("velocity"),
                boolArg.withName("autoWake").optional()
            ), VSRevoluteJoint.VSRevoluteDriveVelocity::class, true),
            floatArg.withName("driveForceLimit").optional(),
            floatArg.withName("driveGearRatio").optional(),
            boolArg.withName("driveFreeSpin").optional(),
        ))}, VSRevoluteJoint::class, false, ::addShip)),
        GEAR(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            d6hinges.withName("limitCone").optional(),
            floatArg.withName("hinges").optional()
        ))}, VSGearJoint::class, false, ::addShip)),
        RACK_AND_PINION(ArgBuilder.Complex("", base.also { it.addAll(listOf(
            d6hinges.withName("hinges").optional(),
            floatArg.withName("ratio").optional(),
            ArgBuilder.Complex("data", base.also { it.addAll(listOf(
                intArg.withName("rackTeeth").optional(),
                intArg.withName("pinionTeeth").optional(),
                floatArg.withName("rackLength").optional(),
            ))}, VSRackAndPinionJoint.VSRackAndPinionJointData::class, true)
        ))}, VSRackAndPinionJoint::class, false, ::addShip))
    }

    fun <T: VSJoint> addShip(ctx: ArgBuilder.Complex.CtxAdder<T>): ArgBuilder.Complex.CtxAdder<T> {
        fun param(name: String): KParameter {
            return ctx.clazz.primaryConstructor!!.parameters.first { it.name == name }
        }
        val p1: VSJointPose = ctx.map[param("pose0")] as VSJointPose
        val p2: VSJointPose = ctx.map[param("pose1")] as VSJointPose
        ctx.map[param("shipId0")] = ctx.ctx.source.level.getShipManagingBlock(p1.pos)?.id
        ctx.map[param("shipId1")] = ctx.ctx.source.level.getShipManagingBlock(p2.pos)?.id
        return ctx
    }

    fun jointBranch(start: ArgumentBuilder<CommandSourceStack, *>): ArgumentBuilder<CommandSourceStack, *> {
        /*for (joint in VSJointTypeWithCommandBuilder.entries) {
            joint.register(start)
        }*/
        for (joint in VSJointTypeWithCommandBuilder2.entries) {
            start.then(ArgBuilder.Literal(joint.name.lowercase()).buildSingle(joint.entry.build({ ctx, arg ->
                val a = arg.getArg(ctx)
                println(a)
                0
            })))
        }
        return start
    }

   /* enum class VSJointTypeWithCommandBuilder(private val register: Consumer<ArgumentBuilder<CommandSourceStack, *>>? = null, private val execute: Command<CommandSourceStack?>? = null, private val info: Consumer<CommandContext<CommandSourceStack>>? = null) {
        FIXED(
            Consumer { a ->
                a.executes(FIXED.execute)
            },
            { ctx ->
                buildVSJoint(ctx) { id0, pose0, id1, pos1, maxForceTorque, compliance, invertShip ->
                    return@buildVSJoint VSFixedJoint(id0, pose0, id1, pos1, maxForceTorque, compliance)
                }
                0
            }
        ),
        DISTANCE(
            Consumer{a ->
                a.then(argument("minDistance", FloatArgumentType.floatArg(-1f))
                    .executes(DISTANCE.execute)
                    .then(argument("maxDistance", FloatArgumentType.floatArg(-1f))
                        .executes(DISTANCE.execute)
                        .then(argument("tolerance", FloatArgumentType.floatArg(-1f))
                            .executes(DISTANCE.execute)
                            .then(argument("stiffness", FloatArgumentType.floatArg(-1f))
                                .executes(DISTANCE.execute)
                                .then(argument("damping", FloatArgumentType.floatArg(-1f))
                                    .executes(DISTANCE.execute)
                                )
                            )
                        )
                    )
                )
        },
        { ctx ->
            var minDistance: Float? = null
            var maxDistance: Float? = null
            var tolerance: Float? = null
            var stiffness: Float? = null
            var damping: Float? = null
            try {
                minDistance = FloatArgumentType.getFloat(ctx, "minDistance")
                    .let { f -> if (f == -1f) null else f }
                maxDistance = FloatArgumentType.getFloat(ctx, "maxDistance")
                    .let { f -> if (f == -1f) null else f }
                tolerance = FloatArgumentType.getFloat(ctx, "tolerance")
                    .let { f -> if (f == -1f) null else f }
                stiffness = FloatArgumentType.getFloat(ctx, "stiffness")
                    .let { f -> if (f == -1f) null else f }
                damping = FloatArgumentType.getFloat(ctx, "damping")
                    .let { f -> if (f == -1f) null else f }
            } catch (_: Exception) {
            }
            val joint: VSDistanceJoint = buildVSJoint(ctx) { id0, pose0, id1, pos1, maxForceTorque, compliance, InvertShip ->
                return@buildVSJoint VSDistanceJoint(
                    id0, pose0, id1, pos1, maxForceTorque, compliance, minDistance, maxDistance, tolerance,
                    stiffness, damping
                )
            } as VSDistanceJoint
            0
        }),
        PRISMATIC({a ->
            a.then(argument("lowerLimit", FloatArgumentType.floatArg())
                .then(argument("upperLimit", FloatArgumentType.floatArg())
                    .executes(PRISMATIC.execute)
                    .then(argument("restitution", FloatArgumentType.floatArg())
                        .executes(PRISMATIC.execute)
                        .then(argument("bounceThreshold", FloatArgumentType.floatArg())
                            .executes(PRISMATIC.execute)
                            .then(argument("stiffness", FloatArgumentType.floatArg())
                                .executes(PRISMATIC.execute)
                                .then(argument("damping",FloatArgumentType.floatArg()))
                                .executes(PRISMATIC.execute)
                            )
                        )
                    )
                )
            )
        },
        { ctx ->
            var lowerLimit: Float? = null
            var upperLimit: Float? = null
            var restitution: Float? = null
            var bounceThreshold: Float? = null
            var stiffness: Float? = null
            var damping: Float? = null
            try {
                lowerLimit = FloatArgumentType.getFloat(ctx, "lowerLimit")
                upperLimit = FloatArgumentType.getFloat(ctx, "upperLimit")
                restitution = FloatArgumentType.getFloat(ctx, "restitution")
                bounceThreshold = FloatArgumentType.getFloat(ctx, "bounceThreshold")
                stiffness = FloatArgumentType.getFloat(ctx, "stiffness")
                damping = FloatArgumentType.getFloat(ctx, "damping")
            } catch (_: Exception) {}
            val joint: VSPrismaticJoint =
                buildVSJoint(ctx) { id0, pose0, id1, pos1, maxForceTorque, compliance, invertShip ->
                    return@buildVSJoint VSPrismaticJoint(
                        id0, pose0, id1, pos1, maxForceTorque, compliance, if (lowerLimit == null) null else VSD6Joint.LinearLimitPair
                            (lowerLimit, upperLimit!!, restitution, bounceThreshold, stiffness, damping)
                    )
                } as VSPrismaticJoint
            0
        },
        { ctx ->

        }),
        SPHERICAL({a ->
            a.then(argument("yLimitAngle", FloatArgumentType.floatArg())
                .then(argument("zLimitAngle", FloatArgumentType.floatArg())
                    .executes(SPHERICAL.execute)
                    .then(argument("restitution", FloatArgumentType.floatArg())
                        .executes(SPHERICAL.execute)
                        .then(argument("bounceThreshold", FloatArgumentType.floatArg())
                            .executes(SPHERICAL.execute)
                            .then(argument("stiffness", FloatArgumentType.floatArg())
                                .executes(SPHERICAL.execute)
                                .then(argument("damping",FloatArgumentType.floatArg()))
                                .executes(SPHERICAL.execute)
                            )
                        )
                    )
                )
            )
        },
        { ctx ->
            var yLimitAngle: Float? = null
            var zLimitAngle: Float? = null
            var restitution: Float? = null
            var bounceThreshold: Float? = null
            var stiffness: Float? = null
            var damping: Float? = null
            try {
                yLimitAngle = Math.toRadians(FloatArgumentType.getFloat(ctx, "yLimitAngle").toDouble()).toFloat()
                zLimitAngle = Math.toRadians(FloatArgumentType.getFloat(ctx, "zLimitAngle").toDouble()).toFloat()
                restitution = FloatArgumentType.getFloat(ctx, "restitution")
                bounceThreshold = FloatArgumentType.getFloat(ctx, "bounceThreshold")
                stiffness = FloatArgumentType.getFloat(ctx, "stiffness")
                damping = FloatArgumentType.getFloat(ctx, "damping")
            } catch (_: Exception) {}
            val joint: VSSphericalJoint =
                buildVSJoint(ctx) { id0, pose0, id1, pos1, maxForceTorque, compliance, invertShip ->
                    return@buildVSJoint VSSphericalJoint(
                        id0, pose0, id1, pos1, maxForceTorque, compliance, if (yLimitAngle == null) null else VSD6Joint.LimitCone
                            (yLimitAngle, zLimitAngle!!, restitution, bounceThreshold, stiffness, damping)
                    )
                } as VSSphericalJoint
            0
        }),
        REVOLUTE,
        GEAR,
        RACK_AND_PINION,
        D6;

        fun register(arg: ArgumentBuilder<CommandSourceStack, *>) {
            if (register == null || execute == null)
                return
            val name = literal(name.lowercase())
            val lastArg = argument("compliance", DoubleArgumentType.doubleArg())
            register.accept(lastArg)
            name.then(argument("pos1", InShipVec3Argument.vec3())
                .then(argument("pos2",InShipVec3Argument.vec3())
                    .executes(execute)
                    .then(argument("rot1", RelativeVector3Argument.relativeVector3())
                        .executes(execute)
                        .then(argument("rot2", RelativeVector3Argument.relativeVector3())
                            .executes(execute)
                            .then(argument("maxForce", FloatArgumentType.floatArg())
                                .executes(execute)
                                .then(argument("maxTorque", FloatArgumentType.floatArg())
                                    .executes(execute)
                                    .then(lastArg
                                        .executes(execute))
                                )
                            )
                        )
                    )
                )
            )
            arg.then(name)
        }

        fun runInfo(ctx: CommandContext<CommandSourceStack>) = info?.accept(ctx)

        companion object {
            fun get(type: VSJointType): VSJointTypeWithCommandBuilder? {
                if (type.ordinal > VSJointTypeWithCommandBuilder.entries.size)
                    return null
                return VSJointTypeWithCommandBuilder.entries[type.ordinal]
            }
        }
    }*/
}
