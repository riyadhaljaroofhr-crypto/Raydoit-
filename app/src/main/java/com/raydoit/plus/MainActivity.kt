package com.raydoit.plus
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.delay
import org.json.JSONObject
import org.json.JSONArray

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{RaydoitApp()}}
}
@Composable fun RaydoitApp(){
 val prefs=LocalContext.current.getSharedPreferences("training",0)
 var db by remember { mutableStateOf(JSONObject(prefs.getString("data","{}") ?: "{}")) }
 fun save(block:(JSONObject)->Unit){val next=JSONObject(db.toString());block(next);prefs.edit().putString("data",next.toString()).apply();db=next}
 var page by remember { mutableStateOf("Home") }
 var level by remember { mutableIntStateOf(db.optInt("level",1)) }
 var split by remember { mutableIntStateOf(db.optInt("split",0)) }
 var selected by remember { mutableStateOf<Exercise?>(null) }
 var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
 LaunchedEffect(Unit){while(true){now=System.currentTimeMillis();delay(500)}}
 val active=db.optBoolean("active")
 val logs=db.optJSONObject("logs") ?: JSONObject()
 val history=db.optJSONArray("history") ?: JSONArray()
 val plan=splits[split].exercises.take(splits[split].counts[level])
 fun elapsed(key:String):Long=db.optLong(key+"Total")+(if(db.optLong(key)>0)(now-db.optLong(key)).coerceAtLeast(0) else 0)
 fun toggle(key:String){val total=elapsed(key);save{if(it.optLong(key)>0){it.put(key+"Total",total);it.put(key,0)}else it.put(key,System.currentTimeMillis())}}
 fun time(ms:Long)=String.format(java.util.Locale.US,"%02d:%02d",ms/60000,ms/1000%60)
 fun volume(o:JSONObject):Double {var v=0.0;for(k in o.keys()){val a=o.optJSONArray(k)?:continue;for(i in 0 until a.length()){val s=a.optJSONObject(i)?:continue;if(s.optBoolean("done"))v+=s.optDouble("kg",0.0)*s.optInt("reps")}};return v}
 val accent=Color(0xFF8DDCFF)
 MaterialTheme(colorScheme=darkColorScheme(primary=accent,onPrimary=Color(0xFF092330),background=Color(0xFF101522),surface=Color(0xFF1C2637),surfaceVariant=Color(0xFF263449))){
 Scaffold(bottomBar={NavigationBar{listOf("Home","Workout","History","Progress","Settings").forEachIndexed{i,p->NavigationBarItem(selected=page==p,onClick={selected=null;page=p},icon={Text(listOf("⌂","◈","▤","↗","⚙")[i])},label={Text(p)})}}}){padding->
 Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 Text("RAYDOIT / PLUS",color=accent,fontWeight=FontWeight.Bold)
 when(page){
 "Home"->{Text("Make today count.",style=MaterialTheme.typography.headlineLarge);Panel{Text(if(active)"SESSION IN PROGRESS" else "YOUR NEXT SESSION",color=accent);Text(if(active)splits[split].name else "Ready to train?",style=MaterialTheme.typography.headlineMedium);Button(onClick={page="Workout"}){Text(if(active)"Resume workout" else "Start training")}};Panel{Text("Training overview");Text("${history.length()} sessions",style=MaterialTheme.typography.headlineMedium)}}
 "Workout"->{
 if(!active){Text("Build your session",style=MaterialTheme.typography.headlineLarge);Text("01 / Energy");levels.forEachIndexed{i,l->FilterChip(selected=level==i,onClick={level=i},label={Text(l)})};Text("02 / Training split");splits.forEachIndexed{i,s->OutlinedButton(onClick={split=i},modifier=Modifier.fillMaxWidth()){Text((if(split==i)"✓  " else "")+s.name+" · "+s.counts[level])}};Text("03 / Preview");plan.forEach{Text(it.name+" · "+it.primary)};Button(onClick={save{it.put("active",true);it.put("split",split);it.put("level",level);it.put("work",System.currentTimeMillis());it.put("logs",JSONObject())}}){Text("Begin session")}}
 else if(selected!=null){val ex=selected!!;TextButton(onClick={selected=null}){Text("← Workout")};Text(ex.name,style=MaterialTheme.typography.headlineLarge);Panel{Text("PRIMARY / "+ex.primary,color=accent);Text("SECONDARY / "+ex.secondary)};val a=logs.optJSONArray(ex.name)?:JSONArray();val weights=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optString("kg")?:""})};val reps=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optString("reps")?:"10"})};val done=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optBoolean("done")?:false})};var note by remember(ex.name){mutableStateOf(db.optJSONObject("notes")?.optString(ex.name)?:"")};var error by remember{mutableStateOf("")};Panel{Text("SET / KG / REPS");repeat(3){i->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Text("${i+1}");OutlinedTextField(weights[i],{weights[i]=it},Modifier.weight(1f),label={Text("kg")},singleLine=true);OutlinedTextField(reps[i],{reps[i]=it},Modifier.weight(1f),label={Text("reps")},singleLine=true);Checkbox(done[i],{done[i]=it})}}};Panel{Text("REST  "+time((db.optLong("rest")-now).coerceAtLeast(0)));Row{listOf(60,90,150).forEach{s->TextButton(onClick={save{it.put("rest",System.currentTimeMillis()+s*1000L)}}){Text("${s}s")}}}};OutlinedTextField(note,{note=it},label={Text("Training note")});Text(error);Button(onClick={if((0..2).any{done[it]&&((weights[it].toDoubleOrNull()?.let{v->v.isFinite()&&v>=0}!=true)||(reps[it].toIntOrNull()?:0)<1)})error="Enter valid weight and reps" else {save{d->val l=d.optJSONObject("logs")?:JSONObject();val rows=JSONArray();repeat(3){i->rows.put(JSONObject().put("kg",weights[i].toDoubleOrNull()?.takeIf{it.isFinite()}?:0).put("reps",reps[i].toIntOrNull()?:0).put("done",done[i]))};l.put(ex.name,rows);d.put("logs",l);val n=d.optJSONObject("notes")?:JSONObject();n.put(ex.name,note);d.put("notes",n)};selected=null}}){Text("Save exercise")}}
 else{Text(splits[split].name,style=MaterialTheme.typography.headlineLarge);Panel{Text("WORKOUT TIMER",color=accent);Text(time(elapsed("work")),style=MaterialTheme.typography.displayMedium);Button(onClick={toggle("work")}){Text(if(db.optLong("work")>0)"Pause" else "Resume")}};plan.forEach{ex->Panel{Text(ex.name,style=MaterialTheme.typography.titleLarge);Text(ex.primary,color=accent);Text(ex.secondary);Button(onClick={selected=ex}){Text(if(logs.has(ex.name))"Edit sets" else "Log sets")}}};Panel{Text("Cardio · "+time(elapsed("cardio")));OutlinedButton(onClick={toggle("cardio")}){Text("Start / pause cardio")}};Button(onClick={val w=elapsed("work");val c=elapsed("cardio");save{d->val h=d.optJSONArray("history")?:JSONArray();h.put(JSONObject().put("split",splits[split].name).put("date",System.currentTimeMillis()).put("volume",volume(logs)).put("work",w).put("cardio",c).put("logs",logs).put("notes",d.optJSONObject("notes")?:JSONObject()));d.put("history",h);d.put("active",false);listOf("work","workTotal","cardio","cardioTotal","rest","logs","notes").forEach{d.remove(it)}};page="History"}){Text("Finish workout")}}
 }
 "History"->{Text("Your training story",style=MaterialTheme.typography.headlineLarge);for(i in history.length()-1 downTo 0){val h=history.optJSONObject(i)?:continue;Panel{Text(h.optString("split"),style=MaterialTheme.typography.titleLarge);Text(java.text.DateFormat.getDateInstance().format(java.util.Date(h.optLong("date"))));Text("${h.optDouble("volume")} kg · "+time(h.optLong("work")));Text("Cardio "+time(h.optLong("cardio")))}}}
 "Progress"->{Text("Performance",style=MaterialTheme.typography.headlineLarge);Panel{Text("Total training volume");Text((0 until history.length()).sumOf{history.optJSONObject(it)?.optDouble("volume",0.0)?:0.0}.toString()+" kg",style=MaterialTheme.typography.headlineLarge)}}
 else->{Text("Settings",style=MaterialTheme.typography.headlineLarge);Text("Raydoit+ · Local storage")}
 }
 }
 }
 }
}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit){Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}
