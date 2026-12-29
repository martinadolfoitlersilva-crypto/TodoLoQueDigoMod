
package cl.martin.todoloquedigo;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
@Mod("todoloquedigo")
public class TodoLoQueDigo {
 public TodoLoQueDigo(){
  FMLJavaModLoadingContext.get().getModEventBus().addListener(this::clientSetup);
 }
 private void clientSetup(FMLClientSetupEvent e){ VoiceListener.start(); }
}
