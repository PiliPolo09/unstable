package uz.armiya.client;

import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EquipmentModelData;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Items;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import uz.armiya.BotEntity;

public class BotRenderer extends BipedEntityRenderer<BotEntity, BipedEntityRenderState, BipedEntityModel<BipedEntityRenderState>> {
    private static final Identifier STEVE = Identifier.ofVanilla("textures/entity/player/wide/steve.png");

    public BotRenderer(EntityRendererFactory.Context context) {
        super(context, new BipedEntityModel<>(context.getPart(EntityModelLayers.PLAYER)), 0.5f);
        addFeature(new ArmorFeatureRenderer<>(this,
                EquipmentModelData.mapToEntityModel(EntityModelLayers.PLAYER_EQUIPMENT,
                        context.getEntityModels(), BipedEntityModel::new),
                context.getEquipmentRenderer()));
    }

    @Override
    public BipedEntityRenderState createRenderState() {
        return new BipedEntityRenderState();
    }

    @Override
    public Identifier getTexture(BipedEntityRenderState state) {
        return STEVE;
    }

    @Override
    public BipedEntityModel.ArmPose getArmPose(BotEntity entity, Arm arm) {
        Hand hand = arm == entity.getMainArm() ? Hand.MAIN_HAND : Hand.OFF_HAND;
        if (entity.isUsingItem() && entity.getActiveHand() == hand) {
            if (entity.getStackInHand(hand).isOf(Items.SHIELD)) return BipedEntityModel.ArmPose.BLOCK;
            if (entity.getStackInHand(hand).isOf(Items.BOW)) return BipedEntityModel.ArmPose.BOW_AND_ARROW;
        }
        return entity.getStackInHand(hand).isEmpty() ? BipedEntityModel.ArmPose.EMPTY : BipedEntityModel.ArmPose.ITEM;
    }
}
