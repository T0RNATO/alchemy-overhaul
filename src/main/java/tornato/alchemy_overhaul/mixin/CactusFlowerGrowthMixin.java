package tornato.alchemy_overhaul.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CactusBlock;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import tornato.alchemy_overhaul.ModBlocks;

@Mixin(CactusBlock.class)
public class CactusFlowerGrowthMixin {
    @ModifyExpressionValue(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/CactusBlock;getDefaultState()Lnet/minecraft/block/BlockState;"))
    private static BlockState growCactusFlower(BlockState original, @Local(argsOnly = true) Random random, @Local(ordinal = 0) int height) {
        if (height < 3) {
            return random.nextInt(10) == 0 ? ModBlocks.CACTUS_FLOWER.getDefaultState() : original;
        } else {
            return random.nextInt(4) == 0 ? ModBlocks.CACTUS_FLOWER.getDefaultState() : Blocks.AIR.getDefaultState();
        }
    }

    @ModifyConstant(method = "randomTick", constant = @Constant(intValue = 3))
    private static int increaseMaximumCactusHeight(int constant) {
        return constant + 1;
    }
}
