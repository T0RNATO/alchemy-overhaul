package tornato.alchemy_overhaul.client.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.data.server.recipe.RecipeExporter;
import net.minecraft.data.server.recipe.ShapelessRecipeJsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.recipe.book.RecipeCategory;
import net.minecraft.registry.RegistryWrapper;
import tornato.alchemy_overhaul.ModBlocks;
import tornato.alchemy_overhaul.ModItems;

import java.util.concurrent.CompletableFuture;

public class RecipeProvider extends FabricRecipeProvider {
    public RecipeProvider(FabricDataOutput output, CompletableFuture<RegistryWrapper.WrapperLookup> registriesFuture) {
        super(output, registriesFuture);
    }

    public ShapelessRecipeJsonBuilder onGet(ShapelessRecipeJsonBuilder builder, Item item) {
        return builder.criterion(FabricRecipeProvider.hasItem(item), FabricRecipeProvider.conditionsFromItem(item));
    }

    @Override
    public void generate(RecipeExporter recipeExporter) {
        onGet(ShapelessRecipeJsonBuilder.create(RecipeCategory.BREWING, ModBlocks.SLIME_PASTE).input(Items.SLIME_BALL), Items.SLIME_BALL).offerTo(recipeExporter);
        onGet(ShapelessRecipeJsonBuilder.create(RecipeCategory.BREWING, ModBlocks.MAGMA_PASTE, 2).input(Items.MAGMA_CREAM), Items.MAGMA_CREAM).offerTo(recipeExporter);
        onGet(ShapelessRecipeJsonBuilder.create(RecipeCategory.BREWING, ModItems.SPLASH_BOTTLE).input(Items.GLASS_BOTTLE, 3).input(Items.GUNPOWDER), Items.GLASS_BOTTLE).offerTo(recipeExporter);
        onGet(ShapelessRecipeJsonBuilder.create(RecipeCategory.BREWING, ModItems.LINGERING_BOTTLE).input(Items.GLASS_BOTTLE, 2).input(Items.DRAGON_BREATH), Items.GLASS_BOTTLE).offerTo(recipeExporter);
    }
}
