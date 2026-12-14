package dev.illedrabomb.agrigenesis.probe;
import dev.illedrabomb.agrigenesis.content.CropItems;
import dev.illedrabomb.agrigenesis.content.CropComponents;
import dev.illedrabomb.agrigenesis.genetics.Genome;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
@EventBusSubscriber(modid="agrigenesis")
public final class MekanismProbe {
 @SubscribeEvent public static void verify(ServerStartedEvent e) {
  var seed = CropItems.seedWithGenome(new Genome("minecraft:carrot_plant", 10, 10, 10));
  seed.set(CropComponents.ANALYZED.get(), true);
  for (String[] row : new String[][] {{"crushing/genetic_seed_bio_fuel","mekanism:bio_fuel"},{"enriching/genetic_seed_bone_meal","minecraft:bone_meal"}}) {
   var id=ResourceLocation.fromNamespaceAndPath("agrigenesis_mekanism",row[0]);
   var holder=e.getServer().getRecipeManager().byKey(id).orElseThrow(() -> new IllegalStateException("Missing "+id));
   if (!(holder.value() instanceof ItemStackToItemStackRecipe recipe)) throw new IllegalStateException("Wrong type "+id);
   if (!recipe.test(seed) || recipe.test(new net.minecraft.world.item.ItemStack(Items.STONE))) throw new IllegalStateException("Bad ingredient "+id);
   var out=recipe.getOutput(seed);
   if (!net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(out.getItem()).toString().equals(row[1]) || out.getCount()!=1) throw new IllegalStateException("Bad output "+id);
   System.out.println("AGRIGENESIS_MEKANISM_PROBE_OK " + id + " 10/10/10 analyzed -> " + row[1]);
  }
 }
}
