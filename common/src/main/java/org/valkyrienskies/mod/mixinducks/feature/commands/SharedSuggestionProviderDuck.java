package org.valkyrienskies.mod.mixinducks.feature.commands;

import java.util.Collection;
import org.valkyrienskies.core.api.ships.Ship;

public interface SharedSuggestionProviderDuck {
    void useInShipLocation();
    void disableInShipLocation();

    default Ship getSuggestedShip() {
        return null;
    }
}
