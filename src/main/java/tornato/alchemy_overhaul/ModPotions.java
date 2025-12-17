package tornato.alchemy_overhaul;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public class ModPotions {
    public static void init() {}

    private static RegistryEntry<Potion> register(String name, Potion potion) {
        return Registry.registerReference(Registries.POTION, AlchemyOverhaul.identifierOf(name), potion);
    }

    public static final RegistryEntry<Potion> LEVITATION = register("levitation", new Potion(new StatusEffectInstance(StatusEffects.LEVITATION, 20 * 15)));
    public static final RegistryEntry<Potion> STRONG_LEVITATION = register("strong_levitation", new Potion("levitation", new StatusEffectInstance(StatusEffects.LEVITATION, 20 * 8, 2)));
    public static final RegistryEntry<Potion> HASTE = register("haste", new Potion(new StatusEffectInstance(StatusEffects.HASTE, 20 * 60 * 3)));
    public static final RegistryEntry<Potion> LONG_HASTE = register("long_haste", new Potion("haste", new StatusEffectInstance(StatusEffects.HASTE, 20 * 60 * 8)));
    public static final RegistryEntry<Potion> HEALTH_BOOST = register("health_boost", new Potion(new StatusEffectInstance(StatusEffects.HEALTH_BOOST, 20 * 60 * 3)));
}
