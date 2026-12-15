package fuzs.swordblockingmechanics.common.client;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import fuzs.puzzleslib.common.api.client.event.v1.ClientTickEvents;
import fuzs.puzzleslib.common.api.client.event.v1.renderer.ExtractEntityRenderStateCallback;
import fuzs.puzzleslib.common.api.client.event.v1.renderer.SubmitArmWithItemCallback;
import fuzs.swordblockingmechanics.common.SwordBlockingMechanics;
import fuzs.swordblockingmechanics.common.client.handler.AttackIndicatorInGuiHandler;
import fuzs.swordblockingmechanics.common.client.handler.FirstPersonRenderingHandler;

public class SwordBlockingMechanicsClient implements ClientModConstructor {

    @Override
    public void onConstructMod() {
        registerEventHandlers();
    }

    private static void registerEventHandlers() {
        SubmitArmWithItemCallback.EVENT.register(FirstPersonRenderingHandler::onSubmitArmWithItem);
        ExtractEntityRenderStateCallback.EVENT.register(FirstPersonRenderingHandler::onExtractEntityRenderState);
        ClientTickEvents.END.register(AttackIndicatorInGuiHandler::onEndClientTick);
    }

    @Override
    public void onRegisterHudLayers(HudLayersContext context) {
        context.replaceHudLayer(HudLayersContext.CROSSHAIR,
                AttackIndicatorInGuiHandler::replaceBlockingIndicatorLayer);
        context.replaceHudLayer(HudLayersContext.HOTBAR,
                AttackIndicatorInGuiHandler::replaceBlockingIndicatorLayer);
        context.registerHudLayer(HudLayersContext.CROSSHAIR,
                SwordBlockingMechanics.id("crosshair_blocking_indicator"),
                AttackIndicatorInGuiHandler::renderCrosshairBlockingIndicator);
        context.registerHudLayer(HudLayersContext.HOTBAR,
                SwordBlockingMechanics.id("hotbar_blocking_indicator"),
                AttackIndicatorInGuiHandler::renderHotbarBlockingIndicator);
    }
}
