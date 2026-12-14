package dev.illedrabomb.agrigenesis.probe;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
@EventBusSubscriber(modid="agrigenesis")
public final class MineColoniesProbe {
 @SubscribeEvent public static void verify(ServerStartedEvent e) throws Exception {
  var cls=Class.forName("com.minecolonies.core.entity.ai.workers.production.agriculture.EntityAIWorkFarmer");
  var methods=java.util.Arrays.stream(cls.getDeclaredMethods()).map(java.lang.reflect.Method::getName).toList();
  for(String name: java.util.List.of("agrigenesis$findCrop","agrigenesis$harvest","agrigenesis$protectFromHoe","agrigenesis$protectFromPlanting")) {
   if(methods.stream().noneMatch(n -> n.contains(name))) throw new IllegalStateException("Missing applied mixin handler "+name);
   System.out.println("AGRIGENESIS_MINECOLONIES_MIXIN_OK "+name);
  }
 }
}
