package uz.fightstick;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.equipment.trim.ArmorTrimMaterials;
import net.minecraft.item.equipment.trim.ArmorTrimPatterns;

/** skill: 3 = eng kuchli, 2 = kuchli, 1 = oddiy. */
public record Fighter(String name, int group, int skill, double health, Item icon, Consumer<Kit> kit) {
    public static final String[] GROUPS = {"Protagonists", "Antagonists", "Deuteragonists", "Tritagonists", "Assassins"};
    public static final Item[] GROUP_ICONS = {Items.MACE, Items.WITHER_SKELETON_SKULL, Items.SHIELD, Items.IRON_SWORD, Items.ENDER_EYE};
    public static final List<Fighter> ALL = new ArrayList<>();

    private static void f(String name, int group, int skill, double health, Item icon, Consumer<Kit> kit) {
        ALL.add(new Fighter(name, group, skill, health, icon, kit));
    }

    static {
        // ---- Protagonists ----
        f("Wemmbu", 0, 3, 40, Items.MACE, k -> k.netherite()
                .trim(ArmorTrimPatterns.FLOW, ArmorTrimMaterials.AMETHYST, 0, 1, 2, 3)
                .mace("Gambit", 5, 0, 1, 0).mace("Crucible", 0, 4, 0, 2).spear(null).elytra()
                .sword(null).axe(null).trident("Treasure").add(Items.WIND_CHARGE, 64).supplies().heroTotems());
        f("FlameFrags", 0, 3, 40, Items.NETHERITE_SWORD, k -> k.netherite()
                .trim(ArmorTrimPatterns.RIB, ArmorTrimMaterials.REDSTONE, 0, 3)
                .trim(ArmorTrimPatterns.SILENCE, ArmorTrimMaterials.REDSTONE, 1, 2)
                .sword("Fragger").mace("Incinerator", 0, 4, 1, 2).axe("Cremator")
                .add(Items.WIND_CHARGE, 64).supplies().heroTotems());
        f("ParrotX2", 0, 3, 40, Items.BOW, k -> k.netherite()
                .trim(ArmorTrimPatterns.SILENCE, ArmorTrimMaterials.EMERALD, 0, 1, 2, 3)
                .sword(null).axe(null).bow(5).mace("Stun Slam", 5, 0, 1, 0)
                .add(Items.WIND_CHARGE, 64).add(Items.COBWEB, 16).supplies().heroTotems());
        f("SpokeIsHere", 0, 3, 40, Items.TOTEM_OF_UNDYING, k -> k.netherite()
                .trim(ArmorTrimPatterns.RIB, ArmorTrimMaterials.GOLD, 0, 3)
                .trim(ArmorTrimPatterns.FLOW, ArmorTrimMaterials.GOLD, 1, 2)
                .sword("Sword of Spoke").mace("Vengeance", 0, 4, 1, 2).axe(null)
                .add(Items.WIND_CHARGE, 64).add(Items.COBWEB, 16).add(Items.LAVA_BUCKET, 1)
                .supplies().heroTotems());

        // ---- Antagonists ----
        f("ClownPierce", 1, 3, 40, Items.CARVED_PUMPKIN, k -> k.netherite()
                .trim(ArmorTrimPatterns.FLOW, ArmorTrimMaterials.REDSTONE, 0, 3)
                .trim(ArmorTrimPatterns.SILENCE, ArmorTrimMaterials.REDSTONE, 1, 2)
                .sword(null).axe(null).mace(null, 5, 0, 1, 0).mace(null, 0, 4, 0, 0)
                .add(Items.WIND_CHARGE, 64).supplies().totems(3).shield("Skull Shield"));
        f("Ashswag", 1, 2, 30, Items.FISHING_ROD, k -> k.netherite().sword(null).axe(null)
                .invisibility().supplies().totems(2));
        f("JamatoP", 1, 2, 30, Items.TNT, k -> k.netherite().sword(null)
                .add(Items.COBWEB, 32).add(Items.LAVA_BUCKET, 1).add(Items.LAVA_BUCKET, 1)
                .add(Items.RAIL, 64).add(Items.TNT_MINECART, 1).add(Items.TNT_MINECART, 1).add(Items.TNT_MINECART, 1)
                .supplies().totems(6));
        f("Boosfer", 1, 2, 30, Items.TRIDENT, k -> k.netherite()
                .trim(ArmorTrimPatterns.SNOUT, ArmorTrimMaterials.RESIN, 0, 1, 2, 3)
                .trident(null).mace(null, 0, 0, 0, 0).sword(null)
                .add(Items.WIND_CHARGE, 64).supplies().totems(2));
        f("Arachn1d", 1, 2, 36, Items.NETHERITE_HELMET, k -> k.standard()
                .trim(ArmorTrimPatterns.SNOUT, ArmorTrimMaterials.REDSTONE, 0));
        f("LettuceK", 1, 1, 30, Items.QUARTZ, k -> k.standard().shield(null)
                .trim(ArmorTrimPatterns.WAYFINDER, ArmorTrimMaterials.QUARTZ, 0, 1, 2, 3));
        f("Jaden_MAN", 1, 2, 30, Items.HEART_OF_THE_SEA, k -> k.netherite()
                .trim(ArmorTrimPatterns.RIB, ArmorTrimMaterials.IRON, 3)
                .trident(null).mace(null, 5, 0, 0, 2).add(Items.WIND_CHARGE, 64).supplies().totems(2));
        f("Antaggg", 1, 1, 30, Items.ARROW, k -> k.netherite().bow(5).add(Items.ARROW, 64).sword(null)
                .add(Items.RAIL, 64).add(Items.TNT_MINECART, 1).add(Items.TNT_MINECART, 1).supplies());
        f("Leow0ok", 1, 2, 30, Items.BLACK_BANNER, k -> k.standard().invisibility());

        // ---- Deuteragonists ----
        f("TheobaldTheBird", 2, 3, 36, Items.END_CRYSTAL, k -> k.standard().shield("Pirate Shield")
                .trident(null).add(Items.END_CRYSTAL, 64).add(Items.OBSIDIAN, 64));
        f("Mapicc", 2, 2, 36, Items.ORANGE_BANNER, k -> k.standard().shield("Orange Banner Shield"));
        f("Eggchan", 2, 1, 40, Items.EGG, k -> k.netherite()
                .trim(ArmorTrimPatterns.EYE, ArmorTrimMaterials.DIAMOND, 1)
                .mace("Crucible", 0, 4, 0, 2).add(Items.BOOK, 1).supplies().totems(3));
        f("Lomedy", 2, 2, 36, Items.WHEAT, k -> k.netherite()
                .mace("Incinerator", 0, 4, 1, 2).add(Items.NETHERITE_HOE, 1).supplies().totems(3).shield(null));
        f("Wifies", 2, 1, 30, Items.SPYGLASS, k -> k.netherite().sword(null)
                .add(Items.RAIL, 64).add(Items.TNT_MINECART, 1).add(Items.TNT_MINECART, 1)
                .add(Items.COBWEB, 16).supplies().totems(3));

        // ---- Tritagonists ----
        f("MinuteTech", 3, 3, 40, Items.DRAGON_HEAD, k -> k.netherite()
                .mace("Knightfall", 5, 0, 3, 2).sword("Knightfang").add(Items.WIND_CHARGE, 64).supplies().totems(3));
        f("JumperWho", 3, 2, 30, Items.SPYGLASS, k -> k.standard().invisibility());
        f("PrinceZam", 3, 2, 36, Items.GOLDEN_HELMET, k -> k.standard().bow(4)
                .trim(ArmorTrimPatterns.RIB, ArmorTrimMaterials.GOLD, 0, 1, 2, 3));
        f("Saparata", 3, 2, 36, Items.CAMPFIRE, k -> k.standard().shield(null));
        f("ReinaDrop", 3, 2, 30, Items.WIND_CHARGE, k -> k.standard()
                .mace(null, 5, 0, 1, 0).add(Items.WIND_CHARGE, 64));
        f("_slicee", 3, 2, 30, Items.BLAZE_POWDER, k -> k.standard().mace("Vengeance", 0, 4, 1, 2)
                .add(Items.WIND_CHARGE, 64));
        f("Spongs", 3, 1, 30, Items.SPONGE, k -> k.standard().shield(null));
        f("Deanthebean9", 3, 1, 30, Items.COCOA_BEANS, k -> k.standard().shield(null));

        // ---- Assassins ----
        String[] bat = {"Nufuli", "Unoclaf", "BitOtter", "NifeMC", "TrueArcadia", "copperslab72",
                "Derapchu", "CookieBunsquat", "SmileyyMC"};
        for (String name : bat) {
            f(name, 4, 1, 30, Items.COMPASS, k -> k.standard().bow(4).invisibility());
        }
        f("ItzRealMe", 4, 3, 40, Items.NETHER_STAR, k -> k.netherite()
                .sword(null).axe(null).mace(null, 5, 0, 1, 0).add(Items.WIND_CHARGE, 64).supplies().totems(4));
        f("The Wraiths", 4, 3, 40, Items.POTION, k -> k
                .trim(ArmorTrimPatterns.SILENCE, ArmorTrimMaterials.LAPIS, 0)
                .sword(null).mace(null, 5, 0, 1, 0).trident(null).elytra().invisibility()
                .add(Items.ENCHANTED_GOLDEN_APPLE, 6).add(Items.ENDER_PEARL, 16)
                .add(Items.EXPERIENCE_BOTTLE, 64).totems(5));
    }
}
