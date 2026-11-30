package org.valkyrienskies.mod.common.command.arguments

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.DoubleArgumentType
import com.mojang.brigadier.arguments.FloatArgumentType
import com.mojang.brigadier.arguments.LongArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands.argument
import net.minecraft.commands.Commands.literal
import net.minecraft.commands.arguments.coordinates.Vec3Argument
import org.joml.Quaterniond
import org.joml.Quaterniondc
import org.joml.Vector3d
import org.joml.Vector3dc
import org.valkyrienskies.mod.api.toJOML
import java.util.concurrent.ConcurrentHashMap
import kotlin.collections.forEach
import kotlin.reflect.KCallable
import kotlin.reflect.KClass
import kotlin.reflect.KParameter
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.jvm.jvmName

object ArgumentUtil {

    fun <T: Any> KClass<T>.getOrCreateArgBuild(ctr: KCallable<T>? = this.primaryConstructor, ): ArgBuilder<T> {
        return cache.computeIfAbsent(this) {
            if (ctr == null)
                throw IllegalArgumentException("can't generate an ArgBuilder for ${this.jvmName} without specifiying a constructor!")
            val param = ctr.parameters
            ArgBuilder.Complex<T>(this.simpleName!!, param.map {
                val ret = (it.type.classifier as KClass<*>).getOrCreateArgBuild().withName(it.name!!)
                if (it.isOptional)
                    ret.optional()
                ret
            }, this, false, {it}, ctr)
        } as ArgBuilder<T>
    }


    private val cache: MutableMap<KClass<*>, ArgBuilder<*>> = ConcurrentHashMap(mapOf(
        Pair(Vector3d::class, ArgBuilder.Argument("vec3d", InShipVec3Argument.vec3(), { ctx, name -> Vec3Argument.getVec3(ctx, name).toJOML() }, false)),
        Pair(Vector3dc::class, ArgBuilder.Argument("vec3d", InShipVec3Argument.vec3(), { ctx, name -> Vec3Argument.getVec3(ctx, name).toJOML() }, false)),
        Pair(Quaterniond::class, ArgBuilder.Argument("quad", RelativeVector3Argument.relativeVector3(), { ctx, name -> RelativeVector3Argument.getRelativeVector3(ctx, name).toEulerRotationFromMCEntity(ctx.source!!.rotation.x.toDouble(), ctx.source!!.rotation.y.toDouble()) }, false)),
        Pair(Quaterniondc::class, ArgBuilder.Argument("quad", RelativeVector3Argument.relativeVector3(), { ctx, name -> RelativeVector3Argument.getRelativeVector3(ctx, name).toEulerRotationFromMCEntity(ctx.source!!.rotation.x.toDouble(), ctx.source!!.rotation.y.toDouble()) }, false)),
        Pair(Float::class, ArgBuilder.Argument("float", FloatArgumentType.floatArg(), {ctx, name -> FloatArgumentType.getFloat(ctx, name) }, false)),
        Pair(Double::class, ArgBuilder.Argument("double", DoubleArgumentType.doubleArg(), {ctx, name -> DoubleArgumentType.getDouble(ctx, name) }, false)),
        Pair(Long::class, ArgBuilder.Argument("long", LongArgumentType.longArg(), {ctx, name -> LongArgumentType.getLong(ctx, name) }, false)),
    ))


    interface ArgBuilder<T: Any> {
        val name: String
        val optional: Boolean

        var prefix: String
        val argName: String
            get() = "${prefix}_${name}"

        fun getArg(ctx: CommandContext<CommandSourceStack>): T?

        fun build(execute: ((CommandContext<CommandSourceStack>, ArgBuilder<T>) -> Int)?, originalArg: List<ArgumentBuilder<CommandSourceStack, *>>? = null): List<ArgumentBuilder<CommandSourceStack, *>>

        fun withName(newName: String): ArgBuilder<T>

        fun optional(): ArgBuilder<T>

        fun require(): ArgBuilder<T>

        fun withPrefix(string: String): ArgBuilder<T>

        data class Argument<T: Any>(override  val name: String, val argumentTypes: ArgumentType<*>?, val getter: (CommandContext<CommandSourceStack>, name: String) -> T?, override val optional: Boolean): ArgBuilder<T> {
            override var prefix: String = ""

            override fun withPrefix(string: String): Argument<T> {
                val c = copy()
                c.prefix = string
                return c
            }

            override fun getArg(ctx: CommandContext<CommandSourceStack>): T? {
                try {
                    return getter(ctx, argName)!!
                } catch (e: Throwable) {
                    if (optional)
                        return null
                    throw e
                }
            }

