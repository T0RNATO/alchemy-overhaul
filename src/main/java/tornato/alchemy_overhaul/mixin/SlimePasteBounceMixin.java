package tornato.alchemy_overhaul.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import tornato.alchemy_overhaul.ModBlocks;

@Mixin(Entity.class)
public abstract class SlimePasteBounceMixin {
    @Shadow @Deprecated public abstract BlockPos getLandingPos();

    @WrapOperation(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;onEntityLand(Lnet/minecraft/world/BlockView;Lnet/minecraft/entity/Entity;)V"))
    private void hi(Block instance, BlockView world, Entity entity, Operation<Void> original) {
        if (world.getBlockState(this.getLandingPos().up()).isOf(ModBlocks.SLIME_PASTE)) {
            Blocks.SLIME_BLOCK.onEntityLand(world, entity);
        } else {
            original.call(instance, world, entity);
        }
    }
}
