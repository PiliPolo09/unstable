package uz.armiya;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class ArmiyaMod implements ModInitializer {
    public static final String ID = "armiya";
    public static Item STAFF;
    public static EntityType<BotEntity> BOT;

    @Override
    public void onInitialize() {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(ID, "commander_staff"));
        STAFF = Registry.register(Registries.ITEM, itemKey,
                new StaffItem(new Item.Settings().registryKey(itemKey).maxCount(1)));

        RegistryKey<EntityType<?>> botKey = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(ID, "bot"));
        BOT = Registry.register(Registries.ENTITY_TYPE, botKey,
                EntityType.Builder.create(BotEntity::new, SpawnGroup.MONSTER)
                        .dimensions(0.6f, 1.8f)
                        .maxTrackingRange(10)
                        .disableSaving()
                        .build(botKey));
        FabricDefaultAttributeRegistry.register(BOT, BotEntity.attributes());

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(STAFF));

        ServerTickEvents.END_SERVER_TICK.register(TempBlocks::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> TempBlocks.clear());

        // Dunyoga kirganda tayoq beriladi (agar yo'q bo'lsa)
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> server.execute(() -> {
            ServerPlayerEntity player = handler.getPlayer();
            for (int i = 0; i < player.getInventory().size(); i++) {
                if (player.getInventory().getStack(i).isOf(STAFF)) return;
            }
            player.getInventory().insertStack(new ItemStack(STAFF));
        }));
    }
}
