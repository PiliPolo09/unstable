package uz.armiya;

import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.DefaultedList;

/** Tayyor PvP to'plamlari. */
public final class Styles {
    public static final String[] NAMES = {
            "Sword PvP", "Axe PvP", "SMP PvP", "Netherite SMP", "Diamond SMP",
            "UHC PvP", "Shieldless UHC", "Pot UHC", "Build UHC", "Pot PvP",
            "NethPot", "DiaPot", "Nodebuff", "Debuff", "OP Pot",
            "Crystal PvP", "Vanilla PvP", "Cart PvP", "HT Cart", "LT Cart",
            "Mace PvP", "Wind Charge Mace", "Elytra Mace", "Rocket Mace", "Spear PvP",
            "Spearmace", "Elytra Spear", "1.8 / Legacy PvP", "Bow PvP", "Crossbow PvP",
            "Sumo PvP", "Stick Fight", "The Bridge", "Custom"
    };
    public static final Item[] ICONS = {
            Items.DIAMOND_SWORD, Items.DIAMOND_AXE, Items.SHIELD, Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE,
            Items.GOLDEN_APPLE, Items.APPLE, Items.GLASS_BOTTLE, Items.LAVA_BUCKET, Items.SPLASH_POTION,
            Items.NETHERITE_HELMET, Items.DIAMOND_HELMET, Items.POTION, Items.SPIDER_EYE, Items.EXPERIENCE_BOTTLE,
            Items.END_CRYSTAL, Items.OBSIDIAN, Items.MINECART, Items.TNT_MINECART, Items.RAIL,
            Items.MACE, Items.WIND_CHARGE, Items.ELYTRA, Items.FIREWORK_ROCKET, Items.IRON_SPEAR,
            Items.DIAMOND_SPEAR, Items.NETHERITE_SPEAR, Items.FISHING_ROD, Items.BOW, Items.CROSSBOW,
            Items.SLIME_BALL, Items.STICK, Items.OAK_PLANKS, Items.CHEST
    };
    public static final int CUSTOM = NAMES.length - 1;

    private final ServerWorld world;
    private final DefaultedList<ItemStack> list = DefaultedList.ofSize(Loadout.SIZE, ItemStack.EMPTY);
    private int next = 0;

    private Styles(ServerWorld world) {
        this.world = world;
    }

    private ItemStack ench(ItemStack stack, RegistryKey<Enchantment> key, int level) {
        stack.addEnchantment(world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOrThrow(key), level);
        return stack;
    }

    private void add(ItemStack stack) {
        if (next < 36) list.set(next++, stack);
    }

    private void add(Item item, int count) {
        add(new ItemStack(item, count));
    }

    /** Bir xil narsadan bir nechta alohida slot. */
    private void potions(Item type, RegistryEntry<Potion> potion, int slots) {
        for (int i = 0; i < slots; i++) add(PotionContentsComponent.createStack(type, potion));
    }

    private void sword(Item item, int sharpness) {
        add(ench(new ItemStack(item), Enchantments.SHARPNESS, sharpness));
    }

    private void armor(Item head, Item chest, Item legs, Item feet, int protection) {
        Item[] items = {head, chest, legs, feet};
        for (int i = 0; i < 4; i++) list.set(36 + i, ench(new ItemStack(items[i]), Enchantments.PROTECTION, protection));
    }

    private void iron(int p) { armor(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, p); }
    private void diamond(int p) { armor(Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, p); }
    private void netherite(int p) { armor(Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, p); }
    private void elytra() { list.set(37, ench(new ItemStack(Items.ELYTRA), Enchantments.UNBREAKING, 3)); }
    private void offhand(Item item) { list.set(40, new ItemStack(item)); }
    private void totems(int n) { for (int i = 0; i < n; i++) add(Items.TOTEM_OF_UNDYING, 1); }

    private void mace() {
        add(ench(ench(new ItemStack(Items.MACE), Enchantments.DENSITY, 5), Enchantments.WIND_BURST, 1));
    }

