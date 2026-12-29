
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
  WORDS.put("torre","execute at @s run fill ~ ~-1 ~ ~ ~18 ~ minecraft:cobblestone;execute at @s run tp @s ~ ~19 ~");
  WORDS.put("lago","execute at @s run fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 minecraft:water");
  WORDS.put("hoyo","execute at @s run fill ~-1 ~-3 ~-1 ~1 ~-1 ~1 minecraft:air");
  WORDS.put("agua","execute at @s run setblock ~ ~5 ~ minecraft:water");
  WORDS.put("fuego","execute at @s run setblock ~1 ~ ~ minecraft:fire");
  WORDS.put("lava","execute at @s run setblock ~2 ~ ~ minecraft:lava");
  WORDS.put("casa","execute at @s run fill ~-2 ~ ~-2 ~2 ~3 ~2 minecraft:oak_planks hollow");
  WORDS.put("curar","effect give @s minecraft:instant_health 1 10");
  WORDS.put("volar","effect give @s minecraft:levitation 5 1");
  WORDS.put("hierro","give @s minecraft:iron_ingot 10");
  WORDS.put("oro","give @s minecraft:gold_ingot 10");
  WORDS.put("carbon","give @s minecraft:coal 20");
  WORDS.put("madera","give @s minecraft:oak_log 20");
  WORDS.put("piedra","give @s minecraft:cobblestone 32");
  WORDS.put("pan","give @s minecraft:bread 5");
  WORDS.put("carne","give @s minecraft:cooked_beef 5");
  WORDS.put("manzana","give @s minecraft:apple 5");
  WORDS.put("zanahoria","give @s minecraft:carrot 5");
  WORDS.put("pollo","execute at @s run summon minecraft:chicken ~1 ~ ~");
  WORDS.put("cerdo","execute at @s run summon minecraft:pig ~1 ~ ~");
  WORDS.put("vaca","execute at @s run summon minecraft:cow ~1 ~ ~");
  WORDS.put("caballo","execute at @s run summon minecraft:horse ~1 ~ ~");
  WORDS.put("lobo","execute at @s run summon minecraft:wolf ~1 ~ ~");
  WORDS.put("aldeano","execute at @s run summon minecraft:villager ~1 ~ ~");
  WORDS.put("esqueleto","execute at @s run summon minecraft:skeleton ~2 ~ ~");
  WORDS.put("bruja","execute at @s run summon minecraft:witch ~2 ~ ~");
  WORDS.put("antorcha","give @s minecraft:torch 16");
  WORDS.put("cama","give @s minecraft:red_bed");
  WORDS.put("cofre","give @s minecraft:chest");
  WORDS.put("horno","give @s minecraft:furnace");
  WORDS.put("arco","give @s minecraft:bow");
  WORDS.put("flechas","give @s minecraft:arrow 20");
  WORDS.put("escudo","give @s minecraft:shield");
  WORDS.put("cubo","give @s minecraft:bucket");
  WORDS.put("barco","give @s minecraft:oak_boat");
  WORDS.put("lluvia","weather rain");
  WORDS.put("trueno","weather thunder");
  WORDS.put("despejado","weather clear");
  WORDS.put("velocidad","effect give @s minecraft:speed 30 2");
  WORDS.put("salto","effect give @s minecraft:jump_boost 30 2");
  WORDS.put("veneno","effect give @s minecraft:poison 10 1");
  WORDS.put("ceguera","effect give @s minecraft:blindness 10 1");
  WORDS.put("hambre","give @s minecraft:cooked_chicken 10");
 }
 static void check(String json){
  // Solo aceptar si el reconocedor esta seguro (confianza 0.65 o mas)
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\"conf\\"\\s*:\\s*([0-9.]+)").matcher(json);
  if(m.find() && Double.parseDouble(m.group(1))<0.65) return;
  for(String w:WORDS.keySet()){
   if(json.contains("\""+w+"\"")){
    long now=System.currentTimeMillis();
    if(w.equals(lastWord) && now-lastTime<3000) return;
    lastWord=w; lastTime=now;
    TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Escuche: "+w);
    Minecraft mc=Minecraft.getInstance();
    mc.execute(()->{ if(mc.player!=null){
      mc.player.displayClientMessage(Component.literal(w.toUpperCase()),true);
      for(String cmd:WORDS.get(w).split(";")) mc.player.connection.sendCommand(cmd);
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
    Recognizer rec=new Recognizer(model,16000,grammar); rec.setWords(true);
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
     // Amplificar x2 y cortar ruido bajo
     for(int i=0;i+1<n;i+=2){
      int s=(buf[i]&0xff)|((int)buf[i+1]<<8);
      if(Math.abs(s)<300) s=0;
      s=Math.max(-32767,Math.min(32767,s*2));
      buf[i]=(byte)(s&0xff); buf[i+1]=(byte)((s>>8)&0xff);
     }
     if(rec.acceptWaveForm(buf,n)) check(rec.getResult());
    }
   }catch(Throwable e){ TodoLoQueDigo.LOG.error("[TodoLoQueDigo] ERROR GRAVE", e); }
  },"TodoLoQueDigo-Voice");
  t.setDaemon(true); t.start();
 }
}
