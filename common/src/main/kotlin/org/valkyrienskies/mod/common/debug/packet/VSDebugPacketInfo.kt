package org.valkyrienskies.mod.common.debug.packet

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type
import net.minecraft.resources.ResourceLocation
import net.neoforged.neoforge.network.handling.IPayloadHandler
import java.util.concurrent.Callable
import java.util.function.Consumer
import java.util.function.Supplier

data class VSDebugPacketInfo<T : CustomPacketPayload>(
    val rl: ResourceLocation,
    val codec: StreamCodec<FriendlyByteBuf, T>,
    val handler: Supplier<IPayloadHandler<T>>,
    val commandHandler: Consumer<LiteralArgumentBuilder<CommandSourceStack>>? = null,
    val type: Type<T> = Type(rl))
