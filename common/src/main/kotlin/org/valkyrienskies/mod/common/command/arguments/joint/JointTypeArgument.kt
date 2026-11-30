package org.valkyrienskies.mod.common.command.arguments.joint

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.network.chat.Component
import org.valkyrienskies.core.internal.joints.VSJointType
import java.util.concurrent.CompletableFuture

class JointTypeArgument private constructor(): ArgumentType<VSJointType> {
    override fun <S : Any?> listSuggestions(
        context: CommandContext<S>, builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        return super.listSuggestions(context, builder) //TODO
    }

    override fun parse(reader: StringReader?): VSJointType {
        if (reader?.canRead() != true)
            throw ERROR_INVALID_JOINT_NAME.create()
        val name: String = reader.readString()

        for (jointType in VSJointType.entries) {
            if (jointType.name == name)
                return jointType
        }

        throw ERROR_INVALID_JOINT_NAME.create()
    }

    companion object {
        val ERROR_INVALID_JOINT_NAME =
            SimpleCommandExceptionType(Component.translatable("argument.joint.type.invalid"))

        fun jointType(): JointTypeArgument = JointTypeArgument()
    }
}
