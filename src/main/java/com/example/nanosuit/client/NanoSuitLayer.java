package com.example.nanosuit.client;

import com.example.nanosuit.ClientState;
import com.example.nanosuit.NanoSuit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Слой робо-костюма поверх модели игрока.
 *
 * Обычный вид - два прохода: графитовая броня (освещается как всё вокруг) и светящиеся линии
 * (полная яркость, пульсация).
 *
 * Анимация сборки (progress 0..1; при снятии идёт в обратную сторону): части костюма появляются
 * по очереди - ноги, тело, руки, шлем. Каждая часть влетает со своей стороны, проявляется и
 * «защёлкивается» на место со вспышкой свечения.
 */
public class NanoSuitLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(NanoSuit.MODID, "textures/models/nano_suit.png");
    private static final ResourceLocation GLOW =
            new ResourceLocation(NanoSuit.MODID, "textures/models/nano_suit_glow.png");

    /** Откуда влетает каждая часть (в единицах модели, 16 = 1 блок), порядок как в parts(). */
    private static final float[][] FLY_FROM = {
            {-16.0F, 6.0F, 10.0F},  // правая нога
            {16.0F, 6.0F, 10.0F},   // левая нога
            {0.0F, -4.0F, 28.0F},   // тело (сзади)
            {-26.0F, -8.0F, 0.0F},  // правая рука
            {26.0F, -8.0F, 0.0F},   // левая рука
            {0.0F, -30.0F, 0.0F},   // голова (сверху)
    };

    private final NanoSuitModel model;

    public NanoSuitLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent,
                         EntityModelSet models) {
        super(parent);
        this.model = new NanoSuitModel(models.bakeLayer(NanoSuitModel.LAYER));
    }

    /** Отрезок прогресса, на котором «работает» часть, приведённый к 0..1. */
    private static float stage(float progress, float start, float end) {
        return Mth.clamp((progress - start) / (end - start), 0.0F, 1.0F);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        if (player.isInvisible()) return;
        float progress = ClientState.progress(player.getUUID());
        if (progress <= 0.0F) return;

        getParentModel().copyPropertiesTo(model);
        model.prepareMobModel(player, limbSwing, limbSwingAmount, partialTick);
        model.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        model.hat.visible = false;

        boolean assembling = progress < 1.0F;
        ModelPart[] parts = {model.rightLeg, model.leftLeg, model.body, model.rightArm, model.leftArm, model.head};
        float qLeg = assembling ? stage(progress, 0.00F, 0.40F) : 1.0F;
        float qBody = assembling ? stage(progress, 0.20F, 0.65F) : 1.0F;
        float qArm = assembling ? stage(progress, 0.35F, 0.80F) : 1.0F;
        float qHead = assembling ? stage(progress, 0.55F, 1.00F) : 1.0F;
        float[] q = {qLeg, qLeg, qBody, qArm, qArm, qHead};

        if (assembling) {
            for (int i = 0; i < parts.length; i++) {
                float k = 1.0F - q[i];
                k = k * k * k; // ease-out: сначала быстро, у цели плавно
                parts[i].x += FLY_FROM[i][0] * k;
                parts[i].y += FLY_FROM[i][1] * k;
                parts[i].z += FLY_FROM[i][2] * k;
            }
        }

        // проход 1: броня (при сборке - полупрозрачная, красная вспышка при уроне работает как обычно)
        RenderType armorType = assembling ? RenderType.entityTranslucent(TEXTURE) : RenderType.entityCutoutNoCull(TEXTURE);
        VertexConsumer armor = buffers.getBuffer(armorType);
        int overlay = LivingEntityRenderer.getOverlayCoords(player, 0.0F);
        for (int i = 0; i < parts.length; i++) {
            if (q[i] <= 0.0F) continue;
            float alpha = assembling ? Mth.clamp(q[i] * 2.0F, 0.0F, 1.0F) : 1.0F;
            parts[i].render(pose, armor, light, overlay, 1.0F, 1.0F, 1.0F, alpha);
        }

        // проход 2: свечение; при сборке ярче и с двойной вспышкой, пока часть не встала на место
        float pulse = assembling ? 1.0F : 0.8F + 0.2F * (float) Math.sin((player.tickCount + partialTick) * 0.15F);
        VertexConsumer glow = buffers.getBuffer(RenderType.eyes(GLOW));
        for (int i = 0; i < parts.length; i++) {
            if (q[i] <= 0.0F) continue;
            float alpha = assembling ? Mth.clamp(q[i] * 2.0F, 0.0F, 1.0F) : 1.0F;
            parts[i].render(pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    pulse, pulse, pulse, alpha);
            if (assembling && q[i] < 1.0F) {
                parts[i].render(pose, glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                        pulse, pulse, pulse, alpha);
            }
        }
    }
}
