package io.github.littlebroto1.holdmybeer.network;

import io.github.littlebroto1.holdmybeer.ClientModConfig;
import io.github.littlebroto1.holdmybeer.HoldMyBeer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Client -> Server: teilt dem Server mit, ob die Off-Hand ebenfalls leer sein soll. */
public record SConfigData(boolean emptyOffhand) implements CustomPacketPayload {

    public static final Type<SConfigData> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(HoldMyBeer.MODID, "main"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SConfigData> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, SConfigData::emptyOffhand, SConfigData::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SConfigData payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            // wie im Original: nur auf dem dedizierten Server speichern
            if (FMLEnvironment.dist == Dist.DEDICATED_SERVER) {
                ClientModConfig.SERVER_CONFIG_DATA.putIfAbsent(context.player().getUUID(), payload);
            }
        });
    }
}
