package fuzs.swordblockingmechanics.common.init;

import fuzs.puzzleslib.common.api.attachment.v4.DataAttachmentRegistry;
import fuzs.puzzleslib.common.api.attachment.v4.DataAttachmentType;
import fuzs.puzzleslib.common.api.init.v4.registrar.RegistryManager;
import fuzs.swordblockingmechanics.common.SwordBlockingMechanics;
import fuzs.swordblockingmechanics.common.attachment.ParryCooldown;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;

public class ModRegistry {
    static final RegistryManager REGISTRIES = RegistryManager.from(SwordBlockingMechanics.MOD_ID);
    public static final Holder.Reference<SoundEvent> ITEM_SWORD_BLOCK_SOUND_EVENT = REGISTRIES.registerSoundEvent(
            "item.sword.block");

    public static final DataAttachmentType<Entity, ParryCooldown> PARRY_COOLDOWN_ATTACHMENT_TYPE = DataAttachmentRegistry.<ParryCooldown>entityBuilder()
            .build(SwordBlockingMechanics.id("parry_cooldown"));

    public static void bootstrap() {
        // NO-OP
    }
}
