package tornato.alchemy_overhaul.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.block.BlockState;
import net.minecraft.block.PointedDripstoneBlock;
import net.minecraft.fluid.FlowableFluid;
import net.minecraft.fluid.Fluid;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tornato.alchemy_overhaul.misc.DripstoneDripper;

@Mixin(PointedDripstoneBlock.class)
public class SlimePasteGrowthMixin {
    @ModifyExpressionValue(at = @At(value = "FIELD", target = "Lnet/minecraft/fluid/Fluids;LAVA:Lnet/minecraft/fluid/FlowableFluid;"), method = "dripTick")
    private static FlowableFluid hi(FlowableFluid original, @Local Fluid fluid) {
        if (fluid == original || fluid instanceof DripstoneDripper) {
            return (FlowableFluid) fluid; // make the method not return - fluid will always equal itself.
        }
        return null; // return the method - fluid will always be nonnull
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/block/BlockState;isOf(Lnet/minecraft/block/Block;)Z"), method = "dripTick")
    private static void foo(BlockState state, ServerWorld world, BlockPos pos, float dripChance, CallbackInfo ci, @Local Fluid fluid) {
        if (!(fluid instanceof DripstoneDripper fakeFluid)) return;

        for (int i = 0; i < 10; i++) {
            pos = pos.down();
            if (world.getBlockState(pos).isSolid()) {
                if (!world.getBlockState(pos.up()).isAir()) return;
                world.setBlockState(pos.up(), fakeFluid.getDripFluid());
                return;
            }
        }
    }

    @ModifyExpressionValue(at = @At(value = "INVOKE", target = "Lnet/minecraft/fluid/FluidState;getFluid()Lnet/minecraft/fluid/Fluid;"), method = "method_33279")
    private static Fluid awd(Fluid original, @Local BlockState state) {
        return DripstoneDripper.DrippingBlocks.getOrDefault(state.getBlock(), original);
    }
}