    private void bow(int power) {
        add(ench(new ItemStack(Items.BOW), Enchantments.POWER, power));
        add(Items.ARROW, 64);
    }

    private void crossbow() {
        add(ench(new ItemStack(Items.CROSSBOW), Enchantments.QUICK_CHARGE, 3));
        add(Items.ARROW, 64);
    }

    private void uhc(boolean shield) {
        diamond(2);
        sword(Items.DIAMOND_SWORD, 3);
        add(Items.DIAMOND_AXE, 1);
        bow(2);
        add(Items.GOLDEN_APPLE, 6);
        add(Items.LAVA_BUCKET, 1);
        add(Items.LAVA_BUCKET, 1);
        add(Items.WATER_BUCKET, 1);
        add(Items.COBWEB, 8);
        add(Items.OAK_PLANKS, 64);
        if (shield) offhand(Items.SHIELD);
    }

    private void pot(boolean netherite, boolean debuff, int heals) {
        if (netherite) netherite(4); else diamond(4);
        sword(netherite ? Items.NETHERITE_SWORD : Items.DIAMOND_SWORD, 5);
        potions(Items.SPLASH_POTION, Potions.STRONG_SWIFTNESS, 3);
        if (debuff) {
            potions(Items.SPLASH_POTION, Potions.STRONG_POISON, 3);
            potions(Items.SPLASH_POTION, Potions.LONG_SLOWNESS, 3);
        }
        potions(Items.SPLASH_POTION, Potions.STRONG_HEALING, heals);
        add(Items.COOKED_BEEF, 64);
    }

    private void smp(boolean netherite) {
        if (netherite) netherite(4); else diamond(4);
        sword(netherite ? Items.NETHERITE_SWORD : Items.DIAMOND_SWORD, 5);
        add(netherite ? Items.NETHERITE_AXE : Items.DIAMOND_AXE, 1);
        add(Items.GOLDEN_APPLE, 32);
        add(Items.ENDER_PEARL, 16);
        add(Items.COBWEB, 16);
        potions(Items.SPLASH_POTION, Potions.STRONG_STRENGTH, 2);
        potions(Items.SPLASH_POTION, Potions.STRONG_SWIFTNESS, 2);
        totems(4);
        offhand(Items.SHIELD);
    }

    private void crystal() {
        netherite(4);
        sword(Items.NETHERITE_SWORD, 5);
        add(Items.END_CRYSTAL, 64);
        add(Items.OBSIDIAN, 64);
        add(Items.ENDER_PEARL, 16);
        add(Items.ENCHANTED_GOLDEN_APPLE, 4);
        add(Items.GOLDEN_APPLE, 32);
        totems(10);
        offhand(Items.TOTEM_OF_UNDYING);
    }

    private void cart(boolean netherite, int carts) {
        if (netherite) netherite(4); else diamond(3);
        sword(netherite ? Items.NETHERITE_SWORD : Items.DIAMOND_SWORD, 4);
        bow(3);
        crossbow();
        add(Items.RAIL, 64);
        for (int i = 0; i < carts; i++) add(Items.TNT_MINECART, 1);
        add(Items.GOLDEN_APPLE, 16);
        offhand(Items.SHIELD);
    }

