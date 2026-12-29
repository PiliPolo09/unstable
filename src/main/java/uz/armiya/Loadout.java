package uz.armiya;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.collection.DefaultedList;

/** Sozlamalar tayoqning o'zida saqlanadi: 0-35 inventar, 36-39 zirh, 40 offhand. */
public final class Loadout {
    public static final int SIZE = 41;

    public static DefaultedList<ItemStack> read(ItemStack staff) {
        DefaultedList<ItemStack> list = DefaultedList.ofSize(SIZE, ItemStack.EMPTY);
        staff.getOrDefault(DataComponentTypes.CONTAINER, ContainerComponent.DEFAULT).copyTo(list);
        return list;
    }

    public static void write(ItemStack staff, DefaultedList<ItemStack> list) {
        staff.set(DataComponentTypes.CONTAINER, ContainerComponent.fromStacks(list));
    }

    public static int count(ItemStack staff) {
        return staff.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt().getInt("count", 10);
    }

    /** 0 = oson, 1 = o'rta, 2 = qiyin */
    public static int level(ItemStack staff) {
        return staff.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt().getInt("level", 1);
    }

    public static int style(ItemStack staff) {
        return staff.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT)
                .copyNbt().getInt("style", Styles.CUSTOM);
    }

    public static void setStyle(ItemStack staff, int style) {
        save(staff, count(staff), level(staff), style);
    }

    public static void setCount(ItemStack staff, int count) {
        save(staff, Math.max(1, Math.min(100, count)), level(staff), style(staff));
    }

    public static void setLevel(ItemStack staff, int level) {
        save(staff, count(staff), level, style(staff));
    }

    private static void save(ItemStack staff, int count, int level, int style) {
        NbtCompound nbt = new NbtCompound();
        nbt.putInt("count", count);
        nbt.putInt("level", level);
        nbt.putInt("style", style);
        staff.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));
    }
}
