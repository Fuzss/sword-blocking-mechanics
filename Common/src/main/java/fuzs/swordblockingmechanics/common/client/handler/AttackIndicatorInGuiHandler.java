package fuzs.swordblockingmechanics.common.client.handler;

import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import fuzs.swordblockingmechanics.common.SwordBlockingMechanics;
import fuzs.swordblockingmechanics.common.config.ClientConfig;
import fuzs.swordblockingmechanics.common.handler.SwordBlockingHandler;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public class AttackIndicatorInGuiHandler {
    public static final Identifier GUI_ICONS_LOCATION = SwordBlockingMechanics.id("textures/gui/icons.png");

    private static double oldParryStrengthScale;

    public static void onEndClientTick(Minecraft minecraft) {
        if (minecraft.player != null) {
            oldParryStrengthScale = SwordBlockingHandler.getParryStrengthScale(minecraft.player);
        }
    }

    private static double getParryStrengthScale(Player player, float partialTick) {
        double scale = SwordBlockingHandler.getParryStrengthScale(player);
        return Mth.lerp(partialTick, oldParryStrengthScale, scale);
    }

    private static boolean shouldSuppressAttackIndicator(GuiGraphicsExtractor guiGraphics) {
        if (!SwordBlockingMechanics.CONFIG.get(ClientConfig.class).renderParryIndicator) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && getParryStrengthScale(minecraft.player,
                guiGraphics.deltaTracker().getGameTimeDeltaPartialTick(false)) != 0.0;
    }

    public static HudLayersContext.Layer replaceBlockingIndicatorLayer(HudLayersContext.Layer layer) {
        return new HudLayersContext.Layer() {
            @Override
            public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
                if (!shouldSuppressAttackIndicator(guiGraphics)) {
                    layer.extractRenderState(guiGraphics);
                    return;
                }

                Options options = Minecraft.getInstance().options;
                AttackIndicatorStatus attackIndicator = options.attackIndicator().get();
                options.attackIndicator().set(AttackIndicatorStatus.OFF);
                try {
                    layer.extractRenderState(guiGraphics);
                } finally {
                    options.attackIndicator().set(attackIndicator);
                }
            }

            @Override
            public void update(DeltaTracker deltaTracker) {
                layer.update(deltaTracker);
            }
        };
    }

    public static void renderCrosshairBlockingIndicator(GuiGraphicsExtractor guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR && minecraft.player != null
                && shouldSuppressAttackIndicator(guiGraphics)) {
            if (minecraft.options.getCameraType().isFirstPerson()) {
                int posX = guiGraphics.guiWidth() / 2 - 8;
                int posY = guiGraphics.guiHeight() / 2 - 7 + 16;
                float partialTick = guiGraphics.deltaTracker().getGameTimeDeltaPartialTick(false);
                double parryStrengthScale = getParryStrengthScale(minecraft.player, partialTick);
                int textureHeight = (int) (Math.abs(parryStrengthScale) * 15.0);
                guiGraphics.blit(GuiPipeline.CROSSHAIR, GUI_ICONS_LOCATION, posX, posY, 54, 0, 16, 14, 256, 256);
                guiGraphics.blit(GuiPipeline.CROSSHAIR,
                        GUI_ICONS_LOCATION,
                        posX,
                        posY + 14 - textureHeight,
                        70,
                        14 - textureHeight,
                        16,
                        textureHeight,
                        256,
                        256);
            }
        }
    }

    public static void renderHotbarBlockingIndicator(GuiGraphicsExtractor guiGraphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR && minecraft.player != null
                && shouldSuppressAttackIndicator(guiGraphics)) {
            int posX;
            if (minecraft.player.getMainArm() == HumanoidArm.LEFT) {
                posX = guiGraphics.guiWidth() / 2 - 91 - 22;
            } else {
                posX = guiGraphics.guiWidth() / 2 + 91 + 6;
            }

            int posY = guiGraphics.guiHeight() - 20;
            float partialTick = guiGraphics.deltaTracker().getGameTimeDeltaPartialTick(false);
            double parryStrengthScale = getParryStrengthScale(minecraft.player, partialTick);
            int textureHeight = (int) (Math.abs(parryStrengthScale) * 19.0F);
            guiGraphics.blit(GuiPipeline.TEXTURED, GUI_ICONS_LOCATION, posX, posY, 0, 0, 18, 18, 256, 256);
            guiGraphics.blit(GuiPipeline.TEXTURED,
                    GUI_ICONS_LOCATION,
                    posX,
                    posY + 18 - textureHeight,
                    18,
                    18 - textureHeight,
                    18,
                    textureHeight,
                    256,
                    256);
        }
    }
}
