package dev.wcable1.trialloot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;

public final class TrialLootClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("trialloot")
                .then(ClientCommands.literal("vanilla").executes(context -> setMode("vanilla")))
                .then(ClientCommands.literal("keys").executes(context -> setMode("keys")))
                .executes(context -> {
                    context.getSource().sendFeedback(Component.literal(
                        "Usage: /trialloot <vanilla|keys>"));
                    return 1;
                })
            )
        );
    }

    private static int setMode(String mode) {
        if (!ClientPlayNetworking.canSend(TrialLoot.SetModePayload.TYPE)) {
            return 0;
        }
        ClientPlayNetworking.send(new TrialLoot.SetModePayload(mode));
        return 1;
    }
}
