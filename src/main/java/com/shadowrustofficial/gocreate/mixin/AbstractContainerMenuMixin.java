package com.shadowrustofficial.gocreate.mixin;

import com.shadowrustofficial.gocreate.restrictions.TechnologyGateRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stops gated results being taken from the vanilla 2x2 and 3x3 crafting result slots. */
@Mixin(value = AbstractContainerMenu.class, remap = false)
public abstract class AbstractContainerMenuMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true, remap = false)
    private void gocreate$restrictCraftingResult(int slotId, int button, ClickType clickType,
                                                  Player player, CallbackInfo callback) {
        if (slotId != 0 || !(((Object) this) instanceof CraftingMenu)) return;
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        ItemStack result = menu.getSlot(0).getItem();
        TechnologyGateRegistry.deniedObjective(serverPlayer, result).ifPresent(objectiveId -> {
            callback.cancel();
            String title = com.shadowrustofficial.gocreate.progression.ObjectiveRegistry.get(objectiveId)
                .map(com.shadowrustofficial.gocreate.progression.ObjectiveDefinition::title)
                .orElse(objectiveId);
            serverPlayer.sendSystemMessage(Component.literal("Crafting locked. Complete: " + title));
        });
    }
}
