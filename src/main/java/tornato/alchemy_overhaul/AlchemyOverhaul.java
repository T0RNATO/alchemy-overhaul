package tornato.alchemy_overhaul;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.TillableBlockRegistry;
import net.minecraft.block.Blocks;
import net.minecraft.item.*;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import tornato.alchemy_overhaul.misc.DripstoneDripper;

public class AlchemyOverhaul implements ModInitializer {
    public static final String MOD_ID = "alchemy_overhaul";

    public static Identifier identifierOf(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static final TagKey<Item> EASY_ITEMS = TagKey.of(RegistryKeys.ITEM, AlchemyOverhaul.identifierOf("easy"));
    public static final TagKey<Item> MED_ITEMS = TagKey.of(RegistryKeys.ITEM, AlchemyOverhaul.identifierOf("medium"));
    public static final TagKey<Item> HARD_ITEMS = TagKey.of(RegistryKeys.ITEM, AlchemyOverhaul.identifierOf("hard"));
    public static final TagKey<Item> ALCHEMY_INGREDIENTS = TagKey.of(RegistryKeys.ITEM, AlchemyOverhaul.identifierOf("all_ingredients"));

    @Override
    public void onInitialize() {
        DripstoneDripper.register(ModBlocks.SLIME_PASTE, Blocks.SLIME_BLOCK, "slime");
        DripstoneDripper.register(ModBlocks.MAGMA_PASTE, Blocks.MAGMA_BLOCK, "magma");

        ModItems.init();
        ModPotions.init();
        ModBlocks.init();
        ModEffects.init();

        TillableBlockRegistry.register(Blocks.CRYING_OBSIDIAN, itemUsageContext -> {
            var material = ((HoeItem) itemUsageContext.getStack().getItem()).getMaterial();
            return material.equals(ToolMaterials.DIAMOND) || material.equals(ToolMaterials.NETHERITE);
        }, ModBlocks.CRYING_FARMLAND.getDefaultState());
    }
}
