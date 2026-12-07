package fuzs.swordblockingmechanics.common.client.helper;

/**
 * The hand-varying inputs of the Minecraft 1.7 third-person blocking chain: the arm offset, the blocking translation,
 * the two blocking rotations and the old item layer's Y rotation. The chain itself stays in the renderer; keeping the
 * per-hand values here, free of Minecraft types, lets the self-check compose the chain from the production values.
 */
public record BlockingTransform(float handOffsetX,
                                float blockingTranslationX,
                                float blockingTranslationY,
                                float blockingTranslationZ,
                                float blockingRotationY,
                                float blockingRotationZ,
                                float layerRotationY) {
    public static final BlockingTransform RIGHT_HAND = new BlockingTransform(-1.0F / 16.0F,
            0.05F,
            0.0F,
            -0.1F,
            -50.0F,
            -60.0F,
            45.0F);
    public static final BlockingTransform LEFT_HAND = new BlockingTransform(1.0F / 16.0F,
            -0.035F,
            0.045F,
            -0.135F,
            50.0F,
            60.0F,
            35.0F);
}
