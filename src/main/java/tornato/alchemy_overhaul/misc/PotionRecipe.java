package tornato.alchemy_overhaul.misc;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.random.Random;
import tornato.alchemy_overhaul.AlchemyOverhaul;

import java.util.*;

import static net.minecraft.potion.Potions.*;
import static tornato.alchemy_overhaul.ModPotions.*;

public class PotionRecipe {
    public enum Difficulty {
        EASY, MEDI, HARD
    }

    private record Effect(Difficulty difficulty, RegistryEntry<Potion> potion, RegistryEntry<Potion> long_potion, RegistryEntry<Potion> strong_potion) implements Map.Entry<RegistryEntry<Potion>, Effect> {
        Effect(Difficulty difficulty, RegistryEntry<Potion> potion) {
            this(difficulty, potion, null, null);
        }
        Effect(Difficulty difficulty, RegistryEntry<Potion> potion, RegistryEntry<Potion> long_potion) {
            this(difficulty, potion, long_potion, null);
        }

        @Override public RegistryEntry<Potion> getKey() { return this.potion; }
        @Override public Effect getValue() { return this;  }
        @Override public Effect setValue(Effect value) { return null; }
    }

    private static final Map<RegistryEntry<Potion>, Effect> EFFECTS = Map.ofEntries(
            new Effect(Difficulty.HARD, SWIFTNESS, LONG_SWIFTNESS, STRONG_SWIFTNESS),
            new Effect(Difficulty.HARD, STRENGTH, LONG_STRENGTH, STRONG_STRENGTH),
            new Effect(Difficulty.HARD, HEALTH_BOOST),
            new Effect(Difficulty.HARD, HASTE, LONG_HASTE),
            new Effect(Difficulty.HARD, REGENERATION, LONG_REGENERATION, STRONG_REGENERATION),
            new Effect(Difficulty.HARD, LEAPING, LONG_LEAPING, STRONG_LEAPING),
            new Effect(Difficulty.HARD, FIRE_RESISTANCE, LONG_FIRE_RESISTANCE),
            new Effect(Difficulty.HARD, LEVITATION, null, STRONG_LEVITATION),

            new Effect(Difficulty.MEDI, NIGHT_VISION, LONG_NIGHT_VISION),
            new Effect(Difficulty.MEDI, INVISIBILITY, LONG_INVISIBILITY),
            new Effect(Difficulty.MEDI, SLOWNESS, LONG_SLOWNESS, STRONG_SLOWNESS),
            new Effect(Difficulty.MEDI, TURTLE_MASTER, LONG_TURTLE_MASTER, STRONG_TURTLE_MASTER),
            new Effect(Difficulty.MEDI, WATER_BREATHING, LONG_WATER_BREATHING),
            new Effect(Difficulty.MEDI, HEALING, null, STRONG_HEALING),
            new Effect(Difficulty.MEDI, HARMING, null, STRONG_HARMING),
            new Effect(Difficulty.MEDI, POISON, LONG_POISON, STRONG_POISON),
            new Effect(Difficulty.MEDI, WEAKNESS, LONG_WEAKNESS),
            new Effect(Difficulty.MEDI, SLOW_FALLING, LONG_SLOW_FALLING),

            new Effect(Difficulty.EASY, WIND_CHARGED),
            new Effect(Difficulty.EASY, WEAVING),
            new Effect(Difficulty.EASY, OOZING),
            new Effect(Difficulty.EASY, INFESTED)
    );

    private static final Map<ServerWorld, Map<AlchemyIngredients, RegistryEntry<Potion>>> RECIPE_CACHE = new HashMap<>();

    public static Map<AlchemyIngredients, RegistryEntry<Potion>> getRecipes(ServerWorld world) {
        return RECIPE_CACHE.getOrDefault(world, generateRecipes(world));
    }

    private static final AlchemyIngredients EXTEND_DURATION = new AlchemyIngredients(Items.REDSTONE);
    private static final AlchemyIngredients INCREASE_LEVEL = new AlchemyIngredients(Items.GLOWSTONE_DUST);

    public static Optional<RegistryEntry<Potion>> getResult(ServerWorld world, List<ItemStack> items, RegistryEntry<Potion> potion) {
        var ingredients = new AlchemyIngredients(
                items.stream()
                        .filter(stack -> !stack.isEmpty())
                        .map(ItemStack::getItem)
                        .toArray(Item[]::new)
        );
        if (ingredients.equals(EXTEND_DURATION)) {
            var output = EFFECTS.getOrDefault(potion, null);
            if (output == null) return Optional.empty();
            else return Optional.ofNullable(output.long_potion);
        }
        if (ingredients.equals(INCREASE_LEVEL)) {
            var output = EFFECTS.getOrDefault(potion, null);
            if (output == null) return Optional.empty();
            else return Optional.ofNullable(output.strong_potion);
        }
        return Optional.ofNullable(getRecipes(world).getOrDefault(ingredients, null));
    }

    private static Map<AlchemyIngredients, RegistryEntry<Potion>> generateRecipes(ServerWorld world) {
        List<RegistryEntry<Item>> easy = new ArrayList<>();
        List<RegistryEntry<Item>> med =  new ArrayList<>();
        List<RegistryEntry<Item>> hard = new ArrayList<>();
        Registries.ITEM.iterateEntries(AlchemyOverhaul.EASY_ITEMS).forEach(easy::add);
        Registries.ITEM.iterateEntries(AlchemyOverhaul.MED_ITEMS ).forEach(med::add);
        Registries.ITEM.iterateEntries(AlchemyOverhaul.HARD_ITEMS).forEach(hard::add);

        var random = Random.create(world.getSeed());

        var map = new HashMap<AlchemyIngredients, RegistryEntry<Potion>>();

        for (var effect : EFFECTS.values()) {
            AlchemyIngredients key;
            int i = 0;
            do {
                key = AlchemyIngredients.ofDifficulty(effect.difficulty, easy, med, hard, random);
                if (i++ > 20) {
                    throw new RuntimeException("Exceeded 20 iterations in trying to generate alchemy recipes. Either your world seed is extraordinarily unlucky or, more likely, you don't have enough items in the ingredient tags.");
                }
            } while (map.containsKey(key));

            map.put(key, effect.potion);
        }

        RECIPE_CACHE.put(world, map);
        return map;
    }
}
