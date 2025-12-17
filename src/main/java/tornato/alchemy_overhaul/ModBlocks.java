package tornato.alchemy_overhaul;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import tornato.alchemy_overhaul.blocks.*;

public class ModBlocks {
    public static void init() {}

    public static Block register(Block block, String name, boolean shouldRegisterItem) {
        var id = AlchemyOverhaul.identifierOf(name);

        if (shouldRegisterItem) {
            BlockItem blockItem = new BlockItem(block, new Item.Settings());
            Registry.register(Registries.ITEM, id, blockItem);
        }

        return Registry.register(Registries.BLOCK, id, block);
    }

    public static <T extends BlockEntityType<?>> T registerBE(String path, T blockEntityType) {
        return Registry.register(Registries.BLOCK_ENTITY_TYPE, AlchemyOverhaul.identifierOf(path), blockEntityType);
    }

    public static final Block ALCHEMY_POT = register(new PotBlock(
            AbstractBlock.Settings.create().nonOpaque().solid().requiresTool().strength(2.5F)),
            "alchemy_pot", true);
    public static final Block SLIME_PASTE = register(new PasteBlock(AbstractBlock.Settings.create().solidBlock(Blocks::never).breakInstantly().noCollision()), "slime_paste", true);
    public static final Block MAGMA_PASTE = register(new PasteBlock(AbstractBlock.Settings.create().solidBlock(Blocks::never).breakInstantly().noCollision()), "magma_paste", true);
    public static final Block CACTUS_FLOWER = register(new CactusFlowerBlock(AbstractBlock.Settings.create().solidBlock(Blocks::never).breakInstantly().noCollision()), "cactus_flower", true);
    public static final Block CRYING_FARMLAND = register(new CryingFarmlandBlock(AbstractBlock.Settings.create().strength(50.0F, 1200.0F).blockVision(Blocks::always).suffocates(Blocks::always).luminance(state -> 10).ticksRandomly()),
            "crying_farmland", true);
    public static final Block CORRUPT_FRUIT_CROP = register(new VoidFruitCropBlock(AbstractBlock.Settings.create().noCollision().breakInstantly().ticksRandomly().sounds(BlockSoundGroup.CROP)), "corrupt_fruit_crop", false);
    public static final BlockEntityType<PotBlockEntity> ALCHEMY_POT_BE = registerBE("alchemy_pot", BlockEntityType.Builder.create(PotBlockEntity::new, ModBlocks.ALCHEMY_POT).build());
}
