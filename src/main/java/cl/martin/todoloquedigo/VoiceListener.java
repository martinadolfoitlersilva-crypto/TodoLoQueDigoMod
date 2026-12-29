
package cl.martin.todoloquedigo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.vosk.*;
import javax.sound.sampled.*;
import java.io.File;
import java.util.*;
public class VoiceListener {
 static final Map<String,String> WORDS=new LinkedHashMap<>();
 static{
  WORDS.put("dia","time set day"); WORDS.put("noche","time set night");
  WORDS.put("pico","give @s minecraft:diamond_pickaxe");
  WORDS.put("espada","give @s minecraft:diamond_sword");
  WORDS.put("armadura","give @s minecraft:diamond_chestplate");
  WORDS.put("diamantes","give @s minecraft:diamond 10");
  WORDS.put("aranas","execute at @s run summon minecraft:spider ~1 ~ ~");
  WORDS.put("zombis","execute at @s run summon minecraft:zombie ~2 ~ ~");
  WORDS.put("creeper","execute at @s run summon minecraft:creeper ~2 ~ ~");
  WORDS.put("dragon","execute at @s run summon minecraft:ender_dragon ~ ~10 ~");
  WORDS.put("golem","execute at @s run summon minecraft:iron_golem ~2 ~ ~");
  WORDS.put("explosion","execute at @s run summon minecraft:tnt ~ ~1 ~ {fuse:10}");
  WORDS.put("aldea","execute at @s run place structure minecraft:village_plains ~10 ~ ~10");
  WORDS.put("torre","execute at @s run fill ~1 ~ ~ ~1 ~20 ~ minecraft:cobblestone");
  WORDS.put("lago","execute at @s run fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 minecraft:water");
  WORDS.put("hoyo","execute at @s run fill ~-1 ~-3 ~-1 ~1 ~-1 ~1 minecraft:air");
  WORDS.put("agua","execute at @s run setblock ~ ~5 ~ minecraft:water");
  WORDS.put("fuego","execute at @s run setblock ~1 ~ ~ minecraft:fire");
  WORDS.put("lava","execute at @s run setblock ~2 ~ ~ minecraft:lava");
  WORDS.put("casa","execute at @s run fill ~-2 ~ ~-2 ~2 ~3 ~2 minecraft:oak_planks hollow");
  WORDS.put("curar","effect give @s minecraft:instant_health 1 10");
  WORDS.put("volar","effect give @s minecraft:levitation 5 1");
 }
 public static void start(){
  Thread t=new Thread(()->{
   try{
    File modelDir=new File(Minecraft.getInstance().gameDirectory,"vosk-model");
    if(!modelDir.exists()){ System.out.println("[TodoLoQueDigo] Falta carpeta vosk-model"); return; }
    LibVosk.setLogLevel(LogLevel.WARNINGS);
    Model model=new Model(modelDir.getAbsolutePath());
    String grammar="[\""+String.join("\",\"",WORDS.keySet())+"\",\"[unk]\"]";
    Recognizer rec=new Recognizer(model,16000,grammar);
    AudioFormat fmt=new AudioFormat(16000,16,1,true,false);
    TargetDataLine mic=(TargetDataLine)AudioSystem.getLine(new DataLine.Info(TargetDataLine.class,fmt));
    mic.open(fmt); mic.start();
    byte[] buf=new byte[4096];
    while(true){
     int n=mic.read(buf,0,buf.length);
     if(rec.acceptWaveForm(buf,n)){
      String json=rec.getResult();
      for(String w:WORDS.keySet()){
       if(json.contains("\""+w+"\"")){
        Minecraft mc=Minecraft.getInstance();
        mc.execute(()->{
         if(mc.player!=null){
          mc.player.displayClientMessage(Component.literal(w.toUpperCase()),true);
          mc.player.connection.sendCommand(WORDS.get(w));
         }
        });
       }
      }
     }
    }
   }catch(Exception e){ e.printStackTrace(); }
  },"TodoLoQueDigo-Voice");
  t.setDaemon(true); t.start();
 }
}
