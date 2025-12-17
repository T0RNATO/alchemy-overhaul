package tornato.alchemy_overhaul;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;

public class ModEffects {
    private static class Insomnia extends StatusEffect {
        protected Insomnia() {
            super(StatusEffectCategory.HARMFUL, 2105136);
        }

        @Override
        public void onApplied(LivingEntity entity, int amplifier) {
            if (entity.isPlayer()) {
                ((ServerPlayerEntity) entity).setSpawnPoint(entity.getWorld().getRegistryKey(), entity.getBlockPos(), entity.getYaw(), true, true);
            }
        }
    }

    public static void init() {}

    public static final RegistryEntry.Reference<StatusEffect> INSOMNIA = Registry.registerReference(Registries.STATUS_EFFECT, AlchemyOverhaul.identifierOf("insomnia"), new Insomnia());
}
