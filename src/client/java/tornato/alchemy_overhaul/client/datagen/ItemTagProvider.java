package tornato.alchemy_overhaul.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import tornato.alchemy_overhaul.ModBlocks;
import tornato.alchemy_overhaul.ModItems;

import java.util.concurrent.CompletableFuture;

import static tornato.alchemy_overhaul.AlchemyOverhaul.*;

public class ItemTagProvider extends FabricTagProvider<Item> {
    public ItemTagProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, RegistryKeys.ITEM, registriesFuture);
    }

    @Override
    protected void configure(RegistryWrapper.WrapperLookup wrapperLookup) {
        getOrCreateTagBuilder(EASY_ITEMS)
                .add(Items.GLOW_BERRIES)
                .add(Items.BROWN_MUSHROOM)
                .add(Items.RED_MUSHROOM)
                .add(Items.SUGAR);

        getOrCreateTagBuilder(MED_ITEMS)
                .add(ModBlocks.SLIME_PASTE.asItem())
                .add(ModBlocks.MAGMA_PASTE.asItem())
                .add(Items.GLISTERING_MELON_SLICE)
                .add(Items.NETHER_WART)
                .add(Items.AMETHYST_SHARD)
                .add(Items.CRIMSON_FUNGUS)
                .add(Items.WARPED_FUNGUS)
                .add(Items.SPIDER_EYE);

        getOrCreateTagBuilder(HARD_ITEMS)
                .add(ModBlocks.CACTUS_FLOWER.asItem())
                .add(ModItems.CORRUPT_FRUIT)
                .add(Items.POPPED_CHORUS_FRUIT)
                .add(Items.BLAZE_POWDER);

        getOrCreateTagBuilder(ALCHEMY_INGREDIENTS)
                .addTag(EASY_ITEMS)
                .addTag(MED_ITEMS)
                .addTag(HARD_ITEMS)
                .add(Items.REDSTONE)
                .add(Items.GLOWSTONE_DUST);

    }
}
