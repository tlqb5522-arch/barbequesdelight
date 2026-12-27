package com.mao.barbequesdelight;

import com.mao.barbequesdelight.item.FilledFoodItem;
import com.mao.barbequesdelight.item.GrillItem;
import com.mao.barbequesdelight.item.SeasoningItem;
import com.mao.barbequesdelight.item.SkewerItem;
import com.mao.barbequesdelight.item.SkewerContents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import vectorwing.farmersdelight.common.registry.ModEffects;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class BBQItems {
    public static final TagKey<Item> RAW_SKEWERS = TagKey.create(Registries.ITEM, BarbequesDelight.id("raw_skewers"));
    public static final TagKey<Item> GRILLED_SKEWERS = TagKey.create(Registries.ITEM, BarbequesDelight.id("grilled_skewers"));

    public static final DataComponentType<Seasoning> SEASONING = component("seasoning",
            DataComponentType.<Seasoning>builder().persistent(Seasoning.CODEC).networkSynchronized(Seasoning.STREAM_CODEC).build());
    public static final DataComponentType<SkewerContents> CONTENTS = component("content",
            DataComponentType.<SkewerContents>builder().persistent(SkewerContents.CODEC).networkSynchronized(SkewerContents.STREAM_CODEC).build());

    private static final List<Item> ALL = new ArrayList<>();

    public static final Item GRILL = item("grill", p -> new GrillItem(BBQBlocks.GRILL, p), new Item.Properties().useBlockDescriptionPrefix());
    public static final Item BASIN = item("basin", p -> new BlockItem(BBQBlocks.BASIN, p), new Item.Properties().useBlockDescriptionPrefix());
    public static final Item TRAY = item("tray", p -> new BlockItem(BBQBlocks.TRAY, p), new Item.Properties().useBlockDescriptionPrefix());

    public static final Map<Seasoning, Item> SEASONINGS = new EnumMap<>(Seasoning.class);
    public static final Map<Skewer, Item> RAW = new EnumMap<>(Skewer.class);
    public static final Map<Skewer, Item> GRILLED = new EnumMap<>(Skewer.class);

    static {
        for (Seasoning seasoning : Seasoning.values()) {
            SEASONINGS.put(seasoning, item(seasoning.itemName(), p -> new SeasoningItem(p, seasoning),
                    new Item.Properties().durability(seasoning.powder ? 64 : 16)));
        }
        for (Skewer skewer : Skewer.values()) {
            RAW.put(skewer, item("raw_" + skewer.id() + "_skewer", SkewerItem::new, new Item.Properties()));
        }
        for (Skewer skewer : Skewer.values()) {
            Consumable.Builder eating = Consumables.defaultFood();
            if (skewer.effect != null) {
                eating.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(skewer.effect, skewer.duration), skewer.chance));
            }
            GRILLED.put(skewer, item("grilled_" + skewer.id() + "_skewer", SkewerItem::new,
                    food(skewer.nutrition, skewer.saturation, eating).usingConvertsTo(Items.STICK)));
        }
    }

    public static final Item BURNT_SKEWER = item("burnt_skewer", Item::new, new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).alwaysEdible().build(),
                    Consumables.defaultFood().onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                            new MobEffectInstance(MobEffects.POISON, 200, 1),
                            new MobEffectInstance(MobEffects.NAUSEA, 200, 1)))).build())
            .usingConvertsTo(Items.STICK));
    public static final Item KEBAB_WRAP = item("kebab_wrap", FilledFoodItem::new, food(8, 0.7F, nourishing(1200, 0.5F))
            .component(DataComponents.COMPOSTABLE, new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final Item KEBAB_SANDWICH = item("kebab_sandwich", FilledFoodItem::new, food(14, 0.7F, Consumables.defaultFood())
            .component(DataComponents.COMPOSTABLE, new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)));
    public static final Item BIBIMBAP = item("bibimbap", FilledFoodItem::new, food(16, 0.7F, nourishing(2400, 1.0F))
            .stacksTo(16).usingConvertsTo(Items.BOWL).craftRemainder(Items.BOWL));

    public static final CreativeModeTab TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BarbequesDelight.id("main"),
            FabricCreativeModeTab.builder().icon(() -> new ItemStack(GRILL)).title(Component.translatable("itemGroup.barbequesdelight.main"))
                    .displayItems((parameters, output) -> ALL.forEach(output::accept)).build());

    private BBQItems() {
    }

    static void init() {
    }

    private static Consumable.Builder nourishing(int duration, float chance) {
        return Consumables.defaultFood().onConsume(
                new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(ModEffects.NOURISHMENT, duration), chance));
    }

    private static Item.Properties food(int nutrition, float saturation, Consumable.Builder eating) {
        return new Item.Properties().food(
                new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build(), eating.build());
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BarbequesDelight.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
        ALL.add(item);
        return item;
    }

    private static <T> DataComponentType<T> component(String name, DataComponentType<T> type) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, BarbequesDelight.id(name), type);
    }
}
