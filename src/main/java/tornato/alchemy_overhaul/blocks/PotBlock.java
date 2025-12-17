package tornato.alchemy_overhaul.blocks;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potions;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.Hand;
import net.minecraft.util.ItemActionResult;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import org.jetbrains.annotations.Nullable;
import tornato.alchemy_overhaul.AlchemyOverhaul;
import tornato.alchemy_overhaul.ModItems;
import tornato.alchemy_overhaul.misc.PotionRecipe;

import java.util.Map;

public class PotBlock extends BlockWithEntity {
    static final VoxelShape shape = Block.createCuboidShape(3, 0, 3, 13, 9, 13);
    static final VoxelShape shape_with_stand = VoxelShapes.union(shape, Block.createCuboidShape(0,-3,0,16,0,16));
    static final BooleanProperty onCampfire = BooleanProperty.of("on_campfire");

    public PotBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(onCampfire, false));
    }

    private interface Behaviour {
        @Nullable ItemActionResult accept(ItemStack stack, PlayerEntity player, World world, PotBlockEntity be, Hand hand);
    }

    static Map<Item, Behaviour> Behaviours = Map.of(
            Items.WATER_BUCKET, (stack, player, world, be, hand) -> {
                if (be.getLevel() != 0) return null;
                be.fillWith(Potions.WATER);
                if (!player.isCreative()) player.setStackInHand(hand, new ItemStack(Items.BUCKET));
                if (world.isClient) {
                    player.playSound(SoundEvents.ITEM_BUCKET_EMPTY);
                }
                return ItemActionResult.SUCCESS;
            },

            Items.BUCKET, (stack, player, world, be, hand) -> {
                if (!be.getPotion().equals(Potions.WATER)) return null;
                be.setPotion(null);
                if (!player.isCreative()) {
                    stack.decrement(1);
                    player.giveItemStack(new ItemStack(Items.WATER_BUCKET));
                }
                if (world.isClient) {
                    player.playSound(SoundEvents.ITEM_BUCKET_FILL);
                }
                return ItemActionResult.SUCCESS;
            },

            ModItems.SPOON, (stack, player, world, be, hand) -> {
                if (!world.isClient) {
                    var recipe = PotionRecipe.getResult((ServerWorld) world, be.items(), be.getPotion());
                    recipe.ifPresentOrElse(be::brew, () -> {
                        switch (Random.create().nextInt(3)) {
                            case 0: be.brew(Potions.THICK);
                            case 1: be.brew(Potions.MUNDANE);
                            case 2: be.brew(Potions.AWKWARD);
                        }
                    });
                }
                return ItemActionResult.SUCCESS;
            },

            Items.GLASS_BOTTLE, (stack, player, world, be, hand) -> {
                if (be.getLevel() <= 0) return null;

                var potion = PotionContentsComponent.createStack(Items.POTION, be.getPotion());
                if (!player.isCreative()) stack.decrement(1);

                player.giveItemStack(potion);
                be.decrementLevel();

                return ItemActionResult.SUCCESS;
            },

            ModItems.SPLASH_BOTTLE, (stack, player, world, be, hand) -> {
                if (be.getLevel() <= 0) return null;

                var potion = PotionContentsComponent.createStack(Items.SPLASH_POTION, be.getPotion());
                if (!player.isCreative()) stack.decrement(1);

                player.giveItemStack(potion);
                be.decrementLevel();

                return ItemActionResult.SUCCESS;
            },

            ModItems.LINGERING_BOTTLE, (stack, player, world, be, hand) -> {
                if (be.getLevel() <= 0) return null;

                var potion = PotionContentsComponent.createStack(Items.LINGERING_POTION, be.getPotion());
                if (!player.isCreative()) stack.decrement(1);

                player.giveItemStack(potion);
                be.decrementLevel();

                return ItemActionResult.SUCCESS;
            },

            Items.POTION, (stack, player, world, be, hand) -> {
                if (be.getLevel() >= 3) return null;

                var potion_contents = stack.get(DataComponentTypes.POTION_CONTENTS);
                if (potion_contents == null) return null;
                var potion = potion_contents.potion();
                if (potion.isEmpty()) return null;

                if (be.getLevel() == 0) {
                    if (!player.isCreative()) player.setStackInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
                    be.fillWith(potion.get(), 1);
                } else if (potion.get().equals(be.getPotion())) {
                    if (!player.isCreative()) player.setStackInHand(hand, new ItemStack(Items.GLASS_BOTTLE));
                    be.incrementLevel();
                }

                return ItemActionResult.SUCCESS;
            }
    );

    @Override
    protected ItemActionResult onUseWithItem(ItemStack stack, BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof PotBlockEntity be)) {
            return ItemActionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }

        if (stack.isEmpty()) {
            var popped = be.pop();
            if (popped.isEmpty()) return ItemActionResult.FAIL;
            player.giveItemStack(popped);
            return ItemActionResult.SUCCESS;
        }

        Behaviour orElse = (a,b,c,d,e) -> {
            if (!stack.isIn(AlchemyOverhaul.ALCHEMY_INGREDIENTS)) return ItemActionResult.FAIL;

            var success = be.addStack(stack.copyWithCount(1));
            if (!success) {
                return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            } else {
                stack.decrement(1);
                return ItemActionResult.SUCCESS;
            }
        };

        var behaviour = Behaviours.getOrDefault(stack.getItem(), orElse);
        var result = behaviour.accept(stack, player, world, be, hand);

        if (result == null) return orElse.accept(stack, player, world, be, hand);
        else return result;
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return createCodec(PotBlock::new);
    }

    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(onCampfire);
    }

    @Override
    protected VoxelShape getSidesShape(BlockState state, BlockView world, BlockPos pos) {
        return state.get(onCampfire) ? shape_with_stand : shape;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return this.getSidesShape(state, world, pos);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return this.getSidesShape(state, world, pos);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return ctx.getWorld().getBlockState(ctx.getBlockPos().down()).isOf(Blocks.CAMPFIRE) ? getDefaultState().with(onCampfire, true) : getDefaultState();
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state, Direction direction, BlockState neighborState, WorldAccess world, BlockPos pos, BlockPos neighborPos
    ) {
        return pos.down().equals(neighborPos) ? getDefaultState().with(onCampfire, neighborState.isOf(Blocks.CAMPFIRE)): state;
    }

    @Override
    public @Nullable BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new PotBlockEntity(pos, state);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Override
    protected int getComparatorOutput(BlockState state, World world, BlockPos pos) {
        return ScreenHandler.calculateComparatorOutput(world.getBlockEntity(pos));
    }

    @Override
    protected boolean hasComparatorOutput(BlockState state) {
        return true;
    }

    @Override
    protected void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        ItemScatterer.onStateReplaced(state, newState, world, pos);
        super.onStateReplaced(state, world, pos, newState, moved);
    }
}
