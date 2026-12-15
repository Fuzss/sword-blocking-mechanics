package fuzs.swordblockingmechanics.common.init;

import fuzs.swordblockingmechanics.common.SwordBlockingMechanics;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class ModTags {
    public static class Items {
        public static final TagKey<Item> CAN_PERFORM_SWORD_BLOCKING_ITEM_TAG = register("can_perform_sword_blocking");
        public static final TagKey<Item> OVERRIDES_SWORD_IN_OFFHAND_BLOCKING_ITEM_TAG = register(
                "overrides_sword_blocking_in_offhand");

        private static TagKey<Item> register(String name) {
            return TagKey.create(Registries.ITEM, SwordBlockingMechanics.id(name));
        }
    }
}
