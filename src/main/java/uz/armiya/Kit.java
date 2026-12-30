package uz.fightstick;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.equipment.trim.ArmorTrim;
import net.minecraft.item.equipment.trim.ArmorTrimMaterial;
import net.minecraft.item.equipment.trim.ArmorTrimPattern;
import net.minecraft.potion.Potions;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.collection.DefaultedList;

/** Bir jangchining inventari: 0-35 sumka, 36-39 zirh, 40 offhand. */
public final class Kit {
    public static final int SIZE = 41;

    private final ServerWorld world;
    public final DefaultedList<ItemStack> list = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
    private int next = 0;

    public Kit(ServerWorld world) {
        this.world = world;
    }

    private ItemStack ench(ItemStack stack, RegistryKey<Enchantment> key, int level) {
        stack.addEnchantment(world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(key), level);
        return stack;
    }

    private static ItemStack named(ItemStack stack, String name) {
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    private ItemStack durable(ItemStack stack) {
        ench(stack, Enchantments.UNBREAKING, 3);
        return ench(stack, Enchantments.MENDING, 1);
    }

    public Kit add(ItemStack stack) {
        if (next < 36) list.set(next++, stack);
        return this;
    }

    public Kit add(Item item, int count) {
        return add(new ItemStack(item, count));
    }

    // ---- zirh ----

    private Kit armor(Item head, Item chest, Item legs, Item feet) {
        Item[] items = {head, chest, legs, feet};
        for (int i = 0; i < 4; i++) {
            list.set(36 + i, durable(ench(new ItemStack(items[i]), Enchantments.PROTECTION, 4)));
        }
        return this;
    }

    public Kit netherite() {
        return armor(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS);
    }

    /** slot: 0 bosh, 1 ko'krak, 2 oyoq, 3 poyabzal */
    public Kit trim(RegistryKey<ArmorTrimPattern> pattern, RegistryKey<ArmorTrimMaterial> material, int... slots) {
        ArmorTrim trim = new ArmorTrim(
                world.getRegistryManager().getOrThrow(RegistryKeys.TRIM_MATERIAL).getOrThrow(material),
                world.getRegistryManager().getOrThrow(RegistryKeys.TRIM_PATTERN).getOrThrow(pattern));
        for (int slot : slots) {
            if (!list.get(36 + slot).isEmpty()) list.get(36 + slot).set(DataComponentTypes.TRIM, trim);
        }
        return this;
    }

    // ---- qurollar ----

    public Kit sword(String name) {
        ItemStack s = durable(ench(new ItemStack(Items.NETHERITE_SWORD), Enchantments.SHARPNESS, 5));
        return add(name == null ? s : named(s, name));
    }

    public Kit axe(String name) {
        ItemStack s = durable(ench(new ItemStack(Items.NETHERITE_AXE), Enchantments.SHARPNESS, 5));
        return add(name == null ? s : named(s, name));
    }

    public Kit mace(String name, int density, int breach, int windBurst, int fireAspect) {
        ItemStack s = durable(new ItemStack(Items.MACE));
        if (density > 0) ench(s, Enchantments.DENSITY, density);
        if (breach > 0) ench(s, Enchantments.BREACH, breach);
        if (windBurst > 0) ench(s, Enchantments.WIND_BURST, windBurst);
        if (fireAspect > 0) ench(s, Enchantments.FIRE_ASPECT, fireAspect);
        return add(name == null ? s : named(s, name));
    }

    public Kit spear(String name) {
        ItemStack s = durable(ench(ench(new ItemStack(Items.NETHERITE_SPEAR), Enchantments.SHARPNESS, 5), RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.ofVanilla("lunge")), 3));
        return add(name == null ? s : named(s, name));
    }

    /** Offhandda 1 ta totem, inventarda yana 4 ta. */
    public Kit heroTotems() {
        list.set(40, new ItemStack(Items.TOTEM_OF_UNDYING));
        return totems(4);
    }

    public Kit trident(String name) {
        ItemStack s = durable(ench(ench(new ItemStack(Items.TRIDENT), Enchantments.LOYALTY, 3), Enchantments.IMPALING, 5));
        return add(name == null ? s : named(s, name));
    }

    public Kit bow(int power) {
        add(durable(ench(new ItemStack(Items.BOW), Enchantments.POWER, power)));
        return add(Items.ARROW, 64);
    }

    public Kit shield(String name) {
        ItemStack s = durable(new ItemStack(Items.SHIELD));
        list.set(40, name == null ? s : named(s, name));
        return this;
    }

    public Kit elytra() {
        add(durable(new ItemStack(Items.ELYTRA)));
        add(Items.FIREWORK_ROCKET, 64);
        return add(Items.FIREWORK_ROCKET, 64);
    }

    public Kit totems(int n) {
        for (int i = 0; i < n; i++) add(Items.TOTEM_OF_UNDYING, 1);
        return this;
    }

    public Kit invisibility() {
        for (int i = 0; i < 2; i++) add(PotionContentsComponent.createStack(Items.SPLASH_POTION, Potions.LONG_INVISIBILITY));
        return this;
    }

    /** Golden apple va ender pearl. */
    public Kit supplies() {
        add(Items.GOLDEN_APPLE, 32);
        return add(Items.ENDER_PEARL, 16);
    }

    /** Standart to'plam: qilich, bolta, olma, pearl, totem. */
    public Kit standard() {
        return netherite().sword(null).axe(null).supplies().totems(2);
    }
}
