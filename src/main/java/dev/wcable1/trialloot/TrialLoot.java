package dev.wcable1.trialloot;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class TrialLoot implements ModInitializer {
    public enum Mode { VANILLA, KEYS }

    public record SetModePayload(String mode) implements CustomPacketPayload {
        public static final Type<SetModePayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath("trialloot", "set_mode"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SetModePayload> CODEC =
                StreamCodec.composite(ByteBufCodecs.STRING_UTF8, SetModePayload::mode, SetModePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private static volatile Mode mode = Mode.VANILLA;

    public static Mode getMode() { return mode; }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(SetModePayload.TYPE, SetModePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(SetModePayload.TYPE, (payload, context) -> {
            Mode requested;
            try {
                requested = Mode.valueOf(payload.mode().toUpperCase());
            } catch (IllegalArgumentException exception) {
                return;
            }

            context.server().execute(() -> {
                mode = requested;
                save(context.server());
                context.player().sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "TrialLoot mode set to " + mode.name().toLowerCase() + "."));
            });
        });

        ServerLifecycleEvents.SERVER_STARTED.register(server -> load(server));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> save(server));
    }

    private static Path configPath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("trialloot.json");
    }

    private static void load(MinecraftServer server) {
        Path path = configPath(server);
        if (!Files.exists(path)) {
            mode = Mode.VANILLA;
            return;
        }
        try {
            String value = Files.readString(path).replace("\"", "").trim();
            mode = Mode.valueOf(value.toUpperCase());
        } catch (Exception exception) {
            mode = Mode.VANILLA;
            System.err.println("[TrialLoot] Could not read world setting; using vanilla mode: " + exception);
        }
    }

    private static void save(MinecraftServer server) {
        Path path = configPath(server);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, "\"" + mode.name().toLowerCase() + "\"");
        } catch (IOException exception) {
            System.err.println("[TrialLoot] Could not save world setting: " + exception);
        }
    }
}
