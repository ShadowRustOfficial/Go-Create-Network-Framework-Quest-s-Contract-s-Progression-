package com.shadowrustofficial.gocreate.client;
import com.mojang.blaze3d.platform.InputConstants;import net.minecraft.client.KeyMapping;import net.neoforged.api.distmarker.Dist;import net.neoforged.bus.api.SubscribeEvent;import net.neoforged.fml.common.EventBusSubscriber;import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;import org.lwjgl.glfw.GLFW;
@EventBusSubscriber(modid="gocreate_civilisation",value=Dist.CLIENT,bus=EventBusSubscriber.Bus.MOD)
public final class FrameworkKeyMappings {
 public static final KeyMapping OPEN_OBJECTIVES=new KeyMapping("key.gocreate_civilisation.open_objectives",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_J,"key.categories.gocreate_civilisation");
 private FrameworkKeyMappings(){}
 @SubscribeEvent public static void register(RegisterKeyMappingsEvent event){event.register(OPEN_OBJECTIVES);}
}
