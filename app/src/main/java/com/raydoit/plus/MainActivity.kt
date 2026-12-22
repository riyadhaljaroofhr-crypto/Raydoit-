package com.raydoit.plus
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.animation.Crossfade
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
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
 val context=LocalContext.current
 val prefs=context.getSharedPreferences("training",0)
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
 val originalPlan=splits[split].exercises.take(splits[split].counts[level])
 val catalog=splits.flatMap{it.exercises}.distinctBy{it.name}
 val plan=originalPlan.map{ex->catalog.firstOrNull{it.name==db.optJSONObject("swaps")?.optString(ex.name)}?:ex}
 var energyMenu by remember{mutableStateOf(false)}
 var swapTarget by remember{mutableStateOf<Exercise?>(null)}
 fun previous(name:String):JSONArray?{for(i in history.length()-1 downTo 0){val rows=history.optJSONObject(i)?.optJSONObject("logs")?.optJSONArray(name);if(rows!=null)return rows};return null}
 var confirmFinish by remember{mutableStateOf(false)}
 fun elapsed(key:String):Long=db.optLong(key+"Total")+(if(db.optLong(key)>0)(now-db.optLong(key)).coerceAtLeast(0) else 0)
 fun toggle(key:String){val total=elapsed(key);save{if(it.optLong(key)>0){it.put(key+"Total",total);it.put(key,0)}else it.put(key,System.currentTimeMillis())}}
 fun time(ms:Long)=String.format(java.util.Locale.US,"%02d:%02d",ms/60000,ms/1000%60)
 fun volume(o:JSONObject):Double {var v=0.0;for(k in o.keys()){val a=o.optJSONArray(k)?:continue;for(i in 0 until a.length()){val s=a.optJSONObject(i)?:continue;if(s.optBoolean("done"))v+=s.optDouble("kg",0.0)*s.optInt("reps")}};return v}
 val accent=Color(0xFFD4FA45)
 MaterialTheme(colorScheme=darkColorScheme(primary=accent,onPrimary=Color(0xFF101114),background=Color(0xFF101114),surface=Color(0xFF202126),surfaceVariant=Color(0xFF303136))){
 Scaffold(bottomBar={NavigationBar{listOf("Home","Workout","History","Progress","Settings").forEachIndexed{i,p->NavigationBarItem(selected=page==p,onClick={selected=null;page=p},icon={NavGlyph(i,page==p)},label={Text(p)})}}}){padding->
 Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
 Text("RAYDOIT / PLUS",color=accent,fontWeight=FontWeight.Bold)
 Crossfade(targetState=page,label="screen"){screen->
 when(screen){
 "Home"->{
 Text("TRAINING OVERVIEW",color=Color.Gray,letterSpacing=2.sp,style=MaterialTheme.typography.labelMedium)
 Text("Built to get\nstronger.",style=MaterialTheme.typography.displayMedium,fontWeight=FontWeight.Black)
 val last=history.optJSONObject(history.length()-1)?.optString("split")
 val next=if(active)split else ((splits.take(4).indexOfFirst{it.name==last}+1)%4)
 Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color(0xFF39442A),Color(0xFF202126))),RoundedCornerShape(28.dp)).padding(24.dp)){
 Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
 Text(if(active)"LIVE SESSION" else "NEXT SESSION",color=accent,letterSpacing=2.sp)
 Text(splits[next].name,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Bold)
 Text("${splits[next].counts[level]} exercises  /  ${levels[level]}")
 Button(onClick={if(!active)split=next;page="Workout"},modifier=Modifier.fillMaxWidth().height(54.dp)){Text(if(active)"RESUME WORKOUT" else "START WORKOUT",fontWeight=FontWeight.Bold)}
 }}
 Text("Weekly activity",style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
 val calendar=java.util.Calendar.getInstance()
 val day=calendar.get(java.util.Calendar.DAY_OF_WEEK)
 calendar.add(java.util.Calendar.DAY_OF_YEAR,-((day+5)%7))
 val fmt=java.text.SimpleDateFormat("yyyyMMdd",java.util.Locale.US)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
 listOf("M","T","W","T","F","S","S").forEach{label->
 val date=fmt.format(calendar.time)
 val hit=(0 until history.length()).any{fmt.format(java.util.Date(history.optJSONObject(it)?.optLong("date")?:0))==date}
 Column(Modifier.weight(1f),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){Text(label,color=Color.Gray);Box(Modifier.fillMaxWidth().height(44.dp).background(if(hit)accent else Color(0xFF27282D),RoundedCornerShape(10.dp)),contentAlignment=androidx.compose.ui.Alignment.Center){if(hit)Text("✓",color=Color.Black)}}
 calendar.add(java.util.Calendar.DAY_OF_YEAR,1)
 }}
 Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
 Card(Modifier.weight(1f)){Column(Modifier.padding(16.dp)){Text("SESSIONS",color=Color.Gray);Text(history.length().toString(),style=MaterialTheme.typography.displaySmall,color=accent)}}
 Card(Modifier.weight(1f)){Column(Modifier.padding(16.dp)){Text("VOLUME · KG",color=Color.Gray);Text(String.format(java.util.Locale.US,"%.1f", (0 until history.length()).sumOf{history.optJSONObject(it)?.optDouble("volume",0.0)?:0.0}),style=MaterialTheme.typography.headlineMedium,color=accent)}}
 }
 Text("Recent performance",style=MaterialTheme.typography.titleLarge)
 val values=(maxOf(0,history.length()-7) until history.length()).map{history.optJSONObject(it)?.optDouble("volume",0.0)?:0.0}
 if(values.isEmpty())Text("Complete a session to see your progress.",color=Color.Gray) else Canvas(Modifier.fillMaxWidth().height(110.dp)){val peak=values.maxOrNull()?.coerceAtLeast(1.0)?:1.0;val step=size.width/values.size;values.forEachIndexed{i,v->val h=(size.height*v/peak).toFloat();drawRect(accent,Offset(i*step+step*.15f,size.height-h),Size(step*.7f,h))}}
 }
 "Workout"->{
 if(!active){Text("Build your session",style=MaterialTheme.typography.headlineLarge);Text("01 / Energy");levels.forEachIndexed{i,l->FilterChip(selected=level==i,onClick={level=i},label={Text(l)})};Text("02 / Training split");splits.forEachIndexed{i,s->OutlinedButton(onClick={split=i},modifier=Modifier.fillMaxWidth()){Text((if(split==i)"✓  " else "")+s.name+" · "+s.counts[level])}};Text("03 / Preview");plan.forEach{Text(it.name+" · "+it.primary)};Button(onClick={save{it.put("active",true);it.put("split",split);it.put("level",level);it.put("work",System.currentTimeMillis());it.put("logs",JSONObject())}}){Text("Begin session")}}
 else if(selected!=null){val ex=selected!!;TextButton(onClick={selected=null}){Text("← Workout")};Text(ex.name,style=MaterialTheme.typography.headlineLarge);Panel{Text("PRIMARY / "+ex.primary,color=accent);Text("SECONDARY / "+ex.secondary);MuscleMap(ex)};ExercisePictures(ex.name);Row{TextButton(onClick={val uri=android.net.Uri.parse(videoLinks[ex.name] ?: ("https://www.youtube.com/results?search_query="+android.net.Uri.encode(ex.name+" exercise proper form")));context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW,uri))}){Text("Video guide")}};val a=logs.optJSONArray(ex.name)?:JSONArray();val weights=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optString("kg")?:""})};val reps=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optString("reps")?:"10"})};val done=remember(ex.name){mutableStateListOf(*Array(3){a.optJSONObject(it)?.optBoolean("done")?:false})};var note by remember(ex.name){mutableStateOf(db.optJSONObject("notes")?.optString(ex.name)?:"")};var error by remember{mutableStateOf("")};Panel{Text("SET / KG / REPS");repeat(3){i->Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){Text("${i+1}");OutlinedTextField(weights[i],{weights[i]=it},Modifier.weight(1f),label={Text("kg")},singleLine=true);OutlinedTextField(reps[i],{reps[i]=it},Modifier.weight(1f),label={Text("reps")},singleLine=true);Checkbox(done[i],{done[i]=it})}}};Panel{Text("REST  "+time((db.optLong("rest")-now).coerceAtLeast(0)));Row{listOf(60,90,150).forEach{s->TextButton(onClick={save{it.put("rest",System.currentTimeMillis()+s*1000L)}}){Text("${s}s")}}}};OutlinedTextField(note,{note=it},label={Text("Training note")});Text(error);Button(onClick={if((0..2).any{done[it]&&((weights[it].toDoubleOrNull()?.let{v->v.isFinite()&&v>=0}!=true)||(reps[it].toIntOrNull()?:0)<1)})error="Enter valid weight and reps" else {save{d->val l=d.optJSONObject("logs")?:JSONObject();val rows=JSONArray();repeat(3){i->rows.put(JSONObject().put("kg",weights[i].toDoubleOrNull()?.takeIf{it.isFinite()}?:0).put("reps",reps[i].toIntOrNull()?:0).put("done",done[i]))};l.put(ex.name,rows);d.put("logs",l);val n=d.optJSONObject("notes")?:JSONObject();n.put(ex.name,note);d.put("notes",n)};selected=null}}){Text("Save exercise")}}
 else{
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("LIVE SESSION",color=accent,letterSpacing=2.sp);Box{TextButton(onClick={energyMenu=true}){Text(levels[level]+" ▾")};DropdownMenu(expanded=energyMenu,onDismissRequest={energyMenu=false}){levels.forEachIndexed{i,l->DropdownMenuItem(text={Text(l)},onClick={level=i;save{it.put("level",i)};energyMenu=false})}}}}
 if(swapTarget!=null){val target=swapTarget!!;val options=catalog.filter{candidate->candidate.name!=target.name&&plan.none{it.name==candidate.name}&&candidate.primary.split(",").any{p->target.primary.contains(p.trim(),ignoreCase=true)}}
 AlertDialog(onDismissRequest={swapTarget=null},title={Text("Replace exercise")},text={Column{if(options.isEmpty())Text("No matching alternative in your original exercise library.");options.forEach{candidate->TextButton(onClick={val original=originalPlan.firstOrNull{it.name==target.name||db.optJSONObject("swaps")?.optString(it.name)==target.name};if(original!=null)save{d->val swaps=d.optJSONObject("swaps")?:JSONObject();swaps.put(original.name,candidate.name);d.put("swaps",swaps)};swapTarget=null}){Text(candidate.name)}}}},confirmButton={TextButton(onClick={swapTarget=null}){Text("Close")}})}

 Text(splits[split].name,style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Black)
 val completed=plan.sumOf{ex->val rows=logs.optJSONArray(ex.name);(0..2).count{rows?.optJSONObject(it)?.optBoolean("done")==true}}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("ELAPSED",color=Color.Gray);Text(time(elapsed("work")),style=MaterialTheme.typography.displaySmall)};OutlinedButton(onClick={toggle("work")}){Text(if(db.optLong("work")>0)"Pause" else "Resume")}}
 LinearProgressIndicator(progress={completed.toFloat()/(plan.size*3).coerceAtLeast(1)},modifier=Modifier.fillMaxWidth())
 Text("$completed / ${plan.size*3} sets completed",color=accent)
 if(db.optLong("rest")>now)Panel{Text("REST TIMER",color=accent);Text(time(db.optLong("rest")-now),style=MaterialTheme.typography.headlineLarge);TextButton(onClick={save{it.remove("rest")}}){Text("Skip rest")}}
 plan.forEachIndexed{index,ex->
 val rows=logs.optJSONArray(ex.name)?:JSONArray()
 Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(18.dp)){
 Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("0${index+1} / EXERCISE",color=accent,style=MaterialTheme.typography.labelSmall);Row{if(!logs.has(ex.name))TextButton(onClick={swapTarget=ex}){Text("Swap")};TextButton(onClick={selected=ex}){Text("Details")}}}
 Text(ex.name,style=MaterialTheme.typography.titleLarge,fontWeight=FontWeight.Bold)
 Text(ex.primary,color=accent);Text(ex.secondary,color=Color.Gray,style=MaterialTheme.typography.bodySmall)
 val lastRows=previous(ex.name);if(lastRows!=null){val best=(0 until lastRows.length()).mapNotNull{lastRows.optJSONObject(it)?.takeIf{row->row.optBoolean("done")}?.optDouble("kg",0.0)}.maxOrNull();if(best!=null)Text("Previous best: $best kg",color=accent,style=MaterialTheme.typography.labelMedium)}
 Row(Modifier.fillMaxWidth()){Text("SET",Modifier.weight(.6f),color=Color.Gray);Text("KG",Modifier.weight(1f),color=Color.Gray);Text("REPS",Modifier.weight(1f),color=Color.Gray);Text("DONE",color=Color.Gray)}
 repeat(3){i->
 val entry=rows.optJSONObject(i)
 val prior=previous(ex.name)?.optJSONObject(i)
 var kg by remember(ex.name,i,entry?.optString("kg")){mutableStateOf(entry?.optString("kg")?:prior?.optString("kg")?:"")}
 var reps by remember(ex.name,i,entry?.optString("reps")){mutableStateOf(entry?.optString("reps")?:prior?.optString("reps")?:"10")}
 val checked=entry?.optBoolean("done")==true
 var invalid by remember(ex.name,i){mutableStateOf(false)}
 Row(Modifier.fillMaxWidth(),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
 Text("${i+1}",Modifier.weight(.4f),color=if(checked)accent else Color.Gray)
 OutlinedTextField(kg,{kg=it},Modifier.weight(1f),singleLine=true,isError=invalid)
 OutlinedTextField(reps,{reps=it},Modifier.weight(1f),singleLine=true,isError=invalid)
 Checkbox(checked,{done->val w=kg.toDoubleOrNull();val n=reps.toIntOrNull();if(done&&(w==null||!w.isFinite()||w<0||n==null||n<1)){invalid=true}else{invalid=false;save{d->val l=d.optJSONObject("logs")?:JSONObject();val ar=l.optJSONArray(ex.name)?:JSONArray();ar.put(i,JSONObject().put("kg",w?.takeIf{it.isFinite()}?:0).put("reps",n?:0).put("done",done));l.put(ex.name,ar);d.put("logs",l);if(done)d.put("rest",System.currentTimeMillis()+90000L)}}})
 }
 }
 Row{listOf(60,90,150).forEach{sec->TextButton(onClick={save{it.put("rest",System.currentTimeMillis()+sec*1000L)}}){Text("${sec}s")}}}
 }}
 };Panel{Text("Cardio · "+time(elapsed("cardio")));Row{Checkbox(db.optBoolean("cardioDone"),{checked->save{it.put("cardioDone",checked)}});Text("Cardio completed")};OutlinedButton(onClick={toggle("cardio")}){Text("Start / pause cardio")}};Button(onClick={confirmFinish=true}){Text("Finish workout")};if(confirmFinish)AlertDialog(onDismissRequest={confirmFinish=false},title={Text("Finish session?")},text={Text("Save completed sets to your training journal.")},dismissButton={TextButton(onClick={confirmFinish=false}){Text("Keep training")}},confirmButton={TextButton(onClick={confirmFinish=false;val w=elapsed("work");val c=elapsed("cardio");save{d->val h=d.optJSONArray("history")?:JSONArray();h.put(JSONObject().put("split",splits[split].name).put("date",System.currentTimeMillis()).put("volume",volume(logs)).put("work",w).put("cardio",c).put("cardioDone",d.optBoolean("cardioDone")).put("logs",logs).put("notes",d.optJSONObject("notes")?:JSONObject()));d.put("history",h);d.put("active",false);listOf("work","workTotal","cardio","cardioTotal","cardioDone","rest","logs","notes","swaps").forEach{d.remove(it)}};page="Summary"}){Text("Save session")}})}
 }
 "Summary"->{
 val latest=history.optJSONObject(history.length()-1)
 if(latest!=null){
 Text("SESSION COMPLETE",color=accent,letterSpacing=2.sp)
 Text("Work done.",style=MaterialTheme.typography.displayMedium,fontWeight=FontWeight.Black)
 Text(latest.optString("split"),style=MaterialTheme.typography.headlineSmall)
 val current=latest.optDouble("volume",0.0)
 val prior=(history.length()-2 downTo 0).mapNotNull{history.optJSONObject(it)}.firstOrNull{it.optString("split")==latest.optString("split")}
 Panel{Text("TOTAL VOLUME",color=Color.Gray);Text(String.format(java.util.Locale.US,"%,.1f kg",current),style=MaterialTheme.typography.displaySmall,color=accent)
 if(prior!=null){val old=prior.optDouble("volume",0.0);val diff=current-old;Text(String.format(java.util.Locale.US,"%+.1f kg vs previous matching session",diff));if(old>0)Text(String.format(java.util.Locale.US,"%+.1f%%",diff/old*100))}else Text("First recorded session for this split")}
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){Card(Modifier.weight(1f)){Column(Modifier.padding(16.dp)){Text("TRAINING");Text(time(latest.optLong("work")),style=MaterialTheme.typography.headlineMedium)}};Card(Modifier.weight(1f)){Column(Modifier.padding(16.dp)){Text("CARDIO");Text(time(latest.optLong("cardio")),style=MaterialTheme.typography.headlineMedium)}}}
 val currentLogs=latest.optJSONObject("logs")?:JSONObject()
 val records=mutableListOf<String>()
 fun best(rows:JSONArray?):Double?=if(rows==null)null else (0 until rows.length()).mapNotNull{rows.optJSONObject(it)?.takeIf{row->row.optBoolean("done")}?.optDouble("kg",0.0)}.maxOrNull()
 for(name in currentLogs.keys()){val weight=best(currentLogs.optJSONArray(name))?:continue;val oldBest=(0 until history.length()-1).mapNotNull{best(history.optJSONObject(it)?.optJSONObject("logs")?.optJSONArray(name))}.maxOrNull();if(oldBest!=null&&weight>oldBest)records.add("$name · $weight kg")}
 Panel{Text("PERSONAL RECORDS",color=accent);if(records.isEmpty())Text("No new weight records this session.") else records.forEach{Text(it,fontWeight=FontWeight.Bold)}}
 Button(onClick={page="Home"},modifier=Modifier.fillMaxWidth()){Text("Back to dashboard")}
 OutlinedButton(onClick={page="History"},modifier=Modifier.fillMaxWidth()){Text("View training journal")}
 }}
 "History"->{
 Text("TRAINING JOURNAL",color=accent,letterSpacing=2.sp)
 Text("Every rep counts.",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Black)
 var filter by remember{mutableStateOf("All")}
 Row(Modifier.fillMaxWidth().then(Modifier),horizontalArrangement=Arrangement.SpaceBetween){Text("Filter by split");TextButton(onClick={val options=listOf("All")+splits.map{it.name};filter=options[(options.indexOf(filter)+1)%options.size]}){Text(filter+" ▾")}}
 var expanded by remember{mutableIntStateOf(-1)}
 for(i in history.length()-1 downTo 0){val h=history.optJSONObject(i)?:continue;if(filter!="All"&&h.optString("split")!=filter)continue
 Panel{Text(java.text.DateFormat.getDateInstance().format(java.util.Date(h.optLong("date"))),color=accent,style=MaterialTheme.typography.labelMedium)
 Text(h.optString("split"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Column{Text("VOLUME",color=Color.Gray);Text("${h.optDouble("volume")} kg")};Column{Text("DURATION",color=Color.Gray);Text(time(h.optLong("work")))};Column{Text("CARDIO",color=Color.Gray);Text(time(h.optLong("cardio")))}}
 TextButton(onClick={expanded=if(expanded==i)-1 else i}){Text(if(expanded==i)"Hide details" else "View session")}
 if(expanded==i){val l=h.optJSONObject("logs")?:JSONObject();for(k in l.keys()){Text(k,fontWeight=FontWeight.Bold);val rows=l.optJSONArray(k)?:continue;for(j in 0 until rows.length()){val row=rows.optJSONObject(j)?:continue;if(row.optBoolean("done"))Text("Set ${j+1}   ·   ${row.optDouble("kg")} kg × ${row.optInt("reps")}")};val note=h.optJSONObject("notes")?.optString(k).orEmpty();if(note.isNotBlank())Text(note,color=Color.Gray)}}
 }}
 if(history.length()==0)Text("Your completed sessions will appear here.",color=Color.Gray)
 }
 "Progress"->{
 Text("PERFORMANCE LAB",color=accent,letterSpacing=2.sp)
 Text("Stronger over time.",style=MaterialTheme.typography.headlineLarge,fontWeight=FontWeight.Black)
 val sessions=(0 until history.length()).mapNotNull{history.optJSONObject(it)}
 Panel{Text("LIFETIME VOLUME",color=Color.Gray);Text(String.format(java.util.Locale.US,"%,.0f kg",sessions.sumOf{it.optDouble("volume",0.0)}),style=MaterialTheme.typography.displaySmall,color=accent);Text("${sessions.size} completed sessions")}
 var chosen by remember{mutableIntStateOf(0)}
 val exercises=splits.flatMap{it.exercises}.distinctBy{it.name}
 val ex=exercises[chosen]
 var menu by remember{mutableStateOf(false)}
 Box{OutlinedButton(onClick={menu=true}){Text(ex.name+" ▾")};DropdownMenu(expanded=menu,onDismissRequest={menu=false}){exercises.forEachIndexed{i,e->DropdownMenuItem(text={Text(e.name)},onClick={chosen=i;menu=false})}}}
 val points=sessions.mapNotNull{h->val rows=h.optJSONObject("logs")?.optJSONArray(ex.name)?:return@mapNotNull null;(0 until rows.length()).mapNotNull{j->rows.optJSONObject(j)?.takeIf{it.optBoolean("done")}?.optDouble("kg",0.0)}.maxOrNull()}
 Panel{Text("HEAVIEST SET",color=Color.Gray);Text((points.maxOrNull()?.toString()?:"—")+" kg",style=MaterialTheme.typography.displaySmall,color=accent)
 if(points.isEmpty())Text("Log this exercise to unlock your trend.") else Canvas(Modifier.fillMaxWidth().height(150.dp)){val peak=points.maxOrNull()?.coerceAtLeast(1.0)?:1.0;val coords=points.mapIndexed{i,v->Offset(8.dp.toPx()+(size.width-16.dp.toPx())*i/(points.size-1).coerceAtLeast(1),size.height-8.dp.toPx()-(size.height-16.dp.toPx())*(v/peak).toFloat())};coords.zipWithNext().forEach{(p,q)->drawLine(accent,p,q,3.dp.toPx())};coords.forEach{drawCircle(accent,4.dp.toPx(),it)}}
 Text("Weight trend · completed sessions",color=Color.Gray)}
 }
 else->{Text("Settings",style=MaterialTheme.typography.headlineLarge);Text("Raydoit+ · Local storage")}
 }
 }
 }
 }
 }
}
@Composable private fun Panel(content:@Composable ColumnScope.()->Unit){Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(24.dp)){Column(Modifier.padding(20.dp),verticalArrangement=Arrangement.spacedBy(10.dp),content=content)}}

