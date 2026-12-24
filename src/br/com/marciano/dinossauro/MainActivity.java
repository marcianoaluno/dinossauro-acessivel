package br.com.marciano.dinossauro;
import android.app.Activity;import android.content.*;import android.graphics.*;import android.media.*;import android.net.Uri;import android.os.*;import android.speech.tts.TextToSpeech;import android.view.Gravity;import android.view.View;import android.widget.*;
import java.util.*;
public class MainActivity extends Activity implements TextToSpeech.OnInitListener{
 TextToSpeech tts;Handler h=new Handler(Looper.getMainLooper());SoundPool pool;MediaPlayer selva,musica;boolean somLigado=true;
 int sPistola,sEspingarda,sFuzil,sMetralhadora,sRecarga,sExplosao,sPasso,sAlerta,sAplausos,sDerrota,sItem,sDano,sApito,sDor,sMorte,sGrunhido,sChefe;
 int[] sRugido=new int[4];
 Random rnd=new Random();SharedPreferences pref;
 boolean jogando=false,pausado=false,escondido=false;
 int fase=1,vida=100,colete=0,kits=1,granadas=1,abates=0,restantes=0,paraNascer=0,tickCount=0;
 String[] armas={"Pistola","Espingarda","Fuzil","Metralhadora"};
 int[] dano={34,85,55,24};int[] penteMax={12,6,30,60};int[] somArma=new int[4];
 boolean[] temArma={true,false,false,false};int arma=0,pente=12,reserva=70;
 // espécies: nome, vida base, velocidade, dano da mordida, rugido(0-3)
 String[] especie={"Velociraptor","Tricerátopo","Pterodáctilo","Estegossauro","Anquilossauro","Tiranossauro"};
 int[] espVida={70,160,60,200,260,900};
 double[] espVel={4.2,2.2,4.8,1.8,1.5,2.4};
 int[] espDano={10,16,8,18,14,30};
 int[] espRugido={2,0,2,1,3,0};
 static class Dino{int dir,tipo;double dist;int hp;boolean chefe;
  Dino(int d,double di,int h,int t,boolean c){dir=d;dist=di;hp=h;tipo=t;chefe=c;}}
 ArrayList<Dino> dinos=new ArrayList<>();
 String itemChao=null;int itemDir=0;
 String[] lugares={"Floresta","Rio","Pântano","Caverna","Vulcão","Ninho","Planície","Desfiladeiro","Vale dos gigantes","Vale final"};
 TextView info;CenaView cena;LinearLayout raiz;
 public void onCreate(Bundle b){super.onCreate(b);pref=getSharedPreferences("dinossauro",0);
  tts=new TextToSpeech(this,this);
  pool=new SoundPool.Builder().setMaxStreams(14).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build()).build();
  sPistola=pool.load(this,R.raw.pistola,1);sEspingarda=pool.load(this,R.raw.espingarda,1);sFuzil=pool.load(this,R.raw.fuzil,1);sMetralhadora=pool.load(this,R.raw.metralhadora,1);
  somArma[0]=sPistola;somArma[1]=sEspingarda;somArma[2]=sFuzil;somArma[3]=sMetralhadora;
  sRecarga=pool.load(this,R.raw.recarga,1);sExplosao=pool.load(this,R.raw.explosao,1);sPasso=pool.load(this,R.raw.passo_pesado,1);sAlerta=pool.load(this,R.raw.alerta,1);
  sAplausos=pool.load(this,R.raw.aplausos,1);sDerrota=pool.load(this,R.raw.derrota,1);sItem=pool.load(this,R.raw.item,1);sDano=pool.load(this,R.raw.dano,1);sApito=pool.load(this,R.raw.apito,1);
  sDor=pool.load(this,R.raw.dor,1);sMorte=pool.load(this,R.raw.morte,1);sGrunhido=pool.load(this,R.raw.grunhido,1);sChefe=pool.load(this,R.raw.rugido_chefe,1);
  sRugido[0]=pool.load(this,R.raw.rugido1,1);sRugido[1]=pool.load(this,R.raw.rugido2,1);sRugido[2]=pool.load(this,R.raw.rugido3,1);sRugido[3]=pool.load(this,R.raw.rugido4,1);
  selva=MediaPlayer.create(this,R.raw.selva);if(selva!=null){selva.setLooping(true);selva.setVolume(0.30f,0.30f);}
  musica=MediaPlayer.create(this,R.raw.musica);if(musica!=null){musica.setLooping(true);musica.setVolume(0.16f,0.16f);}
  menu();}
 public void onInit(int s){if(s==TextToSpeech.SUCCESS){tts.setLanguage(new Locale("pt","BR"));tts.setSpeechRate(1.15f);
  falar("Bem-vindo ao Caçador de Dinossauros Acessível! Caça na selva, só pelo som. Escolha Jogar para entrar na floresta.");}}
 void falar(String t){if(tts!=null)tts.speak(t,TextToSpeech.QUEUE_FLUSH,null,"f");}
 void som(int id){pool.play(id,1,1,1,0,1);}
 void somPan(int id,int dir,double vol){float v=(float)Math.max(0.05,Math.min(1,vol));float l=dir<0?v:v*0.35f;float r=dir>0?v:v*0.35f;if(dir==0){l=v;r=v;}pool.play(id,l,r,1,0,1);}
 int somDoDino(Dino d){return d.chefe?sChefe:sRugido[espRugido[d.tipo]];}
 LinearLayout tela(String titulo){ScrollView sv=new ScrollView(this);raiz=new LinearLayout(this);raiz.setOrientation(LinearLayout.VERTICAL);raiz.setPadding(24,24,24,24);raiz.setBackgroundColor(Color.rgb(16,34,20));sv.addView(raiz);setContentView(sv);
  TextView t=new TextView(this);t.setText(titulo);t.setTextSize(30);t.setTextColor(Color.YELLOW);t.setGravity(Gravity.CENTER);raiz.addView(t);return raiz;}
 Button botao(LinearLayout l,String texto,View.OnClickListener c){Button b=new Button(this);b.setText(texto);b.setTextSize(21);b.setMinHeight(120);b.setContentDescription(texto);b.setOnClickListener(c);l.addView(b);return b;}
 TextView texto(LinearLayout l,String s){TextView t=new TextView(this);t.setText(s);t.setTextSize(20);t.setTextColor(Color.WHITE);l.addView(t);return t;}
 void pararFundo(){if(selva!=null&&selva.isPlaying())selva.pause();if(musica!=null&&musica.isPlaying())musica.pause();}
 void menu(){jogando=false;h.removeCallbacksAndMessages(null);pararFundo();LinearLayout l=tela("Caçador de Dinossauros Acessível");
  int desbloq=pref.getInt("fase",1);int trofeus=pref.getInt("trofeus",0);
  texto(l,"Caça aos dinossauros para pessoas cegas, só pelo som. Você está na fase "+desbloq+" de 10. Troféus: "+trofeus+".");
  botao(l,"Jogar",v->iniciarFase(desbloq));
  botao(l,"Fases",v->fases());
  botao(l,"Como jogar",v->comoJogar());
  botao(l,somLigado?"Desligar música e selva":"Ligar música e selva",v->{somLigado=!somLigado;if(!somLigado)pararFundo();menu();});
  botao(l,"Sobre o criador",v->criador());}
 void fases(){LinearLayout l=tela("Fases");int desbloq=pref.getInt("fase",1);
  for(int i=1;i<=10;i++){final int f=i;boolean liberada=i<=desbloq;
   botao(l,"Fase "+i+": "+lugares[i-1]+(liberada?"":", bloqueada"),v->{if(liberada)iniciarFase(f);else falar("Fase bloqueada. Vença a fase anterior.");});}
  botao(l,"Voltar",v->menu());}
 void comoJogar(){LinearLayout l=tela("Como jogar");
  texto(l,"Os dinossauros se aproximam pela esquerda, pelo centro e pela direita, rugindo e pisando pesado. Ouça no fone: o lado do rugido mostra a direção, e quanto mais alto, mais perto ele está.\n\nAperte Atirar à esquerda, Atirar no centro ou Atirar à direita. Mirar fala a espécie, a direção, a distância e a vida do dinossauro mais perto. Recarregue quando o pente acabar.\n\nCada espécie é diferente: o velociraptor é rápido e fraco, o pterodáctilo voa depressa, o tricerátopo e o estegossauro são fortes, o anquilossauro é blindado, e na fase final vem o tiranossauro chefe, gigante.\n\nQuando um dinossauro cai, ele pode deixar munição, kit médico, granada, colete e armas novas no chão. Aperte Pegar item. A granada atinge todos os dinossauros de uma direção.\n\nSe o dinossauro chegar perto demais, ele morde. Esconder atrás da pedra diminui o dano. Fugir afasta todos os dinossauros, mas eles voltam. Use o kit médico para recuperar a vida.\n\nVença derrubando todos os dinossauros da fase. Boa caçada!");
  botao(l,"Voltar",v->menu());}
 void criador(){LinearLayout l=tela("Sobre o criador");
  texto(l,"Caçador de Dinossauros Acessível, criado por Marciano dos Santos.\n\nNatural de Maceió, Alagoas. Pessoa com deficiência visual, pai de Beverly, Lucas e Eloá. Formado em Análise de Sistemas e em Serviço Social, pós-graduado em Docência da Educação e especialista em acessibilidade.\n\nJogos e aplicativos acessíveis para pessoas cegas jogarem só pelo som.");
  botao(l,"Falar com o criador no WhatsApp",v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://wa.me/5582996550478")));}catch(Exception e){falar("Não consegui abrir o WhatsApp.");}});
  botao(l,"Voltar",v->menu());}
 void iniciarFase(int f){fase=f;vida=100;colete=0;kits=1;granadas=1;abates=0;arma=0;pente=penteMax[0];reserva=70;
  temArma=new boolean[]{true,false,false,false};dinos.clear();itemChao=null;escondido=false;tickCount=0;
  restantes=4+f*2;paraNascer=restantes;jogando=true;pausado=false;
  LinearLayout l=tela("Fase "+f+": "+lugares[f-1]);
  cena=new CenaView(this);cena.setLayoutParams(new LinearLayout.LayoutParams(-1,520));
  cena.setContentDescription("Cena da selva. Você no centro embaixo, dinossauros se aproximando pela esquerda, centro e direita.");l.addView(cena);
  info=texto(l,"");atualizarInfo();
  LinearLayout linha=new LinearLayout(this);linha.setOrientation(LinearLayout.HORIZONTAL);l.addView(linha);
  botao(linha,"Atirar à esquerda",v->atirar(-1));botao(linha,"Atirar no centro",v->atirar(0));botao(linha,"Atirar à direita",v->atirar(1));
  botao(l,"Mirar: onde está o dinossauro",v->mirar());
  LinearLayout l2=new LinearLayout(this);l2.setOrientation(LinearLayout.HORIZONTAL);l.addView(l2);
  botao(l2,"Recarregar",v->recarregar());botao(l2,"Trocar de arma",v->trocarArma());
  LinearLayout l3=new LinearLayout(this);l3.setOrientation(LinearLayout.HORIZONTAL);l.addView(l3);
  botao(l3,"Jogar granada",v->granada());botao(l3,"Usar kit médico",v->kit());
  botao(l,"Pegar item do chão",v->pegarItem());
  LinearLayout l4=new LinearLayout(this);l4.setOrientation(LinearLayout.HORIZONTAL);l.addView(l4);
  botao(l4,"Fugir para longe",v->fugir());botao(l4,"Esconder atrás da pedra",v->esconder());
  botao(l,"Ouvir situação e inventário",v->situacao());
  LinearLayout l5=new LinearLayout(this);l5.setOrientation(LinearLayout.HORIZONTAL);l.addView(l5);
  botao(l5,"Pausar ou continuar",v->pausar());botao(l5,"Sair da partida",v->{jogando=false;pararFundo();menu();});
  if(somLigado){if(selva!=null&&!selva.isPlaying())selva.start();if(musica!=null&&!musica.isPlaying())musica.start();}
  som(sApito);
  falar("Você entrou no lugar: "+lugares[f-1]+". "+restantes+" dinossauros na área. Pistola na mão, "+pente+" balas no pente. Ouça os rugidos e atire na direção certa!");
  nascer();nascer();
  h.postDelayed(this::tick,900);}
 String dirNome(int d){return d<0?"à esquerda":d>0?"à direita":"no centro";}
 void nascer(){if(paraNascer<=0)return;paraNascer--;
  boolean chefe=(fase==10&&paraNascer==0);
  int tipo;if(chefe)tipo=5;
  else{int maxTipo=Math.min(5,1+fase/2);tipo=rnd.nextInt(maxTipo);}
  int dir=rnd.nextInt(3)-1;double dist=75+rnd.nextInt(40);
  int hp=espVida[tipo]+fase*8+rnd.nextInt(30);
  Dino d=new Dino(dir,dist,hp,tipo,chefe);dinos.add(d);
  somPan(somDoDino(d),dir,0.55);
  if(chefe)falar("Cuidado! O tiranossauro chefe apareceu "+dirNome(dir)+"! Rugido gigante!");}
 void atualizarInfo(){if(info!=null)info.setText("Vida "+vida+" | Colete "+colete+" | "+armas[arma]+" "+pente+"/"+reserva+" | Granadas "+granadas+" | Kits "+kits+" | Dinossauros "+restantes+" | Abates "+abates);
  if(cena!=null){cena.invalidate();cena.setContentDescription("Cena da selva. Vida "+vida+". "+restantes+" dinossauros restantes. "+dinos.size()+" se aproximando agora.");}}
 void tick(){if(!jogando||pausado)return;tickCount++;
  for(Dino d:new ArrayList<>(dinos)){
   d.dist-=espVel[d.tipo]*(0.8+fase*0.05)+rnd.nextDouble();
   double vol=Math.max(0.08,1.0-d.dist/120.0);
   if(tickCount%2==0)somPan(sPasso,d.dir,vol);
   if(rnd.nextDouble()<0.10)somPan(somDoDino(d),d.dir,vol);
   else if(rnd.nextDouble()<0.08)somPan(sGrunhido,d.dir,vol*0.8);
   if(d.dist<=14){ // mordida
    somPan(somDoDino(d),d.dir,1);
    int danoM=espDano[d.tipo]+rnd.nextInt(8);if(escondido)danoM/=2;
    if(colete>0){int absorve=Math.min(colete,danoM/2);colete-=absorve;danoM-=absorve;}
    vida-=danoM;som(sDano);
    falar("O "+especie[d.tipo]+" mordeu você "+dirNome(d.dir)+"! Vida "+Math.max(0,vida)+".");
    d.dist=34+rnd.nextInt(18);
    if(vida<=0){derrota("O "+especie[d.tipo]+" derrubou você.");return;}}}
  if(dinos.size()<3&&paraNascer>0&&rnd.nextDouble()<0.5){nascer();
   Dino d=dinos.get(dinos.size()-1);
   if(!d.chefe)falar(especie[d.tipo]+" se aproximando "+dirNome(d.dir)+".");}
  atualizarInfo();h.postDelayed(this::tick,900);}
 void atirar(int dir){if(!jogando||pausado)return;
  if(pente<=0){falar("Sem balas no pente! Recarregue!");som(sApito);return;}
  pente--;somPan(somArma[arma],dir,1);
  Dino alvo=null;for(Dino d:dinos)if(d.dir==dir&&(alvo==null||d.dist<alvo.dist))alvo=d;
  if(alvo==null){falar("Tiro no vazio "+dirNome(dir)+". "+pente+" balas.");atualizarInfo();return;}
  double chance=0.93-alvo.dist/230.0;if(escondido)chance+=0.05;
  if(rnd.nextDouble()<chance){int dm=dano[arma];if(alvo.tipo==4)dm=(int)(dm*0.7);
   alvo.hp-=dm;
   if(alvo.hp<=0)derrubar(alvo);
   else{somPan(sDor,dir,0.9);falar("Acertou o "+especie[alvo.tipo]+" "+dirNome(dir)+"! Ele rugiu de dor, a "+(int)alvo.dist+" metros.");}
  }else falar("Errou! O "+especie[alvo.tipo]+" está "+dirNome(dir)+", a "+(int)alvo.dist+" metros.");
  atualizarInfo();}
 void derrubar(Dino d){dinos.remove(d);restantes--;abates++;somPan(sMorte,d.dir,1);
  String msg=(d.chefe?"Você derrubou o tiranossauro chefe! ":"Derrubou o "+especie[d.tipo]+"! ")+"Restam "+restantes+" dinossauros.";
  double r=rnd.nextDouble();
  if(r<0.30){itemChao="munição";itemDir=d.dir;msg+=" Caiu munição no chão "+dirNome(d.dir)+". Aperte Pegar item.";}
  else if(r<0.45){itemChao="kit médico";itemDir=d.dir;msg+=" Caiu um kit médico "+dirNome(d.dir)+".";}
  else if(r<0.58){itemChao="granada";itemDir=d.dir;msg+=" Caiu uma granada "+dirNome(d.dir)+".";}
  else if(r<0.70){itemChao="colete";itemDir=d.dir;msg+=" Caiu um colete "+dirNome(d.dir)+".";}
  else if(r<0.88){int nova=-1;for(int i=1;i<4;i++)if(!temArma[i]){nova=i;break;}
   if(nova>0){itemChao=armas[nova];itemDir=d.dir;msg+=" Caiu uma "+armas[nova]+" no chão "+dirNome(d.dir)+"! Pegue para trocar de arma.";}}
  falar(msg);
  if(restantes<=0){vitoria();return;}
  if(paraNascer>0)nascer();atualizarInfo();}
 void mirar(){if(dinos.isEmpty()){falar("Nenhum dinossauro por perto agora. Restam "+restantes+" na área.");return;}
  Dino perto=null;for(Dino d:dinos)if(perto==null||d.dist<perto.dist)perto=d;
  somPan(somDoDino(perto),perto.dir,1);
  falar("Dinossauro mais perto: "+especie[perto.tipo]+(perto.chefe?", o chefe":"")+", "+dirNome(perto.dir)+", a "+(int)perto.dist+" metros. Vida dele: "+Math.max(0,perto.hp)+".");}
 void recarregar(){if(pente>=penteMax[arma]){falar("Pente já está cheio.");return;}
  if(reserva<=0){falar("Sem munição de reserva! Pegue munição dos dinossauros derrubados.");return;}
  int falta=penteMax[arma]-pente;int usa=Math.min(falta,reserva);pente+=usa;reserva-=usa;som(sRecarga);
  falar(armas[arma]+" recarregada. "+pente+" balas no pente, "+reserva+" de reserva.");atualizarInfo();}
 void trocarArma(){int prox=arma;for(int i=1;i<=4;i++){int c=(arma+i)%4;if(temArma[c]){prox=c;break;}}
  if(prox==arma){falar("Você só tem a "+armas[arma]+" por enquanto. Derrube dinossauros para achar armas novas.");return;}
  arma=prox;pente=Math.min(penteMax[arma],Math.max(pente,6));som(sRecarga);
  falar("Arma na mão: "+armas[arma]+". Dano "+dano[arma]+", pente de "+penteMax[arma]+" balas.");atualizarInfo();}
 void granada(){if(granadas<=0){falar("Sem granadas! Pegue dos dinossauros derrubados.");return;}
  if(dinos.isEmpty()){falar("Nenhum dinossauro por perto para a granada.");return;}
  Dino perto=null;for(Dino d:dinos)if(perto==null||d.dist<perto.dist)perto=d;
  granadas--;somPan(sExplosao,perto.dir,1);
  ArrayList<Dino> atingidos=new ArrayList<>();for(Dino d:dinos)if(d.dir==perto.dir)atingidos.add(d);
  falar("Granada "+dirNome(perto.dir)+"! Explosão!");
  for(Dino d:atingidos){d.hp-=140;if(d.hp<=0&&restantes>0)derrubar(d);}
  atualizarInfo();}
 void kit(){if(kits<=0){falar("Sem kit médico!");return;}if(vida>=100){falar("Vida cheia.");return;}
  kits--;vida=Math.min(100,vida+50);som(sItem);falar("Kit médico usado. Vida "+vida+". Kits restantes: "+kits+".");atualizarInfo();}
 void pegarItem(){if(itemChao==null){falar("Nada no chão para pegar agora.");return;}
  som(sItem);String it=itemChao;itemChao=null;
  if(it.equals("munição")){reserva+=45;falar("Pegou munição! Reserva agora "+reserva+" balas.");}
  else if(it.equals("kit médico")){kits++;falar("Pegou kit médico! Você tem "+kits+".");}
  else if(it.equals("granada")){granadas++;falar("Pegou granada! Você tem "+granadas+".");}
  else if(it.equals("colete")){colete=60;falar("Pegou colete! Proteção "+colete+".");}
  else{for(int i=1;i<4;i++)if(armas[i].equals(it)){temArma[i]=true;arma=i;pente=penteMax[i];reserva+=30;}}
   falar("Pegou a "+it+"! Já está na sua mão, pente cheio.");
  atualizarInfo();}
 void fugir(){for(Dino d:dinos)d.dist=Math.min(115,d.dist+35);som(sPasso);
  falar("Você fugiu para longe! Os dinossauros ficaram para trás, mas eles voltam.");atualizarInfo();}
 void esconder(){escondido=!escondido;
  falar(escondido?"Escondido atrás da pedra. A mordida dói menos e a mira melhora.":"Você saiu de trás da pedra, pronto para correr e atirar.");}
 void situacao(){falar("Fase "+fase+", "+lugares[fase-1]+". Vida "+vida+". Colete "+colete+". Arma "+armas[arma]+", "+pente+" balas no pente e "+reserva+" de reserva. Granadas "+granadas+". Kits médicos "+kits+". Dinossauros restantes "+restantes+". Abates "+abates+"."+(itemChao!=null?" Tem "+itemChao+" no chão "+dirNome(itemDir)+".":""));}
 void pausar(){pausado=!pausado;if(pausado){h.removeCallbacksAndMessages(null);falar("Jogo pausado.");}
  else{falar("Continuando a caçada!");h.postDelayed(this::tick,900);}}
 void vitoria(){jogando=false;h.removeCallbacksAndMessages(null);som(sAplausos);pararFundo();
  int desbloq=pref.getInt("fase",1);boolean campeao=fase>=10;
  if(fase>=desbloq&&fase<10)pref.edit().putInt("fase",fase+1).apply();
  if(campeao)pref.edit().putInt("trofeus",pref.getInt("trofeus",0)+1).apply();
  LinearLayout l=tela(campeao?"CAMPEÃO DOS DINOSSAUROS!":"Vitória na fase "+fase+"!");
  texto(l,"Você derrubou todos os dinossauros! Abates: "+abates+". Vida restante: "+vida+"."+(campeao?" Você derrubou o tiranossauro chefe e levantou o troféu!":" Próxima fase liberada."));
  falar(campeao?"CAMPEÃO! Você derrubou o tiranossauro chefe e levantou o troféu do Caçador de Dinossauros!":"Vitória! Você derrubou todos os dinossauros da fase "+fase+"!");
  if(!campeao)botao(l,"Próxima fase",v->iniciarFase(fase+1));
  botao(l,"Jogar de novo esta fase",v->iniciarFase(fase));
  botao(l,"Voltar ao menu",v->menu());}
 void derrota(String causa){jogando=false;h.removeCallbacksAndMessages(null);som(sDerrota);pararFundo();
  LinearLayout l=tela("Você caiu na fase "+fase);
  texto(l,causa+" Abates: "+abates+". Dinossauros restantes: "+restantes+". Não desista, caçador!");
  falar("Você caiu. "+causa+" Abates: "+abates+". Tente de novo!");
  botao(l,"Tentar de novo",v->iniciarFase(fase));
  botao(l,"Voltar ao menu",v->menu());}
 protected void onPause(){super.onPause();pararFundo();}
 class CenaView extends View{Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);CenaView(Context c){super(c);}
  protected void onDraw(Canvas cv){int w=getWidth(),ht=getHeight();
   p.setColor(Color.rgb(120,190,220));cv.drawRect(0,0,w,ht*0.42f,p);
   p.setColor(Color.rgb(46,110,52));cv.drawRect(0,ht*0.42f,w,ht,p);
   // árvores
   p.setColor(Color.rgb(90,60,30));
   for(int i=0;i<5;i++){float x=w*(0.08f+i*0.21f);cv.drawRect(x-10,ht*0.30f,x+10,ht*0.52f,p);}
   p.setColor(Color.rgb(30,90,40));
   for(int i=0;i<5;i++){float x=w*(0.08f+i*0.21f);cv.drawCircle(x,ht*0.26f,52,p);}
   // dinossauros
   for(Dino d:dinos){float x=w/2f+d.dir*w*0.32f;float y=ht*0.42f+(float)(1-d.dist/120.0)*ht*0.32f;
    float s=(d.chefe?70:44)+(float)(1-d.dist/120.0)*(d.chefe?90:56);
    p.setColor(d.chefe?Color.rgb(160,30,30):Color.rgb(70,130,60));
    // corpo, pescoço, cabeça, cauda, pernas
    cv.drawOval(x-s*1.2f,y-s*0.7f,x+s*0.8f,y+s*0.3f,p);
    cv.drawRect(x+s*0.5f,y-s*1.5f,x+s*0.95f,y-s*0.4f,p);
    cv.drawOval(x+s*0.55f,y-s*1.85f,x+s*1.45f,y-s*1.25f,p);
    Path cauda=new Path();cauda.moveTo(x-s*1.1f,y-s*0.5f);cauda.lineTo(x-s*2.1f,y-s*0.9f);cauda.lineTo(x-s*1.1f,y);cauda.close();cv.drawPath(cauda,p);
    cv.drawRect(x-s*0.7f,y+s*0.2f,x-s*0.35f,y+s*1.0f,p);
    cv.drawRect(x+s*0.25f,y+s*0.2f,x+s*0.6f,y+s*1.0f,p);
    // olho e dentes
    p.setColor(Color.WHITE);cv.drawCircle(x+s*1.05f,y-s*1.62f,s*0.12f,p);
    p.setColor(Color.BLACK);cv.drawCircle(x+s*1.08f,y-s*1.62f,s*0.06f,p);
    p.setColor(Color.WHITE);p.setTextSize(30);p.setTextAlign(Paint.Align.CENTER);
    cv.drawText(especie[d.tipo],x,y+s*1.0f+36,p);}
   // jogador
   float px=w/2f,py=ht*0.88f;p.setColor(Color.YELLOW);cv.drawCircle(px,py-70,34,p);cv.drawRect(px-38,py-36,px+38,py+40,p);
   p.setColor(Color.BLACK);p.setStrokeWidth(12);cv.drawLine(px+20,py-10,px+110,py-50,p);
   p.setTextSize(34);p.setTextAlign(Paint.Align.CENTER);cv.drawText("VOCÊ",px,py+82,p);
   // barra de vida
   p.setColor(Color.DKGRAY);cv.drawRect(20,16,w-20,52,p);p.setColor(vida>30?Color.GREEN:Color.RED);cv.drawRect(20,16,20+(w-40)*Math.max(0,vida)/100f,52,p);
   p.setColor(Color.WHITE);p.setTextSize(30);cv.drawText("Vida "+Math.max(0,vida),w/2f,44,p);}}
}
