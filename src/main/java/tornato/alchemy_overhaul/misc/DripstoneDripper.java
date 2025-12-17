package tornato.alchemy_overhaul.misc;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.WaterFluid;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.HashMap;

import static tornato.alchemy_overhaul.AlchemyOverhaul.identifierOf;

public class DripstoneDripper extends WaterFluid {
    private DripstoneDripper(Block created) {
        this.block = created;
    }
    private final Block block;
    public static final HashMap<Block, Fluid> DrippingBlocks = new HashMap<>();

    public static void register(Block created, Block above, String id) {
        var dripper = new DripstoneDripper(created);
        DrippingBlocks.put(above, dripper);
        Registry.register(Registries.FLUID, identifierOf(id), dripper);
    }

    @Override public int getLevel(FluidState state) { return 8; }
    @Override public boolean isStill(FluidState state) {  return true; }
    @Override public BlockState toBlockState(FluidState fluidState) {
        return block.getDefaultState();
    }

    public BlockState getDripFluid() {
        return block.getDefaultState();
    }
}