    public static DefaultedList<ItemStack> build(int style, ServerWorld world) {
        Styles s = new Styles(world);
        switch (style) {
            case 0 -> { s.diamond(3); s.sword(Items.DIAMOND_SWORD, 1); }
            case 1 -> { s.diamond(0); s.add(Items.DIAMOND_AXE, 1); s.sword(Items.DIAMOND_SWORD, 1); s.bow(1); s.crossbow(); s.offhand(Items.SHIELD); }
            case 2, 3 -> s.smp(true);
            case 4 -> s.smp(false);
            case 5 -> s.uhc(true);
            case 6 -> s.uhc(false);
            case 7 -> {
                s.diamond(2); s.sword(Items.DIAMOND_SWORD, 3); s.bow(2); s.add(Items.GOLDEN_APPLE, 6);
                s.potions(Items.SPLASH_POTION, Potions.STRONG_HEALING, 8);
                s.potions(Items.SPLASH_POTION, Potions.STRONG_POISON, 2);
            }
            case 8 -> { s.uhc(true); s.add(Items.OAK_PLANKS, 64); s.add(Items.OAK_PLANKS, 64); }
            case 9 -> s.pot(false, false, 24);
            case 10 -> { s.pot(true, false, 24); s.totems(1); }
            case 11 -> s.pot(false, false, 30);
            case 12 -> s.pot(false, false, 32);
            case 13 -> s.pot(false, true, 22);
            case 14 -> {
                s.potions(Items.SPLASH_POTION, Potions.STRONG_STRENGTH, 3);
                s.pot(true, false, 24);
                s.add(Items.ENCHANTED_GOLDEN_APPLE, 4);
            }
            case 15, 16 -> s.crystal();
            case 17 -> s.cart(false, 8);
            case 18 -> s.cart(true, 12);
            case 19 -> s.cart(false, 4);
            case 20 -> { s.netherite(4); s.mace(); s.sword(Items.NETHERITE_SWORD, 5); s.add(Items.NETHERITE_AXE, 1); s.add(Items.WIND_CHARGE, 64); s.add(Items.GOLDEN_APPLE, 16); s.totems(3); s.offhand(Items.SHIELD); }
            case 21 -> { s.netherite(4); s.mace(); s.add(Items.WIND_CHARGE, 64); s.add(Items.WIND_CHARGE, 64); s.add(Items.GOLDEN_APPLE, 16); s.totems(3); s.offhand(Items.TOTEM_OF_UNDYING); }
            case 22, 23 -> {
                s.netherite(4); s.elytra(); s.mace(); s.sword(Items.NETHERITE_SWORD, 5);
                s.add(Items.FIREWORK_ROCKET, 64); s.add(Items.FIREWORK_ROCKET, 64);
                if (style == 22) s.add(Items.WIND_CHARGE, 32);
                s.add(Items.GOLDEN_APPLE, 16); s.totems(4); s.offhand(Items.TOTEM_OF_UNDYING);
            }
            case 24 -> { s.diamond(3); s.add(s.ench(new ItemStack(Items.DIAMOND_SPEAR), Enchantments.SHARPNESS, 3)); s.add(Items.GOLDEN_APPLE, 8); }
            case 25 -> { s.netherite(4); s.sword(Items.NETHERITE_SPEAR, 5); s.mace(); s.add(Items.WIND_CHARGE, 64); s.add(Items.GOLDEN_APPLE, 16); s.totems(3); s.offhand(Items.TOTEM_OF_UNDYING); }
            case 26 -> { s.netherite(4); s.elytra(); s.sword(Items.NETHERITE_SPEAR, 5); s.add(Items.FIREWORK_ROCKET, 64); s.add(Items.FIREWORK_ROCKET, 64); s.add(Items.GOLDEN_APPLE, 16); s.totems(3); s.offhand(Items.TOTEM_OF_UNDYING); }
            case 27 -> { s.diamond(2); s.sword(Items.DIAMOND_SWORD, 1); s.bow(1); s.add(Items.GOLDEN_APPLE, 4); }
            case 28 -> { s.iron(1); s.bow(3); s.add(Items.ARROW, 64); }
            case 29 -> { s.iron(1); s.crossbow(); s.add(Items.ARROW, 64); }
            case 30 -> { } // Sumo: faqat qo'l
            case 31 -> { s.add(s.ench(new ItemStack(Items.STICK), Enchantments.KNOCKBACK, 2)); s.add(Items.WHITE_WOOL, 64); }
            case 32 -> { s.iron(0); s.sword(Items.IRON_SWORD, 1); s.bow(1); s.add(Items.GOLDEN_APPLE, 8); s.add(Items.WHITE_WOOL, 64); s.add(Items.WHITE_WOOL, 64); }
            default -> { }
        }
        return s.list;
    }
}
