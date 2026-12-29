package uz.armiya;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;

public final class Menus {
    private static ItemStack icon(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        stack.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
        return stack;
    }

    public static void openMain(ServerPlayerEntity player, ItemStack staff) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> new MainMenu(syncId, inv, staff), Text.literal("Armiya")));
    }

    private static void openInventory(ServerPlayerEntity player, ItemStack staff) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> new LoadoutMenu(syncId, inv, staff), Text.literal("Botlar inventari")));
    }

    private static void openStyles(ServerPlayerEntity player, ItemStack staff) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                (syncId, inv, p) -> new StyleMenu(syncId, inv, staff), Text.literal("Uslub tanlang")));
    }

    static class StyleMenu extends GenericContainerScreenHandler {
        private final ItemStack staff;

        StyleMenu(int syncId, PlayerInventory playerInventory, ItemStack staff) {
            this(syncId, playerInventory, staff, new SimpleInventory(54));
        }

        private StyleMenu(int syncId, PlayerInventory playerInventory, ItemStack staff, SimpleInventory buttons) {
            super(ScreenHandlerType.GENERIC_9X6, syncId, playerInventory, buttons, 6);
            this.staff = staff;
            for (int i = 0; i < 54; i++) {
                buttons.setStack(i, i < Styles.NAMES.length ? icon(Styles.ICONS[i], Styles.NAMES[i])
                        : icon(Items.GRAY_STAINED_GLASS_PANE, " "));
            }
            buttons.setStack(53, icon(Items.ARROW, "Orqaga"));
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity player) {
            if (!(player instanceof ServerPlayerEntity serverPlayer) || slot < 0) return;
            if (action != SlotActionType.PICKUP && action != SlotActionType.QUICK_MOVE) return;
            if (slot == 53) {
                openMain(serverPlayer, staff);
            } else if (slot < Styles.NAMES.length) {
                Loadout.setStyle(staff, slot);
                if (slot == Styles.CUSTOM) openInventory(serverPlayer, staff);
                else openMain(serverPlayer, staff);
            }
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }
    }

    static class MainMenu extends GenericContainerScreenHandler {
        private final ItemStack staff;
        private final SimpleInventory buttons;

        MainMenu(int syncId, PlayerInventory playerInventory, ItemStack staff) {
            this(syncId, playerInventory, staff, new SimpleInventory(27));
        }

        private MainMenu(int syncId, PlayerInventory playerInventory, ItemStack staff, SimpleInventory buttons) {
            super(ScreenHandlerType.GENERIC_9X3, syncId, playerInventory, buttons, 3);
            this.staff = staff;
            this.buttons = buttons;
            draw();
        }

        private void draw() {
            for (int i = 0; i < 27; i++) buttons.setStack(i, icon(Items.GRAY_STAINED_GLASS_PANE, " "));
            int count = Loadout.count(staff);
            buttons.setStack(2, icon(Items.RED_CONCRETE, "-10"));
            buttons.setStack(3, icon(Items.ORANGE_CONCRETE, "-1"));
            ItemStack number = icon(Items.PAPER, "Nechta: " + count);
            number.setCount(Math.min(count, 64));
            buttons.setStack(4, number);
            buttons.setStack(5, icon(Items.LIME_CONCRETE, "+1"));
            buttons.setStack(6, icon(Items.GREEN_CONCRETE, "+10"));
            buttons.setStack(11, icon(Items.CHEST, "Custom inventar"));
            int style = Loadout.style(staff);
            buttons.setStack(13, icon(Styles.ICONS[style], "Uslub: " + Styles.NAMES[style]));
            int level = Loadout.level(staff);
            Item sword = level == 0 ? Items.WOODEN_SWORD : level == 1 ? Items.IRON_SWORD : Items.NETHERITE_SWORD;
            String levelName = level == 0 ? "Oson" : level == 1 ? "O'rta" : "Qiyin";
            buttons.setStack(15, icon(sword, "Daraja: " + levelName));
            buttons.setStack(20, icon(Items.DIAMOND_SWORD, "Chaqirish"));
            buttons.setStack(22, icon(Items.CLOCK, Army.frozen ? "Davom ettirish" : "To'xtatish"));
            buttons.setStack(24, icon(Items.BARRIER, "Hammasini yo'q qilish"));
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity player) {
            if (!(player instanceof ServerPlayerEntity serverPlayer) || slot < 0 || slot >= 27) return;
            if (action != SlotActionType.PICKUP && action != SlotActionType.QUICK_MOVE) return;
            int count = Loadout.count(staff);
            switch (slot) {
                case 2 -> Loadout.setCount(staff, count - 10);
                case 3 -> Loadout.setCount(staff, count - 1);
                case 5 -> Loadout.setCount(staff, count + 1);
                case 6 -> Loadout.setCount(staff, count + 10);
                case 11 -> { openInventory(serverPlayer, staff); return; }
                case 13 -> { openStyles(serverPlayer, staff); return; }
                case 15 -> Loadout.setLevel(staff, (Loadout.level(staff) + 1) % 3);
                case 20 -> { serverPlayer.closeHandledScreen(); Army.summon(serverPlayer, staff); return; }
                case 22 -> Army.frozen = !Army.frozen;
                case 24 -> Army.removeAll(serverPlayer);
                default -> { return; }
            }
            draw();
            sendContentUpdates();
        }

        @Override
        public ItemStack quickMove(PlayerEntity player, int slot) {
            return ItemStack.EMPTY;
        }
    }

    static class LoadoutMenu extends GenericContainerScreenHandler {
        private final ItemStack staff;
        private final SimpleInventory items;

        LoadoutMenu(int syncId, PlayerInventory playerInventory, ItemStack staff) {
            this(syncId, playerInventory, staff, new SimpleInventory(54));
        }

        private LoadoutMenu(int syncId, PlayerInventory playerInventory, ItemStack staff, SimpleInventory items) {
            super(ScreenHandlerType.GENERIC_9X6, syncId, playerInventory, items, 6);
            this.staff = staff;
            this.items = items;
            DefaultedList<ItemStack> saved = Loadout.read(staff);
            for (int i = 0; i < 36; i++) items.setStack(i, saved.get(i));
            for (int i = 0; i < 5; i++) items.setStack(45 + i, saved.get(36 + i));
            String[] labels = {"Pastda: Bosh", "Pastda: Ko'krak (zirh/elitra)", "Pastda: Oyoq", "Pastda: Poyabzal", "Pastda: Offhand"};
            for (int i = 0; i < 9; i++) {
                items.setStack(36 + i, i < 5 ? icon(Items.LIGHT_GRAY_STAINED_GLASS_PANE, labels[i])
                        : icon(Items.GRAY_STAINED_GLASS_PANE, " "));
            }
            for (int i = 50; i < 53; i++) items.setStack(i, icon(Items.GRAY_STAINED_GLASS_PANE, " "));
            items.setStack(53, icon(Items.ARROW, "Orqaga"));
        }

        private static boolean locked(int slot) {
            return (slot >= 36 && slot <= 44) || (slot >= 50 && slot <= 53);
        }

        @Override
        public void onSlotClick(int slot, int button, SlotActionType action, PlayerEntity player) {
            if (slot == 53) {
                if (player instanceof ServerPlayerEntity serverPlayer) openMain(serverPlayer, staff);
                return;
            }
            if (locked(slot) || action == SlotActionType.PICKUP_ALL) return;
            // Tayoqning o'zini qimirlatib bo'lmaydi
            if (slot >= 0 && slot < slots.size() && slots.get(slot).getStack().isOf(ArmiyaMod.STAFF)) return;
            if (action == SlotActionType.SWAP && player.getInventory().getStack(button).isOf(ArmiyaMod.STAFF)) return;
            super.onSlotClick(slot, button, action, player);
            save();
        }

        private void save() {
            DefaultedList<ItemStack> list = DefaultedList.ofSize(Loadout.SIZE, ItemStack.EMPTY);
            for (int i = 0; i < 36; i++) list.set(i, items.getStack(i).copy());
            for (int i = 0; i < 5; i++) list.set(36 + i, items.getStack(45 + i).copy());
            Loadout.write(staff, list);
        }

        @Override
        public void onClosed(PlayerEntity player) {
            save();
            super.onClosed(player);
        }
    }
}
