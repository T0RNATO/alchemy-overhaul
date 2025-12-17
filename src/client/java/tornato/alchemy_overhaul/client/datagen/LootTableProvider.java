package tornato.alchemy_overhaul.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.condition.BlockStatePropertyLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.predicate.StatePredicate;
import net.minecraft.registry.RegistryWrapper;
import tornato.alchemy_overhaul.ModBlocks;
import tornato.alchemy_overhaul.ModItems;

import java.util.concurrent.CompletableFuture;

public class LootTableProvider extends FabricBlockLootTableProvider {
    public LootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
        super(dataOutput, registryLookup);
    }

    @Override
    public void generate() {
        addDrop(ModBlocks.SLIME_PASTE);
        addDrop(ModBlocks.ALCHEMY_POT);
        addDrop(ModBlocks.CACTUS_FLOWER);
        addDrop(ModBlocks.CRYING_FARMLAND, Blocks.CRYING_OBSIDIAN);
        addDrop(ModBlocks.CORRUPT_FRUIT_CROP, block ->
                LootTable.builder().pool(
                        addSurvivesExplosionCondition(
                                ModItems.CORRUPT_FRUIT,
                                LootPool.builder().conditionally(
                                        BlockStatePropertyLootCondition.builder(ModBlocks.CORRUPT_FRUIT_CROP)
                                                .properties(StatePredicate.Builder.create().exactMatch(CropBlock.AGE, 7))
                                ).with(ItemEntry.builder(ModItems.CORRUPT_FRUIT))
                        )
                )
        );
    }
}
