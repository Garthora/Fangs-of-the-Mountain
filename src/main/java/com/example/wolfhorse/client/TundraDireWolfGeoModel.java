package com.example.wolfhorse.client;

import com.example.wolfhorse.WolfHorseMod;
import com.example.wolfhorse.entity.WolfHorseEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

/** The Tundra DireWolf's Blockbench model and animations (exported from blockbench/tundra_direwolf.bbmodel). */
public class TundraDireWolfGeoModel extends GeoModel<WolfHorseEntity> {
    private static final ResourceLocation MODEL = new ResourceLocation(WolfHorseMod.MODID, "geo/tundra_direwolf.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation(WolfHorseMod.MODID, "textures/entity/tundra_direwolf.png");
    private static final ResourceLocation ANIMATIONS = new ResourceLocation(WolfHorseMod.MODID, "animations/tundra_direwolf.animation.json");

    @Override
    public ResourceLocation getModelResource(WolfHorseEntity wolf) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(WolfHorseEntity wolf) {
        return TEXTURE;
    }

    @Override
    public ResourceLocation getAnimationResource(WolfHorseEntity wolf) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(WolfHorseEntity wolf, long instanceId, AnimationState<WolfHorseEntity> state) {
        // sitting: the model has no sit animation, so pose it here (on top of the idle breathing)
        if (wolf.isOrderedToSit() && !wolf.isVehicle()) {
            this.turn("Direwolf", 30.0F);
            this.move("Direwolf", -4.0F);
            this.turn("front_right_leg_1", -30.0F);
            this.turn("front_left_leg_1", -30.0F);
            for (String side : new String[]{"right", "left"}) {
                this.turn("back_" + side + "_leg_1", 50.0F);
                this.turn("back_" + side + "_leg_2", -90.0F);
                this.turn("back_" + side + "_leg_3", 40.0F);
                this.turn("back_" + side + "_foot", -30.0F);
            }
            this.turn("head", -21.0F);
            this.turn("tail", -75.0F);
        }
        // the head follows what the DireWolf is looking at
        EntityModelData data = state.getData(DataTickets.ENTITY_MODEL_DATA);
        CoreGeoBone head = this.getAnimationProcessor().getBone("head");
        if (head != null && data != null) {
            head.setRotX(head.getRotX() + data.headPitch() * Mth.DEG_TO_RAD);
            head.setRotY(head.getRotY() + data.netHeadYaw() * Mth.DEG_TO_RAD);
        }
    }

    private void turn(String name, float degrees) {
        CoreGeoBone bone = this.getAnimationProcessor().getBone(name);
        if (bone != null) {
            bone.setRotX(bone.getRotX() + degrees * Mth.DEG_TO_RAD);
        }
    }

    private void move(String name, float pixelsUp) {
        CoreGeoBone bone = this.getAnimationProcessor().getBone(name);
        if (bone != null) {
            bone.setPosY(bone.getPosY() + pixelsUp);
        }
    }
}
