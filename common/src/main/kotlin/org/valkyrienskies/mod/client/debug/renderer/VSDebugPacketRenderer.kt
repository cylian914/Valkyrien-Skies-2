package org.valkyrienskies.mod.client.debug.renderer

import net.minecraft.client.renderer.debug.DebugRenderer.SimpleDebugRenderer
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.neoforged.neoforge.network.handling.IPayloadContext

interface VSDebugPacketRenderer<PACKET : CustomPacketPayload> : SimpleDebugRenderer {
    fun handle(packet: PACKET, payloadContext: IPayloadContext)
}