@Composable private fun MuscleMap(ex:Exercise){
 val primary=ex.primary.lowercase()
 val secondary=ex.secondary.lowercase()
 val base=Color(0xFF555961)
 val main=Color(0xFFD4FA45)
 val assist=Color(0xFF8BA64A)
 fun shade(vararg names:String):Color=when{names.any{primary.contains(it)}->main;names.any{secondary.contains(it)}->assist;else->base}
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){
 for(back in listOf(false,true)){
 Column(horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally){
 Text(if(back)"BACK" else "FRONT",color=Color.Gray)
 Canvas(Modifier.width(115.dp).height(210.dp)){
 val w=size.width;val h=size.height
 fun oval(x:Float,y:Float,ww:Float,hh:Float,c:Color){drawOval(c,Offset(x*w,y*h),Size(ww*w,hh*h))}
 oval(.39f,.02f,.22f,.13f,base)
 val outline=Path().apply{moveTo(.43f*w,.13f*h);lineTo(.57f*w,.13f*h);lineTo(.60f*w,.17f*h);quadraticBezierTo(.79f*w,.16f*h,.80f*w,.30f*h);lineTo(.87f*w,.55f*h);lineTo(.76f*w,.60f*h);lineTo(.67f*w,.35f*h);lineTo(.65f*w,.51f*h);lineTo(.70f*w,.73f*h);lineTo(.68f*w,.97f*h);lineTo(.52f*w,.97f*h);lineTo(.50f*w,.59f*h);lineTo(.48f*w,.97f*h);lineTo(.32f*w,.97f*h);lineTo(.30f*w,.73f*h);lineTo(.35f*w,.51f*h);lineTo(.33f*w,.35f*h);lineTo(.24f*w,.60f*h);lineTo(.13f*w,.55f*h);lineTo(.20f*w,.30f*h);quadraticBezierTo(.21f*w,.16f*h,.40f*w,.17f*h);close()};drawPath(outline,base)
 for(side in 0..1){
 val x=if(side==0).19f else .65f
 oval(x,.17f,.16f,.14f,shade(if(back)"rear delts" else "front delts","side delts"))
 oval(x-.025f,.29f,.16f,.16f,shade(if(back)"triceps" else "biceps","brachialis"))
 oval(x-.04f,.43f,.13f,.16f,shade("forearms"))
 val t=if(side==0).31f else .51f
 oval(t,.52f,.18f,.25f,shade(if(back)"hamstrings" else "quadriceps","adductors"))
 oval(t,.76f,.17f,.20f,shade("calf","calves","gastrocnemius","soleus"))
 oval(t,.20f,.18f,.12f,if(back)shade("upper back","traps","rotator cuff")else shade("chest"))
 oval(t,.33f,.18f,.16f,if(back)shade("lats","mid back","spinal erectors","teres major")else shade("core"))
 if(back)oval(t,.46f,.18f,.10f,shade("glutes"))
 }
 }
 }
 }
 }
 Row(horizontalArrangement=Arrangement.spacedBy(16.dp)){Text("● Primary",color=main);Text("● Secondary",color=assist)}
 Text("Simplified muscle illustration",style=MaterialTheme.typography.labelSmall,color=Color.Gray)
}

