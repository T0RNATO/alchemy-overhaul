package tornato.alchemy_overhaul.blocks;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.potion.Potion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import tornato.alchemy_overhaul.ModBlocks;

public class PotBlockEntity extends BlockEntity implements Inventory {
    private static final int size = 5;
    private DefaultedList<ItemStack> inventory = DefaultedList.ofSize(size, ItemStack.EMPTY);
    private @Nullable String potion;
    private int level = 0;

    public RegistryEntry<Potion> getPotion() {
        return potion == null ? null : Registries.POTION.getEntry(Identifier.of(potion)).orElse(null);
    }

    public void setPotion(@Nullable RegistryEntry<Potion> potion) {
        this.potion = potion == null ? null : potion.getIdAsString();
        if (potion == null) level = 0;
        this.update();
    }

    public void fillWith(@NotNull RegistryEntry<Potion> potion) {
        this.level = 3;
        this.setPotion(potion);
    }
    public void fillWith(@NotNull RegistryEntry<Potion> potion, int level) {
        this.level = level;
        this.setPotion(potion);
    }

    public void brew(RegistryEntry<Potion> potion) {
        this.inventory.clear();
        this.setPotion(potion);
    }

    public void decrementLevel() {
        if (this.level > 0) {
            this.level--;
            if (this.level == 0) {
                this.setPotion(null);
            }
            this.update();
        }
    }
    public void incrementLevel() {
        if (this.level < 3) {
            this.level++;
            this.update();
        }
    }
    public int getLevel() { return this.level; }

    public PotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.ALCHEMY_POT_BE, pos, state);
        this.potion = null;
    }

    public boolean addStack(ItemStack stack) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).isEmpty()) {
                inventory.set(i, stack);
                this.update();
                return true;
            }
        }
        return false;
    }

    public ItemStack pop() {
        for (int i = inventory.size() - 1; i >= 0; i--) {
            if (!inventory.get(i).isEmpty()) {
                var stack = inventory.get(i);
                inventory.set(i, ItemStack.EMPTY);
                this.update();
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    public DefaultedList<ItemStack> items() {
        return inventory;
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        Inventories.writeNbt(nbt, this.inventory, registryLookup);
        var p = potionOrNull(potion);
        if (p != null) {
            nbt.putString("potion", p);
        }
        nbt.putInt("level", level);
    }

    private String potionOrNull(String potion) {
        if (potion == null || potion.isEmpty()) return null;
        return Registries.POTION.get(Identifier.of(potion)) == null ? null : potion;
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        this.inventory = DefaultedList.ofSize(size, ItemStack.EMPTY);
        Inventories.readNbt(nbt, this.inventory, registryLookup);
        this.potion = potionOrNull(nbt.getString("potion"));
        this.level = nbt.getInt("level");
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public boolean isEmpty() {
        return inventory.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getStack(int slot) {
        return inventory.get(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return Inventories.splitStack(inventory, slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(inventory, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        inventory.set(slot, stack);
        this.update();
    }

    private void update() {
        this.markDirty();
        var world = this.getWorld();
        if (world != null && !world.isClient) {
            var state = this.getCachedState();
            world.updateListeners(pos, state, state, 0);
        }
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return false;
    }

    @Override
    public void clear() {
        this.inventory = DefaultedList.ofSize(size, ItemStack.EMPTY);
    }

    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
}
