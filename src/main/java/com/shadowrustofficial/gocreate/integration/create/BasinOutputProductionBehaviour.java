package com.shadowrustofficial.gocreate.integration.create;

import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.shadowrustofficial.gocreate.production.ProductionTracker;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import java.util.HashMap;
import java.util.Map;

/** Watches Create's output-only basin inventory; inventory extraction and transfer are not counted. */
public final class BasinOutputProductionBehaviour extends BlockEntityBehaviour {
    public static final BehaviourType<BasinOutputProductionBehaviour> TYPE =
        new BehaviourType<>("gocreate_basin_production");

    private final BasinBlockEntity basin;
    private final Map<Integer, ItemStack> lastContents = new HashMap<>();

    public BasinOutputProductionBehaviour(BasinBlockEntity basin) {
        super(basin);
        this.basin = basin;
    }

    @Override
    public BehaviourType<?> getType() { return TYPE; }

    @Override
    public void initialize() {
        super.initialize();
        for (int slot = 0; slot < basin.getOutputInventory().getSlots(); slot++) {
            lastContents.put(slot, basin.getOutputInventory().getStackInSlot(slot).copy());
        }
        basin.getOutputInventory().whenContentsChanged(this::onOutputSlotChanged);
    }

    private void onOutputSlotChanged(int slot) {
        if (!(basin.getLevel() instanceof ServerLevel level)) return;
        ItemStack current = basin.getOutputInventory().getStackInSlot(slot);
        ItemStack previous = lastContents.getOrDefault(slot, ItemStack.EMPTY);
        int produced = 0;
        if (!current.isEmpty()) {
            if (previous.isEmpty() || !ItemStack.isSameItemSameComponents(previous, current)) {
                produced = current.getCount();
            } else if (current.getCount() > previous.getCount()) {
                produced = current.getCount() - previous.getCount();
            }
        }
        lastContents.put(slot, current.copy());
        if (produced > 0) {
            ProductionTracker.recordCreateMachineOutput(
                level,
                basin.getBlockPos(),
                BuiltInRegistries.ITEM.getKey(current.getItem()),
                produced
            );
        }
    }
}