@Composable private fun NavGlyph(index:Int,selected:Boolean){
 val color=if(selected)Color(0xFFD4FA45) else Color(0xFFA1A1AA)
 Canvas(Modifier.size(24.dp)){
 val u=size.width/24f
 fun line(x:Float,y:Float,a:Float,b:Float){drawLine(color,Offset(x*u,y*u),Offset(a*u,b*u),2*u,cap=androidx.compose.ui.graphics.StrokeCap.Round)}
 fun rect(x:Float,y:Float,w:Float,h:Float){drawRect(color,Offset(x*u,y*u),Size(w*u,h*u),style=Stroke(1.8f*u))}
 when(index){
 0->{line(3f,11f,12f,3f);line(12f,3f,21f,11f);line(5f,10f,5f,21f);line(19f,10f,19f,21f);line(5f,21f,19f,21f);rect(10f,14f,4f,7f)}
 1->{line(5f,12f,19f,12f);rect(3f,7f,4f,10f);rect(17f,7f,4f,10f);line(1f,10f,1f,14f);line(23f,10f,23f,14f)}
 2->{rect(3f,5f,18f,16f);line(3f,10f,21f,10f);line(7f,3f,7f,7f);line(17f,3f,17f,7f);line(7f,14f,11f,14f);line(7f,17f,15f,17f)}
 3->{line(3f,20f,21f,20f);line(3f,20f,3f,4f);line(6f,15f,11f,10f);line(11f,10f,15f,13f);line(15f,13f,21f,5f)}
 else->{drawCircle(color,8*u,style=Stroke(2*u));drawCircle(color,3*u,style=Stroke(2*u));for(i in 0..7){val a=i*Math.PI/4;line((12+8*kotlin.math.cos(a)).toFloat(),(12+8*kotlin.math.sin(a)).toFloat(),(12+11*kotlin.math.cos(a)).toFloat(),(12+11*kotlin.math.sin(a)).toFloat())}}
 }
 }
}
