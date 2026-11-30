package org.valkyrienskies.mod.util

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.DynamicOps
import com.mojang.serialization.Encoder
import com.mojang.serialization.MapCodec
import com.mojang.serialization.MapLike
import com.mojang.serialization.RecordBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder
import io.netty.buffer.ByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.phys.Vec3
import org.joml.Quaterniond
import org.joml.Vector3d
import org.valkyrienskies.mod.api.toJOML
import org.valkyrienskies.mod.api.toMinecraft
import java.util.stream.Stream
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.KProperty1
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor

object CodecUtil {
    data class Codecs<out B: ByteBuf, T>(val codec: Codec<T>, val streamCodec: StreamCodec<out B, T>)

    val Vector3d_CODEC: Codecs<ByteBuf, Vector3d> = Codecs(
        Vec3.CODEC.xmap({it.toJOML()}, {it.toMinecraft()}),
        StreamCodec.composite(
            ByteBufCodecs.DOUBLE, { v -> v.x },
            ByteBufCodecs.DOUBLE, { v -> v.y },
            ByteBufCodecs.DOUBLE, { v -> v.z },
            ::Vector3d
        )
    )

    val Quaterniond_CODEC: Codecs<ByteBuf, Quaterniond> = Codecs(
        RecordCodecBuilder.create { it.group(
            Codec.DOUBLE.fieldOf("x").forGetter { it.x() },
            Codec.DOUBLE.fieldOf("y").forGetter { it.y() },
            Codec.DOUBLE.fieldOf("z").forGetter { it.z() },
            Codec.DOUBLE.fieldOf("w").forGetter { it.w() },
        ).apply(it, ::Quaterniond)},
        StreamCodec.composite(
            ByteBufCodecs.DOUBLE, { v -> v.x },
            ByteBufCodecs.DOUBLE, { v -> v.y },
            ByteBufCodecs.DOUBLE, { v -> v.z },
            ByteBufCodecs.DOUBLE, { v -> v.w },
            ::Quaterniond
        )
    )

    val codecCache: MutableMap<KClass<*>, Codec<*>> = hashMapOf(
        Pair(Int::class, Codec.INT),
        Pair(Long::class, Codec.LONG),
        Pair(Float::class, Codec.FLOAT),
        Pair(Double::class, Codec.DOUBLE),
        Pair(String::class, Codec.STRING),

        Pair(Vector3d::class, Vector3d_CODEC.codec),
        Pair(Quaterniond::class, Quaterniond_CODEC.codec),
    )

    fun <T : Any> getCodec(c: KClass<T>): Codec<T> {
        return codecCache.computeIfAbsent(c) {
            KotlinDataClassCodec(it).codec()
        } as Codec<T>
    }

    class KotlinDataClassCodec<A : Any>(c: KClass<A>) : MapCodec<A>() {
        init {
            if (!c.isData)
                throw IllegalArgumentException("Trying to get a codec out of a non data class!")
        }
        val constructor: KFunction<A> = c.primaryConstructor ?: throw IllegalArgumentException("Trying to get a codec out of a non data class!")
        val parameters: Map<String, KParameter> = constructor.parameters.associateBy { it.name!! }
        val fields: Map<String, KProperty1<A, *>> = c.memberProperties.associateBy { it.name }

        override fun <T> keys(
            ops: DynamicOps<T>
        ): Stream<T> {
            return constructor.parameters.stream().map { ops.createString(it.name) }
        }

        override fun <T> encode(
            input: A, ops: DynamicOps<T>,
            prefix: RecordBuilder<T>
        ): RecordBuilder<T> {
            parameters.forEach { (string, parameter) ->
                prefix.add(string, fields[string]!!.get(input),getCodec(parameter.type.classifier as KClass<*>) as Encoder<Any>)
            }
            return prefix
        }

        override fun <T> decode(
            ops: DynamicOps<T?>, input: MapLike<T>
        ): DataResult<A> {
            return DataResult.success(constructor.callBy(parameters.map { it.value to input.get(it.key) }.toMap()))
        }
    }
}
