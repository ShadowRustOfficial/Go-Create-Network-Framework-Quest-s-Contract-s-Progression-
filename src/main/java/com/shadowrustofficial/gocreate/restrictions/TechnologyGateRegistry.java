package com.shadowrustofficial.gocreate.restrictions;

import com.shadowrustofficial.gocreate.persistence.GoCreateWorldData;
import com.shadowrustofficial.gocreate.config.FrameworkConfig;
import com.shadowrustofficial.gocreate.integration.minecolonies.MineColoniesBridge;
import net.neoforged.fml.ModList;
import com.shadowrustofficial.gocreate.progression.ObjectiveRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.Optional;

/** Data-pack driven technology gates. Items/blocks are never blocked merely because they are owned. */
public final class TechnologyGateRegistry {
    private record ItemGate(TagKey<Item> tag, String objectiveId) {}
    private record BlockGate(TagKey<Block> tag, String objectiveId) {}

    private static final List<ItemGate> ITEM_GATES = List.of(
        new ItemGate(itemTag("restricted/tier_1"), "gocreate.t1.establish_settlement"),
        new ItemGate(itemTag("restricted/tier_2"), "gocreate.t2.begin_industry"),
        new ItemGate(itemTag("restricted/tier_3"), "gocreate.t3.advanced_industry"),
        new ItemGate(itemTag("restricted/tier_4"), "gocreate.t4.aeronautics"),
        new ItemGate(itemTag("restricted/tier_5"), "gocreate.t5.interplanetary")
    );

    private static final List<BlockGate> BLOCK_GATES = List.of(
        new BlockGate(blockTag("restricted/tier_1"), "gocreate.t1.establish_settlement"),
        new BlockGate(blockTag("restricted/tier_2"), "gocreate.t2.begin_industry"),
        new BlockGate(blockTag("restricted/tier_3"), "gocreate.t3.advanced_industry"),
        new BlockGate(blockTag("restricted/tier_4"), "gocreate.t4.aeronautics"),
        new BlockGate(blockTag("restricted/tier_5"), "gocreate.t5.interplanetary")
    );

    private TechnologyGateRegistry() {}

    private static TagKey<Item> itemTag(String path) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", path));
    }

    private static TagKey<Block> blockTag(String path) {
        return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("gocreate_civilisation", path));
    }

    public static Optional<String> requiredObjective(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return Optional.empty();
        return ITEM_GATES.stream().filter(gate -> stack.is(gate.tag())).map(ItemGate::objectiveId).findFirst();
    }

    public static Optional<String> requiredObjective(BlockState state) {
        if (state == null || state.isAir()) return Optional.empty();
        return BLOCK_GATES.stream().filter(gate -> state.is(gate.tag())).map(BlockGate::objectiveId).findFirst();
    }

    public static boolean hasUnlocked(ServerPlayer player, String objectiveId) {
        if (!FrameworkConfig.ENABLE_CORE_PROGRESSION.get()) return true;
        if (ObjectiveRegistry.get(objectiveId).isEmpty()) return false;
        GoCreateWorldData data = GoCreateWorldData.get(player.server);
        if (data.getOrCreate(player.getUUID()).isComplete(objectiveId)) return true;
        if (!ModList.get().isLoaded("minecolonies")) return false;
        return MineColoniesBridge.findAccessibleColony(player)
            .map(colony -> data.getOrCreateCivilisation(colony.colonyId()).isComplete(objectiveId))
            .orElse(false);
    }

    public static Optional<String> deniedObjective(ServerPlayer player, ItemStack stack) {
        return requiredObjective(stack).filter(id -> !hasUnlocked(player, id));
    }

    public static Optional<String> deniedObjective(ServerPlayer player, BlockState state) {
        return requiredObjective(state).filter(id -> !hasUnlocked(player, id));
    }
}
