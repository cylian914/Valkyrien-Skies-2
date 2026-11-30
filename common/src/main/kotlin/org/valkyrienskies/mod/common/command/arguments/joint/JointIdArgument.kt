package org.valkyrienskies.mod.common.command.arguments.joint

import com.mojang.brigadier.StringReader
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.context.CommandContext
import com.mojang.brigadier.suggestion.Suggestions
import com.mojang.brigadier.suggestion.SuggestionsBuilder
import net.minecraft.commands.SharedSuggestionProvider
import org.valkyrienskies.core.api.ships.Ship
import org.valkyrienskies.core.internal.joints.VSJointId
import org.valkyrienskies.core.internal.ships.VsiPhysShip
import org.valkyrienskies.core.internal.ships.VsiShip
import org.valkyrienskies.core.internal.world.VsiServerShipWorld
import org.valkyrienskies.core.internal.world.VsiShipWorld
import org.valkyrienskies.mod.common.util.GameToPhysicsAdapter
import org.valkyrienskies.mod.mixinducks.feature.commands.SharedSuggestionProviderDuck
import java.util.concurrent.CompletableFuture

class JointIdArgument private constructor(): ArgumentType<VSJointId> {
    override fun <S> listSuggestions(
        context: CommandContext<S>, builder: SuggestionsBuilder
    ): CompletableFuture<Suggestions> {
        if (context.source !is SharedSuggestionProvider) {
            return Suggestions.empty()
        }
        var ship: Ship? = (context.source as SharedSuggestionProviderDuck).suggestedShip ?: return Suggestions.empty()


        return super.listSuggestions(context, builder)
    }

    override fun parse(reader: StringReader?): VSJointId {
        TODO("Not yet implemented")
    }
}
