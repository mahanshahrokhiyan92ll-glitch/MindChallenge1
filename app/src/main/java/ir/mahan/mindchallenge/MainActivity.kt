package ir.mahan.mindchallenge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import kotlin.random.Random

private const val N=1
private const val E=2
private const val S=4
private const val W=8
private fun turn(mask:Int):Int = ((mask shl 1) and 15) or ((mask shr 3) and 1)
private data class Cell(val target:Int,val rotation:Int,val route:Boolean)
private data class Level(val cells:List<Cell>,val par:Int)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);window.statusBarColor=android.graphics.Color.rgb(8,14,31);window.navigationBarColor=android.graphics.Color.rgb(8,14,31);setContent{CircuitApp()}}
}

private fun makeLevel(level:Int):Level{
 val rnd=Random(level*917+41)
 val route=mutableMapOf<Int,Int>()
 route[0]=E
 for(c in 1..3) route[c]=E or W
 route[4]=S or W
 for(r in 1..3) route[r*5+4]=N or S
 route[24]=N
 val cells=(0 until 25).map{idx->
  val target=route[idx] ?: listOf(N or S,E or W,N or E,E or S,S or W,W or N).random(rnd)
  Cell(target,rnd.nextInt(4),route.containsKey(idx))
 }
 return Level(cells, (level%5)+5)
}
private fun solved(cells:List<Cell>):Boolean{
 val masks=cells.map{c->var m=c.target;repeat(c.rotation){m=turn(m)};m}
 val seen=mutableSetOf(0);val queue=ArrayDeque<Int>();queue.add(0)
 while(queue.isNotEmpty()){
  val i=queue.removeFirst();if(i==24)return true
  val r=i/5;val c=i%5;val m=masks[i]
  val neighbors=listOf(Triple(N,r-1,c),Triple(E,r,c+1),Triple(S,r+1,c),Triple(W,r,c-1))
  for((bit,nr,nc) in neighbors){
   if(m and bit==0||nr !in 0..4||nc !in 0..4)continue
   val j=nr*5+nc;val opposite=when(bit){N->S;E->W;S->N;else->E}
   if(masks[j] and opposite!=0&&seen.add(j))queue.add(j)
  }
 }
 return false
}
@Composable fun CircuitApp(){
 val context= LocalContext.current
 val prefs= remember{context.getSharedPreferences("madar_progress",0)}
 var unlocked by remember{mutableIntStateOf(prefs.getInt("unlocked",1))}
 var coins by remember{mutableIntStateOf(prefs.getInt("coins",80))}
 var totalStars by remember{mutableIntStateOf(prefs.getInt("stars",0))}
 var best by remember{mutableIntStateOf(prefs.getInt("best",0))}
 var level by remember{mutableIntStateOf(1)}
 var page by remember{mutableStateOf("home")}
 var cells by remember{mutableStateOf(makeLevel(1).cells)}
 var moves by remember{mutableIntStateOf(0)}
 var hintCount by remember{mutableIntStateOf(0)}
 var muted by remember{mutableStateOf(false)}
 var justWon by remember{mutableStateOf(false)}
 val haptic=LocalHapticFeedback.current
 val bg=Color(0xFF080E1F);val panel=Color(0xFF121D35);val cyan=Color(0xFF36E0D0);val blue=Color(0xFF638BFF);val gold=Color(0xFFFFC857)
 fun save(){prefs.edit().putInt("unlocked",unlocked).putInt("coins",coins).putInt("stars",totalStars).putInt("best",best).apply()}
 fun start(l:Int){level=l;cells=makeLevel(l).cells;moves=0;hintCount=0;justWon=false;page="game"}
 fun rotate(i:Int){if(page!="game"||justWon)return;cells=cells.toMutableList().also{val x=it[i];it[i]=x.copy(rotation=(x.rotation+1)%4)};moves++;haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove);if(solved(cells)){justWon=true;val stars=if(moves<=makeLevel(level).par+2)3 else if(moves<=makeLevel(level).par+7)2 else 1;totalStars+=stars;coins+=15+stars*5;if(level>=unlocked)unlocked=(level+1).coerceAtMost(100);best=maxOf(best,moves);save();page="result"}}
 BackHandler(page!="home"){page="home"}
 MaterialTheme(colorScheme=darkColorScheme(primary=cyan,secondary=blue,background=bg,surface=panel)){
  CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl){
   Box(Modifier.fillMaxSize().background(bg)){
    Column(Modifier.fillMaxSize().padding(horizontal=18.dp, vertical=14.dp)){
     Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
      Column(Modifier.weight(1f)){Text("مــدار",fontSize=30.sp,fontWeight=FontWeight.Black,color=Color.White);Text("شبکه را روشن کن",fontSize=12.sp,color=Color(0xFF8FA2C5))}
      Surface(color=panel,shape=RoundedCornerShape(15.dp)){Row(Modifier.padding(horizontal=13.dp,vertical=9.dp),verticalAlignment=Alignment.CenterVertically){Text("◈",color=gold,fontSize=18.sp);Spacer(Modifier.width(5.dp));Text("$coins",color=Color.White,fontWeight=FontWeight.Bold)}}
     }
     Spacer(Modifier.height(18.dp))
     when(page){
      "home"->{
       Surface(color=panel,shape=RoundedCornerShape(25.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(19.dp)){
         Text("انرژی را به مقصد برسان!",fontSize=20.sp,fontWeight=FontWeight.Bold,color=Color.White)
         Spacer(Modifier.height(6.dp));Text("قطعه‌ها را لمس کن تا بچرخند. مسیر پیوسته‌ای از مبدأ تا مقصد بساز.",fontSize=13.sp,color=Color(0xFF9FB0D0),lineHeight=20.sp)
         Spacer(Modifier.height(16.dp));Row(verticalAlignment=Alignment.CenterVertically){Text("مرحله $unlocked",color=cyan,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("★ $totalStars",color=gold,fontWeight=FontWeight.Bold)}
         Spacer(Modifier.height(8.dp));Button(onClick={start(unlocked)},modifier=Modifier.fillMaxWidth(),shape=RoundedCornerShape(15.dp)){Text("ادامه بازی  ←",fontWeight=FontWeight.Bold)}
        }
       }
       Spacer(Modifier.height(20.dp))
       Row(verticalAlignment=Alignment.CenterVertically){Text("انتخاب مرحله",fontSize=19.sp,color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("۱۰۰ مرحله",fontSize=12.sp,color=Color(0xFF8FA2C5))}
       Spacer(Modifier.height(10.dp))
       LazyVerticalGrid(columns=GridCells.Fixed(5),verticalArrangement=Arrangement.spacedBy(9.dp),horizontalArrangement=Arrangement.spacedBy(9.dp),modifier=Modifier.weight(1f)){
        items((1..100).toList()){n->val open=n<=unlocked
         Surface(color=if(open)Color(0xFF172944) else Color(0xFF101727),shape=RoundedCornerShape(13.dp),modifier=Modifier.aspectRatio(1f).clickable(enabled=open){start(n)}){
          Box(contentAlignment=Alignment.Center){Text(if(open)"$n" else "🔒",color=if(open)cyan else Color(0xFF53617B),fontWeight=FontWeight.Bold,fontSize=if(n<10)18.sp else 15.sp)}
         }
        }
       }
       Spacer(Modifier.height(8.dp));Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("رکورد: $best حرکت",color=Color(0xFF8FA2C5),fontSize=12.sp);Text("★ $totalStars ستاره",color=gold,fontSize=12.sp)}
      }
      "game"->{
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("مرحله $level",fontSize=22.sp,color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("حرکت: $moves",color=cyan,fontWeight=FontWeight.Bold)}
       Spacer(Modifier.height(6.dp));Text("هر قطعه را لمس کن تا ۹۰ درجه بچرخد.",fontSize=12.sp,color=Color(0xFF8FA2C5))
       Spacer(Modifier.height(12.dp))
       Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("● مبدأ",color=cyan,fontSize=12.sp);Text("◎ مقصد",color=gold,fontSize=12.sp)}
       Spacer(Modifier.height(10.dp))
       Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(6.dp)){
        for(r in 0..4){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
         for(c in 0..4){val i=r*5+c;val cell=cells[i]
          Surface(color=if(cell.route)Color(0xFF172B43) else Color(0xFF101A2D),shape=RoundedCornerShape(10.dp),modifier=Modifier.weight(1f).aspectRatio(1f).border(1.dp,if(i==0)cyan.copy(alpha=.8f) else Color(0xFF243550),RoundedCornerShape(10.dp)).clickable{rotate(i)}){
           Box(contentAlignment=Alignment.Center){TileGraphic(cell,cyan,gold);if(i==0)Text("●",fontSize=10.sp,color=Color.White);if(i==24)Text("◎",fontSize=10.sp,color=gold)}
          }
         }
        }}
       }
       Spacer(Modifier.height(14.dp))
       Surface(color=panel,shape=RoundedCornerShape(16.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(13.dp)){
         Row(verticalAlignment=Alignment.CenterVertically){Text("راهنما",color=Color.White,fontWeight=FontWeight.Bold);Spacer(Modifier.weight(1f));Text("۱۵ سکه",color=gold,fontSize=12.sp)}
         Text("یک قطعه از مسیر اصلی را به جهت درست می‌چرخاند.",fontSize=11.sp,color=Color(0xFF8FA2C5))
         Spacer(Modifier.height(8.dp));Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
          Button(onClick={if(coins>=15){val idx=cells.indices.firstOrNull{cells[it].route&&cells[it].rotation!=0};if(idx!=null){coins-=15;val copy=cells.toMutableList();copy[idx]=copy[idx].copy(rotation=0);cells=copy;hintCount++;moves++;save();if(solved(cells)){justWon=true;totalStars++;coins+=20;unlocked=maxOf(unlocked,(level+1).coerceAtMost(100));save();page="result"}}}},enabled=coins>=15,modifier=Modifier.weight(1f),shape=RoundedCornerShape(12.dp)){Text("استفاده از راهنما")}
          OutlinedButton(onClick={start(level)},modifier=Modifier.weight(1f),shape=RoundedCornerShape(12.dp)){Text("شروع دوباره")}
         }
        }
       }
       Spacer(Modifier.weight(1f));Text("اتصال درست قطعه‌ها، مسیر انرژی را کامل می‌کند.",modifier=Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=Color(0xFF667A9C),fontSize=11.sp)
      }
      "result"->{
       Spacer(Modifier.height(40.dp));Surface(color=panel,shape=RoundedCornerShape(26.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(24.dp),horizontalAlignment=Alignment.CenterHorizontally){
         Text("مدار کامل شد!",fontSize=27.sp,fontWeight=FontWeight.Black,color=Color.White)
         Spacer(Modifier.height(12.dp));Text("✦  ✦  ✦",fontSize=34.sp,color=gold)
         Text("مرحله $level با $moves حرکت",color=cyan,fontSize=16.sp,fontWeight=FontWeight.Bold)
         Spacer(Modifier.height(10.dp));Text("+25 سکه",color=gold,fontSize=18.sp,fontWeight=FontWeight.Bold)
         Spacer(Modifier.height(20.dp));Button(onClick={if(level<100)start((level+1).coerceAtMost(unlocked))else page="home"},modifier=Modifier.fillMaxWidth()){Text("مرحله بعد")}
         OutlinedButton(onClick={page="home"},modifier=Modifier.fillMaxWidth()){Text("بازگشت به خانه")}
        }
       }
      }
     }
    }
   }
  }
 }
}
@Composable private fun TileGraphic(cell:Cell,cyan:Color,gold:Color){
 val mask=remember(cell.target,cell.rotation){var m=cell.target;repeat(cell.rotation){m=turn(m)};m}
 Canvas(Modifier.fillMaxSize().padding(8.dp)){
  val center=Offset(size.width/2,size.height/2);val radius=size.minDimension*.34f
  val color=if(cell.route)cyan else Color(0xFF536987)
  drawCircle(color.copy(alpha=.22f),radius*.55f,center)
  val dirs=listOf(N to Offset(center.x,center.y-radius),E to Offset(center.x+radius,center.y),S to Offset(center.x,center.y+radius),W to Offset(center.x-radius,center.y))
  dirs.forEach{(bit,end)->if(mask and bit!=0)drawLine(color,center,end,strokeWidth=size.minDimension*.105f,cap=StrokeCap.Round)}
  drawCircle(if(cell.route)Color.White else Color(0xFF9BAAC2),size.minDimension*.065f,center)
 }
}
