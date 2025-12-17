package tornato.alchemy_overhaul;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.List;
import java.util.stream.Collectors;

import static tornato.alchemy_overhaul.AlchemyOverhaul.identifierOf;

public class ModItems {
    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(content -> {
            content.addAfter(Items.GHAST_TEAR, ModBlocks.SLIME_PASTE, ModBlocks.MAGMA_PASTE);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(content -> {
            content.addAfter(Items.CACTUS, ModBlocks.CACTUS_FLOWER);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(content -> {
            content.addAfter(Items.END_CRYSTAL, ModBlocks.ALCHEMY_POT);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(content -> {
            content.addAfter(Items.CHORUS_FRUIT, ModItems.CORRUPT_FRUIT);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(content -> {
            content.addAfter(Items.SPYGLASS, ModItems.SPOON);
        });
    }
    public static Item register(String path, Item item) {
        return Items.register(identifierOf(path), item);
    }

    public static final Item CORRUPT_FRUIT = register("corrupt_fruit", new CorruptFruitItem(new Item.Settings().food(
            new FoodComponent.Builder().alwaysEdible().nutrition(6).saturationModifier(0.3f)
                    .statusEffect(new StatusEffectInstance(ModEffects.INSOMNIA, 20 * 60 * 15, 0, true, false, true), 1).build()
    ), List.of(
        "Sets your spawn when eaten, regardless of dimension.",
        "Inflicts the player with insomnia."
    )));

    public static final Item SPOON = register("spoon", new ToolTipItem(new Item.Settings().attributeModifiers(
            AttributeModifiersComponent.builder().add(
                    EntityAttributes.GENERIC_ATTACK_KNOCKBACK,
                    new EntityAttributeModifier(identifierOf("spoon_kb"), 1.5, EntityAttributeModifier.Operation.ADD_VALUE),
                    AttributeModifierSlot.forEquipmentSlot(EquipmentSlot.MAINHAND)
            ).build()
    ).maxCount(1), List.of(
        "Comically large. Used to mix potions in the alchemy pot."
    )));

    public static final Item SPLASH_BOTTLE = register("splash_bottle", new Item(new Item.Settings()));
    public static final Item LINGERING_BOTTLE = register("lingering_bottle", new Item(new Item.Settings()));

    private static class ToolTipItem extends Item {
        List<Text> tooltip;

        public ToolTipItem(Settings settings, List<String> tooltip) {
            super(settings);
            this.tooltip = tooltip.stream().map(s -> Text.literal(s).withColor(Colors.LIGHT_GRAY)).collect(Collectors.toUnmodifiableList());
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            tooltip.addAll(this.tooltip);
        }
    }

    // Should be in another class but meh
    private static class CorruptFruitItem extends ToolTipItem {
        public CorruptFruitItem(Settings settings, List<String> tooltip) {
            super(settings, tooltip);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            if (!user.hasStatusEffect(ModEffects.INSOMNIA)) {
                return super.use(world, user, hand);
            }
            return TypedActionResult.fail(user.getStackInHand(hand));
        }
    }
}
