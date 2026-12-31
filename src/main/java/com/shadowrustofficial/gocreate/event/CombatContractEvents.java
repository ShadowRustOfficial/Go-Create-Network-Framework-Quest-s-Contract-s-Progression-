package com.shadowrustofficial.gocreate.event;
import com.shadowrustofficial.gocreate.contracts.DailyContractService;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.monster.Enemy;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
@EventBusSubscriber(modid="gocreate_civilisation")
public final class CombatContractEvents {private CombatContractEvents(){}@SubscribeEvent public static void onLivingDeath(LivingDeathEvent e){if(!(e.getEntity() instanceof Enemy)||e.getEntity().level().isClientSide())return;if(e.getSource().getEntity() instanceof ServerPlayer p)DailyContractService.recordProgress(p,"combat",1);}}
