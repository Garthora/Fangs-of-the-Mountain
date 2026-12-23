package com.example.wolfhorse.client;

import com.example.wolfhorse.WolfHorseMod;
import com.example.wolfhorse.entity.WolfHorseEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Draws the Tundra DireWolf with the custom Blockbench model and its animations (GeckoLib). */
public class TundraDireWolfRenderer extends GeoEntityRenderer<WolfHorseEntity> {

    public TundraDireWolfRenderer(EntityRendererProvider.Context context) {
        super(context, new TundraDireWolfGeoModel());
        this.shadowRadius = 1.0F;
        this.addRenderLayer(new Saddle(this, context.bakeLayer(Saddle.LAYER)));
        this.addRenderLayer(new Eyes(this));
    }

    /** Coat colours: the texture is tinted for the darker coats. */
    @Override
    public Color getRenderColor(WolfHorseEntity wolf, float partialTick, int packedLight) {
        float[] tint = DireWolfModel.tintFor(wolf.getBreed(), wolf.getVariant());
        return Color.ofRGBA(tint[0], tint[1], tint[2], 1.0F);
    }

    /** Pups are half size. */
    @Override
    public void scaleModelForRender(float widthScale, float heightScale, PoseStack poseStack, WolfHorseEntity wolf,
                                    BakedGeoModel model, boolean isReRender, float partialTick, int packedLight, int packedOverlay) {
        if (wolf.isBaby()) {
            widthScale *= 0.5F;
            heightScale *= 0.5F;
        }
        super.scaleModelForRender(widthScale, heightScale, poseStack, wolf, model, isReRender, partialTick, packedLight, packedOverlay);
    }

    /** Glowing red eyes for Blood Hunt wolves. */
    static class Eyes extends GeoRenderLayer<WolfHorseEntity> {
        private static final RenderType EYES = RenderType.eyes(
                new ResourceLocation(WolfHorseMod.MODID, "textures/entity/tundra_direwolf_blood_eyes.png"));

        Eyes(GeoRenderer<WolfHorseEntity> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, WolfHorseEntity wolf, BakedGeoModel model, RenderType renderType,
                           MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
            if (!wolf.hasBloodEyes() || wolf.isInvisible()) {
                return;
            }
            this.getRenderer().reRender(model, poseStack, buffers, wolf, EYES, buffers.getBuffer(EYES), partialTick,
                    0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** The saddle, strapped to the back so it moves with the animations. */
    static class Saddle extends GeoRenderLayer<WolfHorseEntity> {
        static final ModelLayerLocation LAYER =
                new ModelLayerLocation(new ResourceLocation(WolfHorseMod.MODID, "tundra_direwolf"), "saddle");
        private static final ResourceLocation TEXTURE =
                new ResourceLocation(WolfHorseMod.MODID, "textures/entity/tundra_direwolf_saddle.png");

        private final ModelPart saddle;
        private final Matrix4f backPose = new Matrix4f();
        private final Matrix3f backNormal = new Matrix3f();
        private boolean haveBack;

        Saddle(GeoRenderer<WolfHorseEntity> renderer, ModelPart root) {
            super(renderer);
            this.saddle = root.getChild("saddle");
        }

        static LayerDefinition createLayer() {
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("saddle", CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-5.5F, 0.5F, 1.0F, 11.0F, 5.0F, 10.0F, new CubeDeformation(0.25F)), PartPose.ZERO);
            return LayerDefinition.create(mesh, 64, 32);
        }

        /** Remember where the "back" bone is this frame. */
        @Override
        public void renderForBone(PoseStack poseStack, WolfHorseEntity wolf, GeoBone bone, RenderType renderType,
                                  MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
            if ("back".equals(bone.getName())) {
                this.backPose.set(poseStack.last().pose());
                this.backNormal.set(poseStack.last().normal());
                this.haveBack = true;
            }
        }

        @Override
        public void render(PoseStack poseStack, WolfHorseEntity wolf, BakedGeoModel model, RenderType renderType,
                           MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
            boolean have = this.haveBack;
            this.haveBack = false;
            if (!have || !wolf.isSaddled() || wolf.isBaby() || wolf.isInvisible()) {
                return;
            }
            poseStack.pushPose();
            poseStack.last().pose().set(this.backPose);
            poseStack.last().normal().set(this.backNormal);
            // from GeckoLib's model space to the vanilla model space the saddle box is written in
            poseStack.translate(0.0F, 1.5F, 0.0F);
            poseStack.scale(-1.0F, -1.0F, 1.0F);
            this.saddle.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, overlay);
            poseStack.popPose();
        }
    }
}
