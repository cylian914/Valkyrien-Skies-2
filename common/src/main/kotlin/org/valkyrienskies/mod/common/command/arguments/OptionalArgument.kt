package org.valkyrienskies.mod.common.command.arguments

import com.google.gson.JsonObject
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.CommandBuildContext
import net.minecraft.commands.synchronization.ArgumentTypeInfo
import net.minecraft.commands.synchronization.ArgumentTypeInfo.Template
import net.minecraft.commands.synchronization.ArgumentTypeInfos
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.network.FriendlyByteBuf
import org.valkyrienskies.mod.common.command.arguments.OptionalArgument.OptionalArgumentSerializer.OptionalArgumentTemplate
import java.util.concurrent.CompletableFuture

class OptionalArgument<T>(val wrapped: ArgumentType<T>): ArgumentType<T> {
    override fun parse(reader: StringReader): T? {
        if (reader.canRead() && reader.peek() == '-') {
            reader.read()
            return null
        }
        return wrapped.parse(reader)
    }

    override fun <S> parse(reader: StringReader, source: S): T? {
        if (reader.canRead() && reader.peek() == '-') {
            reader.read()
            return null
        }
        return wrapped.parse(reader, source)
    }

    override fun <S> listSuggestions(
        context: CommandContext<S>, builder: SuggestionsBuilder?
    ): CompletableFuture<Suggestions?>? {
        return super.listSuggestions(context, builder)
    }

    override fun getExamples(): Collection<String?> {
        return ArrayList(wrapped.examples).also { it.add("-") }
    }

    public class OptionalArgumentSerializer: ArgumentTypeInfo<OptionalArgument<*>, OptionalArgumentTemplate> {
        override fun serializeToNetwork(
            template: OptionalArgumentTemplate,
            friendlyByteBuf: FriendlyByteBuf
        ) {
            val tempale = template.wrapped
            val wrappedType = tempale.type() as ArgumentTypeInfo<ArgumentType<*>, Template<ArgumentType<*>>>
            friendlyByteBuf.writeVarInt(BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getId(wrappedType))
            wrappedType.serializeToNetwork(tempale, friendlyByteBuf)
        }

        override fun deserializeFromNetwork(
            friendlyByteBuf: FriendlyByteBuf
        ): OptionalArgumentTemplate {
            val info = BuiltInRegistries.COMMAND_ARGUMENT_TYPE.byId(friendlyByteBuf.readVarInt()) as ArgumentTypeInfo<ArgumentType<*>, Template<ArgumentType<*>>>
            val template = info.deserializeFromNetwork(friendlyByteBuf)
            return OptionalArgumentTemplate(template)
        }

        override fun serializeToJson(
            template: OptionalArgumentTemplate,
            jsonObject: JsonObject
        ) {
            val tempale = template.wrapped
            val wrappedType = tempale.type() as ArgumentTypeInfo<ArgumentType<*>, Template<ArgumentType<*>>>
            jsonObject.addProperty("type", BuiltInRegistries.COMMAND_ARGUMENT_TYPE.getId(wrappedType))
            val jsonObject = JsonObject()
            wrappedType.serializeToJson(tempale, jsonObject)
            jsonObject.add("value", jsonObject)
        }

        override fun unpack(
            argumentType: OptionalArgument<*>
        ): OptionalArgumentTemplate {
            return OptionalArgumentTemplate(ArgumentTypeInfos.unpack(argumentType.wrapped as ArgumentType<*>))
        }

         inner class OptionalArgumentTemplate(val wrapped: Template<ArgumentType<*>>): Template<OptionalArgument<*>>{

             override fun instantiate(
                commandBuildContext: CommandBuildContext
            ): OptionalArgument<*> {
                return OptionalArgument(wrapped.instantiate(commandBuildContext))
            }

            override fun type(): ArgumentTypeInfo<OptionalArgument<*>, OptionalArgumentTemplate> {
                return this@OptionalArgumentSerializer
            }
        }
    }
}
