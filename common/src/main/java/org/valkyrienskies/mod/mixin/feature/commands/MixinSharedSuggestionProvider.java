package org.valkyrienskies.mod.mixin.feature.commands;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider.TextCoordinates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.valkyrienskies.core.api.ships.Ship;
import org.valkyrienskies.mod.mixinducks.feature.commands.SharedSuggestionProviderDuck;

@Mixin(SharedSuggestionProvider.class)
public interface MixinSharedSuggestionProvider extends SharedSuggestionProviderDuck {
}
