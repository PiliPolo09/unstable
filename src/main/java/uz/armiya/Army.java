package uz.armiya;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;

public final class Army {
    private static final List<BotEntity> BOTS = new ArrayList<>();
    public static boolean frozen = false;

    public static void summon(ServerPlayerEntity player, ItemStack staff) {
        removeAll(player);
        frozen = false;
        ServerWorld world = (ServerWorld) player.getEntityWorld();
        int count = Loadout.count(staff);
        int style = Loadout.style(staff);
        DefaultedList<ItemStack> loadout = style == Styles.CUSTOM ? Loadout.read(staff) : Styles.build(style, world);

        double yaw = Math.toRadians(player.getYaw());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw);
        int columns = Math.min(10, count);
        for (int i = 0; i < count; i++) {
            double side = (i % columns - (columns - 1) / 2.0) * 1.5;
            double forward = 12 + (i / columns) * 1.5;
            double x = player.getX() + fx * forward - fz * side;
            double z = player.getZ() + fz * forward + fx * side;

            BotEntity bot = new BotEntity(ArmiyaMod.BOT, world);
            bot.refreshPositionAndAngles(x, floorY(world, x, player.getY(), z), z, player.getYaw() + 180, 0);
            bot.setup(player.getUuid(), loadout, Loadout.level(staff), style);
            world.spawnEntity(bot);
            BOTS.add(bot);
        }
        player.sendMessage(Text.literal(count + " ta askar chaqirildi. 3 soniyadan keyin jang!"), true);
    }

    private static double floorY(ServerWorld world, double x, double startY, double z) {
        int base = (int) Math.floor(startY);
        for (int y = base + 4; y >= base - 12; y--) {
            BlockPos pos = BlockPos.ofFloored(x, y, z);
            if (!world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty()
                    && world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()
                    && world.getBlockState(pos.up()).getCollisionShape(world, pos.up()).isEmpty()) {
                return y;
            }
        }
        return startY;
    }

    public static void removeAll(ServerPlayerEntity player) {
        TempBlocks.clear();
        BOTS.removeIf(bot -> {
            if (bot.isRemoved()) return true;
            if (bot.isOwner(player.getUuid())) {
                bot.discard();
                return true;
            }
            return false;
        });
    }
}
