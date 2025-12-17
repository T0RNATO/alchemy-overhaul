package tornato.alchemy_overhaul.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.block.CropBlock;
import net.minecraft.data.client.BlockStateModelGenerator;
import net.minecraft.data.client.ItemModelGenerator;
import tornato.alchemy_overhaul.ModBlocks;

public class ModelProvider extends FabricModelProvider {
    public ModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator gen) {
        gen.registerCrop(ModBlocks.CORRUPT_FRUIT_CROP, CropBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3);
        gen.registerItemModel(ModBlocks.SLIME_PASTE.asItem());
        gen.registerItemModel(ModBlocks.MAGMA_PASTE.asItem());
        gen.registerItemModel(ModBlocks.CACTUS_FLOWER);
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {

    }
}
