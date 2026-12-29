package cl.martin.todoloquedigo;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.vosk.*;
import javax.sound.sampled.*;
import java.io.File;
import java.util.*;
public class VoiceListener {
 static final Map<String,String[]> WORDS=new LinkedHashMap<>();
 static final Random RANDOM=new Random();
 static int processed=0; // palabras ya ejecutadas de la frase actual
 static void add(String word,String... commands){ WORDS.put(word,commands); }
 // TP por voz: "como lo dices" -> "nombre exacto en Minecraft"
 static final Map<String,String> PLAYERS=new LinkedHashMap<>();
 static{
  PLAYERS.put("caca","caca123concaca");
  PLAYERS.put("jotaca","JoltanJKK");
 }
 // Evento al azar automatico
 static final long EVENT_EVERY=5*60*1000;
 static long waited=0, lastTick=0;
 static void tickEvent(){
  long now=System.currentTimeMillis();
  long passed=lastTick==0?0:now-lastTick;
  lastTick=now;
  Minecraft mc=Minecraft.getInstance();
  if(mc.player==null){ waited=0; return; } // en el menu parte de cero
  if(mc.isPaused()) return;                // en pausa no avanza
  waited+=passed;
  if(waited<EVENT_EVERY) return;
  waited=0;
  List<String> options=new ArrayList<>(WORDS.keySet());
  options.remove("pobre"); // para que el azar no te borre el inventario
  run(options.get(RANDOM.nextInt(options.size())));
 }
 // "tepe juan", "te pe juan" o "teletransporte juan"
 static boolean asksTp(String[] said,int i){
  if(i>=1 && (said[i-1].equals("tepe") || said[i-1].equals("teletransporte"))) return true;
  return i>=2 && said[i-2].equals("te") && said[i-1].equals("pe");
 }
 static void teleport(String name){
  String user=PLAYERS.get(name);
  TodoLoQueDigo.LOG.info("[TodoLoQueDigo] TP a: "+user);
  Minecraft mc=Minecraft.getInstance();
  mc.execute(()->{ if(mc.player!=null){
    mc.player.displayClientMessage(Component.literal("TP A "+name.toUpperCase()),true);
    mc.player.connection.sendCommand("tp @s "+user);
  }});
 }
 static{
  add("día","time set day");
  add("noche","time set night");
  add("lluvia","weather rain");
  add("trueno","weather thunder");
  add("despejado","weather clear");
  add("pico","give @s minecraft:diamond_pickaxe");
  add("espada","give @s minecraft:diamond_sword");
  add("armadura","give @s minecraft:diamond_chestplate");
  add("diamantes","give @s minecraft:diamond 10");
  add("hierro","give @s minecraft:iron_ingot 10");
  add("oro","give @s minecraft:gold_ingot 10");
  add("carbón","give @s minecraft:coal 20");
  add("madera","give @s minecraft:oak_log 20");
  add("piedra","give @s minecraft:cobblestone 32");
  add("pan","give @s minecraft:bread 5");
  add("carne","give @s minecraft:cooked_beef 5");
  add("manzana","give @s minecraft:apple 5");
  add("zanahoria","give @s minecraft:carrot 5");
  add("antorcha","give @s minecraft:torch 16");
  add("cama","give @s minecraft:red_bed");
  add("cofre","give @s minecraft:chest");
  add("horno","give @s minecraft:furnace");
  add("arco","give @s minecraft:bow");
  add("flechas","give @s minecraft:arrow 20");
  add("escudo","give @s minecraft:shield");
  add("cubo","give @s minecraft:bucket");
  add("barco","give @s minecraft:oak_boat");
  add("arañas","execute at @s run summon minecraft:spider ~2 ~ ~");
  add("zombis","execute at @s run summon minecraft:zombie ~2 ~ ~");
  add("creeper","execute at @s run summon minecraft:creeper ~2 ~ ~");
  add("gólem","execute at @s run summon minecraft:iron_golem ~2 ~ ~");
  add("esqueleto","execute at @s run summon minecraft:skeleton ~2 ~ ~");
  add("bruja","execute at @s run summon minecraft:witch ~2 ~ ~");
  add("pollo","execute at @s run summon minecraft:chicken ~1 ~ ~");
  add("cerdo","execute at @s run summon minecraft:pig ~1 ~ ~");
  add("vaca","execute at @s run summon minecraft:cow ~1 ~ ~");
  add("caballo","execute at @s run summon minecraft:horse ~1 ~ ~");
  add("lobo","execute at @s run summon minecraft:wolf ~1 ~ ~");
  add("aldeano","execute at @s run summon minecraft:villager ~1 ~ ~");
  add("dragón","execute at @s run summon minecraft:ender_dragon ~ ~10 ~");
  add("explosión","execute at @s run summon minecraft:tnt ~ ~1 ~ {Fuse:40}");
  add("aldea","execute at @s run place structure minecraft:village_plains ~10 ~ ~10");
  add("torre","execute at @s run fill ~ ~-1 ~ ~ ~18 ~ minecraft:cobblestone","execute at @s run tp @s ~ ~19 ~");
  add("lago","execute at @s run fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 minecraft:water");
  add("hoyo","execute at @s run fill ~-1 ~-3 ~-1 ~1 ~-1 ~1 minecraft:air");
  add("agua","execute at @s run setblock ~ ~5 ~ minecraft:water");
  add("fuego","execute at @s run setblock ~1 ~ ~ minecraft:fire");
  add("lava","execute at @s run setblock ~2 ~ ~ minecraft:lava");
  add("casa","execute at @s run fill ~-2 ~-1 ~-2 ~2 ~3 ~2 minecraft:oak_planks hollow");
  add("curar","effect give @s minecraft:instant_health 1 10");
  add("volar","effect give @s minecraft:levitation 5 1");
  add("velocidad","effect give @s minecraft:speed 30 2");
  add("salto","effect give @s minecraft:jump_boost 30 2");
  add("veneno","effect give @s minecraft:poison 10 1");
  add("ceguera","effect give @s minecraft:blindness 10 1");
  add("hambre","give @s minecraft:cooked_chicken 10");
  // NUEVAS
  add("susto","execute at @s run playsound minecraft:entity.creeper.primed master @s ~ ~ ~");
  add("yunque","execute at @s run summon minecraft:falling_block ~ ~12 ~ {BlockState:{Name:\"minecraft:anvil\"},Time:1,HurtEntities:1b,FallHurtMax:40,FallHurtAmount:2f}");
  add("gallinas","execute at @s run summon minecraft:chicken ~-1 ~6 ~-1","execute at @s run summon minecraft:chicken ~-1 ~6 ~0","execute at @s run summon minecraft:chicken ~-1 ~6 ~1","execute at @s run summon minecraft:chicken ~0 ~6 ~-1","execute at @s run summon minecraft:chicken ~0 ~6 ~0","execute at @s run summon minecraft:chicken ~0 ~6 ~1","execute at @s run summon minecraft:chicken ~1 ~6 ~-1","execute at @s run summon minecraft:chicken ~1 ~6 ~0","execute at @s run summon minecraft:chicken ~1 ~6 ~1");
  add("perdido","execute at @s run spreadplayers ~ ~ 0 300 false @s");
  add("gigante","execute at @s run summon minecraft:giant ~5 ~ ~");
  add("pobre","clear @s");
 }
 // Vosk devuelve {"text" : "..."} al terminar la frase y {"partial" : "..."} mientras hablas
 static void check(String json,boolean fin){
  int colon=json.indexOf(':');
  String text=json.substring(json.indexOf('"',colon)+1,json.lastIndexOf('"')).trim();
  String[] said=text.isEmpty()?new String[0]:text.split("\\s+");
  for(int i=processed;i<said.length;i++){
   if(PLAYERS.containsKey(said[i]) && asksTp(said,i)) teleport(said[i]);
   else if(WORDS.containsKey(said[i])) run(said[i]);
  }
  processed=fin?0:Math.max(processed,said.length);
 }
 static void run(String w){
  TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Escuche: "+w);
  Minecraft mc=Minecraft.getInstance();
  mc.execute(()->{ if(mc.player!=null){
    mc.player.displayClientMessage(Component.literal(w.toUpperCase()),true);
    for(String command:WORDS.get(w)) mc.player.connection.sendCommand(command);
  }});
 }
 static List<String> vocabulary(){
  List<String> all=new ArrayList<>(WORDS.keySet());
  all.addAll(PLAYERS.keySet());
  Collections.addAll(all,"tepe","te","pe","teletransporte");
  return all;
 }
 public static void start(){
  TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Partiendo escucha...");
  Thread t=new Thread(()->{
   try{
    System.setProperty("jna.encoding","UTF-8"); // para que los acentos lleguen bien en Windows
    File modelDir=new File(Minecraft.getInstance().gameDirectory,"vosk-model");
    if(!modelDir.exists()){ TodoLoQueDigo.LOG.info("[TodoLoQueDigo] Falta carpeta vosk-model"); return; }
    LibVosk.setLogLevel(LogLevel.WARNINGS);
    Model model=new Model(modelDir.getAbsolutePath());
    String grammar="[\""+String.join("\",\"",vocabulary())+"\",\"[unk]\"]";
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
     tickEvent();
     if(n<=0) continue;
     if(rec.acceptWaveForm(buf,n)) check(rec.getResult(),true);
     else check(rec.getPartialResult(),false);
    }
   }catch(Throwable e){ TodoLoQueDigo.LOG.error("[TodoLoQueDigo] ERROR GRAVE", e); }
  },"TodoLoQueDigo-Voice");
  t.setDaemon(true); t.start();
 }
}