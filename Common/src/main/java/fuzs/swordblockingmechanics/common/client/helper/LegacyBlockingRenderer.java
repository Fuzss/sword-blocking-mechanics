package fuzs.swordblockingmechanics.common.client.helper;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Those transformations are directly ported from Minecraft 1.7, resulting in pixel-perfect recreation of third-person
 * sword blocking.
 * <p>
 * A lot has changed since then (the whole model system has been rewritten twice in 1.8 and 1.9, and had major changes
 * in 1.14 and 1.15), so every single step that was done in 1.7 is applied again on top of the inverse of the vanilla
 * sword's display transform: vanilla re-applies the display transform of the submitted item, so only the sword's own
 * transform is canceled out and every other item keeps its own.
 * <p>
 * There were multiple classes and layers involved in 1.7, it is noted down below which class every transformation came
 * from.
 * <p>
 * All this is done in code and not using some custom JSON model predicate so that every item is supported by default.
 *
 * @see net.minecraft.client.resources.model.cuboid.ItemTransform#apply(boolean,
 *         com.mojang.blaze3d.vertex.PoseStack.Pose)
 */
public class LegacyBlockingRenderer {
    private static final ItemTransform SWORD_TRANSFORM_RIGHT_HAND = new ItemTransform(new Vector3f(0.0F, -90.0F, 55.0F),
            new Vector3f(0.0F, 0.25F, 0.03125F),
            new Vector3f(0.85F, 0.85F, 0.85F));
    private static final ItemTransform SWORD_TRANSFORM_LEFT_HAND = new ItemTransform(new Vector3f(0.0F, 90.0F, -55.0F),
            new Vector3f(0.0F, 0.25F, 0.03125F),
            new Vector3f(0.85F, 0.85F, 0.85F));

    public static <S extends EntityRenderState> void submitBlockingWithSword(S renderState, ArmedModel<S> model, ItemStackRenderState itemStackRenderState, HumanoidArm humanoidArm, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int packedLight) {
        poseStack.pushPose();
        model.translateToHand(renderState, humanoidArm, poseStack);
        boolean leftHand = humanoidArm == HumanoidArm.LEFT;
        applyItemBlockingTransform(poseStack, leftHand);
        applyTransformInverse(leftHand, poseStack);
        itemStackRenderState.submit(poseStack, submitNodeCollector, packedLight, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();
    }

    private static void applyItemBlockingTransform(PoseStack poseStack, boolean leftHand) {
        BlockingTransform transform = leftHand ? BlockingTransform.LEFT_HAND : BlockingTransform.RIGHT_HAND;
        poseStack.translate(transform.handOffsetX(), 0.4375F, 0.0625F);
        // The blocking transformations.
        poseStack.translate(transform.blockingTranslationX(),
                transform.blockingTranslationY(),
                transform.blockingTranslationZ());
        poseStack.rotateDegrees(Axis.YP, transform.blockingRotationY());
        poseStack.rotateDegrees(Axis.XP, -10.0F);
        poseStack.rotateDegrees(Axis.ZP, transform.blockingRotationZ());
        // The old item layer transformations.
        poseStack.translate(0.0F, 0.1875F, 0.0F);
        // this differs from 1.7 as there was a negative y scale being used, which is not supported on Minecraft 1.16+
        // therefore rotations on X and Y all had to be flipped down the line (and one rotation on X by 180 degrees has been added)
        poseStack.scale(0.625F, 0.625F, 0.625F);
        poseStack.rotateDegrees(Axis.XP, 180.0F);
        poseStack.rotateDegrees(Axis.XN, -100.0F);
        poseStack.rotateDegrees(Axis.YN, transform.layerRotationY());
        // The old item renderer transformations.
        poseStack.translate(0.0F, -0.3F, 0.0F);
        poseStack.scale(1.5F, 1.5F, 1.5F);
        poseStack.rotateDegrees(Axis.YN, 50.0F);
        poseStack.rotateDegrees(Axis.ZP, 335.0F);
        poseStack.translate(-0.9375F, -0.0625F, 0.0F);
        poseStack.translate(0.5F, 0.5F, 0.25F);
        poseStack.rotateDegrees(Axis.YN, 180.0F);
        poseStack.translate(0.0F, 0.0F, 0.28125F);
    }

    /**
     * The exact inverse of {@link ItemTransform#apply(boolean, PoseStack.Pose)} is applied right after, so that in the
     * end nothing has changed.
     */
    private static void applyTransformInverse(boolean leftHand, PoseStack poseStack) {
        ItemTransform itemTransform = leftHand ? SWORD_TRANSFORM_LEFT_HAND : SWORD_TRANSFORM_RIGHT_HAND;
        float angleX = itemTransform.rotation().x();
        float angleY = leftHand ? -itemTransform.rotation().y() : itemTransform.rotation().y();
        float angleZ = leftHand ? -itemTransform.rotation().z() : itemTransform.rotation().z();
        Quaternionf quaternion = new Quaternionf().rotationXYZ(angleX * 0.017453292F,
                angleY * 0.017453292F,
                angleZ * 0.017453292F);
        quaternion.conjugate();
        poseStack.scale(1.0F / itemTransform.scale().x(),
                1.0F / itemTransform.scale().y(),
                1.0F / itemTransform.scale().z());
        poseStack.rotate(quaternion);
        poseStack.translate((leftHand ? -1.0F : 1.0F) * -itemTransform.translation().x(),
                -itemTransform.translation().y(),
                -itemTransform.translation().z());
    }
}
