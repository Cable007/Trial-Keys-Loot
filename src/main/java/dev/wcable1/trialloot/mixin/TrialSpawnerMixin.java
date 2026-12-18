package dev.wcable1.trialloot.mixin;

import dev.wcable1.trialloot.TrialLoot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(TrialSpawner.class)
public abstract class TrialSpawnerMixin {
    @ModifyVariable(
        method = "ejectReward",
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 0
    )
    private ResourceKey<LootTable> trialloot$replaceRewardTable(ResourceKey<LootTable> original) {
        if (TrialLoot.getMode() != TrialLoot.Mode.KEYS) {
            return original;
        }

        boolean ominous = original.identifier().getPath().contains("ominous");
        Identifier replacement = Identifier.fromNamespaceAndPath(
            "trialloot", ominous ? "ominous_trial_key" : "trial_key"
        );
        return ResourceKey.create(Registries.LOOT_TABLE, replacement);
    }
}
