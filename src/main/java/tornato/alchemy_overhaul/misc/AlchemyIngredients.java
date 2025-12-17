package tornato.alchemy_overhaul.misc;

import net.minecraft.item.Item;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.random.Random;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class AlchemyIngredients {
    private final Item[] elements;
    private final int hash;

    public AlchemyIngredients(Item... input) {
        this.elements = input;
        Arrays.sort(this.elements, Comparator.comparing(Item::toString));
        this.hash = Arrays.hashCode(elements);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof AlchemyIngredients set)) return false;
        return Arrays.equals(elements, set.elements);
    }

    @Override
    public int hashCode() {
        return hash;
    }

    private static Item elOf(List<RegistryEntry<Item>> list, Random random) {
        return list.get(random.nextInt(list.size())).value();
    }

    static AlchemyIngredients ofDifficulty(PotionRecipe.Difficulty difficulty, List<RegistryEntry<Item>> easy, List<RegistryEntry<Item>> med, List<RegistryEntry<Item>> hard, Random random) {
        return switch (difficulty) {
            case EASY -> new AlchemyIngredients(elOf(easy, random), elOf(easy, random), elOf(med, random));
            case MEDI -> new AlchemyIngredients(elOf(easy, random), elOf(med, random),  elOf(med, random));
            case HARD -> new AlchemyIngredients(elOf(med, random),  elOf(med, random),  elOf(hard, random));
        };
    }

    @Override
    public String toString() {
        return "AlchemyIngredients{" +
                "elements=" + Arrays.toString(elements) +
                '}';
    }
}
