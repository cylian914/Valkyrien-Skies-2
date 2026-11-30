package org.valkyrienskies.mod.common.command.arguments;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import org.valkyrienskies.mod.mixinducks.feature.commands.SharedSuggestionProviderDuck;

class InShipVec3Argument(bl: Boolean) : Vec3Argument(bl) {

    override fun <S> listSuggestions(commandContext: CommandContext<S>,
        suggestionsBuilder: SuggestionsBuilder) : CompletableFuture<Suggestions> {
        if (commandContext.source !is SharedSuggestionProvider) {
            return Suggestions.empty()
        }
        (commandContext.source as SharedSuggestionProviderDuck).useInShipLocation();
        val ret: CompletableFuture<Suggestions> = super.listSuggestions(commandContext, suggestionsBuilder);
        (commandContext.source as SharedSuggestionProviderDuck).disableInShipLocation();
        return ret;
    }

    companion object {
        fun vec3(): InShipVec3Argument {
            return InShipVec3Argument(true);
        }

        fun vec3(bl: Boolean): InShipVec3Argument {
            return InShipVec3Argument(bl);
        }
    }
}
