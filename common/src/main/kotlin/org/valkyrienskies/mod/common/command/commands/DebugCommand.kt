package org.valkyrienskies.mod.common.command.commands

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import org.valkyrienskies.mod.common.debug.packet.VSDebugPackets

object DebugCommand {
    fun register(vs: LiteralArgumentBuilder<CommandSourceStack>) {
        for (packet in VSDebugPackets.entries) {
            packet.data.commandHandler?.accept(vs)
        }
    }
}
