
package cl.martin.todoloquedigo;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
@Mod("todoloquedigo")
public class TodoLoQueDigo {
 public static final Logger LOG=LogManager.getLogger("TodoLoQueDigo");
 public TodoLoQueDigo(){
  LOG.info("[TodoLoQueDigo] Mod cargando...");
  if(FMLEnvironment.dist==Dist.CLIENT){
   VoiceListener.start();
  }
 }
}