            override fun build(execute: ((CommandContext<CommandSourceStack>, ArgBuilder<T>) -> Int)?, originalArg: List<ArgumentBuilder<CommandSourceStack, *>>?): List<ArgumentBuilder<CommandSourceStack, *>> {
                val arg: ArgumentBuilder<CommandSourceStack, *> = if (optional) argument(argName, OptionalArgument(argumentTypes as ArgumentType<Any>)) else argument(argName, argumentTypes)
                originalArg?.forEach { arg.then(it) }
                return listOf(arg)
            }

            override fun withName(newName: String): Argument<T> = copy(name = newName, argumentTypes = argumentTypes, getter = getter, optional = optional)

            override fun optional(): Argument<T> = copy(name = name, argumentTypes = argumentTypes, getter = getter, optional = true)

            override fun require(): Argument<T> = copy(name = name, argumentTypes = argumentTypes, getter = getter, optional = false)

            fun argumentTypes(): List<ArgumentType<*>> {
                return listOf(argumentTypes!!)
            }
        }

        data class Complex<T: Any>(override val name: String, var argBuilderTypes: List<ArgBuilder<*>>, val clazz: KClass<T>, override val optional: Boolean, var contextAdder: (CtxAdder<T>) -> CtxAdder<T> = {it}, val ctr: KCallable<T> = clazz.primaryConstructor!!) : ArgBuilder<T> {
            override var prefix: String = ""

            override fun withPrefix(string: String): Complex<T> {
                val c = copy()
                c.prefix = string
                return c
            }

            init {
                if (argBuilderTypes.isEmpty())
                    throw IllegalArgumentException("Complex<${clazz.jvmName}> is without parameter!")
                argBuilderTypes = argBuilderTypes.map { it.withPrefix(name) }
            }

            override fun getArg(ctx: CommandContext<CommandSourceStack>): T? {
                try {
                    return ctr.callBy(contextAdder(CtxAdder(argBuilderTypes.map {
                        val arg = it.getArg(ctx) ?: return@map null
                        ctr.parameters.find { p -> p.name == it.name } to arg
                    }.filterNotNull().associate { it.first!! to it.second }.toMutableMap(), ctx, clazz)).map)
                } catch (e: Throwable) {
                    if (optional)
                        return null
                    throw e
                }
            }

            override fun build(execute: ((CommandContext<CommandSourceStack>, ArgBuilder<T>) -> Int)?, originalArg: List<ArgumentBuilder<CommandSourceStack, *>>?): List<ArgumentBuilder<CommandSourceStack, *>> {
                var args: List<ArgumentBuilder<CommandSourceStack, *>>? = originalArg
                val rev = argBuilderTypes.asReversed()
                for (arg in rev) {
                    args = arg.build(null, args)
                    if (arg.optional && execute != null) {
                        args.forEach { it.executes { execute(it, this) } }
                    }
                }
                return ArrayList(args!!).also { if (this.optional) it.add(Literal("-").buildSingle(originalArg)) }
            }

            override fun withName(newName: String): Complex<T> = copy(name = newName, argBuilderTypes = argBuilderTypes, clazz = clazz, optional = optional, ctr = ctr)

            override fun optional(): Complex<T> = copy(name = name, argBuilderTypes = argBuilderTypes, clazz = clazz, optional = true, ctr = ctr)

            override fun require(): Complex<T> = copy(name = name, argBuilderTypes = argBuilderTypes, clazz = clazz, optional = false, ctr = ctr)

            fun addCtxAdder(ctx: (CtxAdder<T>) -> CtxAdder<T>): Complex<T> {
                val previousAdder = contextAdder
                return copy(name = name, argBuilderTypes = argBuilderTypes, clazz = clazz, optional = optional, ctr = ctr, contextAdder = {ctx(previousAdder(it))})
            }

            data class CtxAdder<T: Any>(var map: MutableMap<KParameter, Any?>, val ctx: CommandContext<CommandSourceStack>, val clazz: KClass<T>)
        }

        data class Literal(override val name: String) : ArgBuilder<Void> {
            override var prefix: String = ""
            override val optional: Boolean = false

            override fun withPrefix(string: String): Literal {
                val c = copy()
                c.prefix = string
                return c
            }

            override fun getArg(ctx: CommandContext<CommandSourceStack>): Void? = null

            override fun build(
                execute: ((CommandContext<CommandSourceStack>, ArgBuilder<Void>) -> Int)?,
                originalArg: List<ArgumentBuilder<CommandSourceStack, *>>?
            ): List<ArgumentBuilder<CommandSourceStack, *>> {
                return listOf(literal(name).also { l -> originalArg?.forEach { l.then(it) } })
            }

            override fun withName(newName: String): ArgBuilder<Void> = copy(name = newName)

            override fun optional(): ArgBuilder<Void> = this

            override fun require(): ArgBuilder<Void> = this

            fun buildSingle(originalArg: List<ArgumentBuilder<CommandSourceStack, *>>?) = this.build(null, originalArg)[0]
        }
    }
}
