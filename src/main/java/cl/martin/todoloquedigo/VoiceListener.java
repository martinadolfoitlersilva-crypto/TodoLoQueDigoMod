
package cl.martin.todoloquedigo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.vosk.*;
import javax.sound.sampled.*;
import java.io.File;
import java.util.*;
public class VoiceListener {
 static final Map<String,String> WORDS=new LinkedHashMap<>();
 static long lastTime=0; static String lastWord="";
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
 static void check(String json){
  for(String w:WORDS.keySet()){
   if(json.contains("\""+w+"\"")){
    long now=System.currentTimeMillis();
    if(w.equals(lastWord) && now-lastTime<3000) return;
    lastWord=w; lastTime=now;
    TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Escuche: "+w);
    Minecraft mc=Minecraft.getInstance();
    mc.execute(()->{ if(mc.player!=null){
      mc.player.displayClientMessage(Component.literal(w.toUpperCase()),true);
      mc.player.connection.sendCommand(WORDS.get(w));
    }});
    return;
   }
  }
 }
 public static void start(){
  TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Partiendo escucha...");
  Thread t=new Thread(()->{
   try{
    File modelDir=new File(Minecraft.getInstance().gameDirectory,"vosk-model");
    if(!modelDir.exists()){ TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Falta carpeta vosk-model"); return; }
    LibVosk.setLogLevel(LogLevel.WARNINGS);
    Model model=new Model(modelDir.getAbsolutePath());
    String grammar="[\""+String.join("\",\"",WORDS.keySet())+"\",\"[unk]\"]";
    Recognizer rec=new Recognizer(model,16000,grammar);
    AudioFormat fmt=new AudioFormat(16000,16,1,true,false);
    DataLine.Info info=new DataLine.Info(TargetDataLine.class,fmt);
    TargetDataLine mic=null;
    // Elegir el microfono USB, no el primero que encuentre Java
    for(Mixer.Info mi:AudioSystem.getMixerInfo()){
     Mixer mixer=AudioSystem.getMixer(mi);
     if(!mixer.isLineSupported(info)) continue;
     TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Microfono posible: "+mi.getName());
     if(mi.getName().toLowerCase().contains("usb")){
      mic=(TargetDataLine)mixer.getLine(info);
      TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Usando microfono: "+mi.getName());
      break;
     }
     if(mic==null) mic=(TargetDataLine)mixer.getLine(info);
    }
    if(mic==null) mic=(TargetDataLine)AudioSystem.getLine(info);
    mic.open(fmt); mic.start();
    TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Escuchando...");
    byte[] buf=new byte[4096];
    while(true){
     int n=mic.read(buf,0,buf.length);
     if(n<=0) continue;
     if(rec.acceptWaveForm(buf,n)) check(rec.getResult());
     else check(rec.getPartialResult());
    }
   }catch(Throwable e){ TodoLoQueDigo.LOG.error("[TodoLoQueDigo] ERROR GRAVE", e); }
  },"TodoLoQueDigo-Voice");
  t.setDaemon(true); t.start();
 }
}
