package uz.armiya.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import uz.armiya.ArmiyaMod;

public class ArmiyaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ArmiyaMod.BOT, BotRenderer::new);
    }
}
