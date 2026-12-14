package com.smart222tech.pvulcinema

import android.os.Bundle
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090A10)
private val Panel = Color(0xFF171923)
private val FocusPanel = Color(0xFF263B43)
private val Accent = Color(0xFF62D6C7)
private val Muted = Color(0xFFB8BBC8)

private data class Film(val title:String, val year:String, val genre:String, val description:String, val tag:String)
private val films = listOf(
 Film("The General","1926","Abenteuer","Ein Lokführer gerät während des amerikanischen Bürgerkriegs in eine turbulente Verfolgungsjagd.","STUMMFILM-KLASSIKER"),
 Film("His Girl Friday","1940","Komödie","Eine schlagfertige Reporterin steht zwischen ihrer Karriere und ihrem ehemaligen Ehemann.","KOMÖDIE"),
 Film("Night of the Living Dead","1968","Horror","Eine Gruppe Überlebender verschanzt sich in einem abgelegenen Haus.","HORROR-KLASSIKER"),
 Film("The Kid","1921","Drama","Ein Tramp nimmt sich eines verlassenen Kindes an und verändert damit beider Leben.","CHARLIE CHAPLIN"),
 Film("Sherlock Jr.","1924","Action","Ein Filmvorführer träumt sich in ein filmisches Abenteuer hinein.","STUMMFILM-KLASSIKER"),
 Film("The Phantom of the Opera","1925","Horror","Ein geheimnisvoller Bewohner der Pariser Oper verliebt sich in eine junge Sängerin.","HORROR-KLASSIKER"),
 Film("A Trip to the Moon","1902","Science-Fiction","Eine fantastische Reise führt eine Gruppe Forscher zum Mond.","SCIENCE-FICTION"),
 Film("Plan 9 from Outer Space","1959","Science-Fiction","Außerirdische versuchen, die Menschheit mit einem ungewöhnlichen Plan zu kontrollieren.","SCIENCE-FICTION")
)
private val genres = listOf("Alle","Action","Abenteuer","Thriller","Science-Fiction","Drama","Komödie","Horror")

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){ super.onCreate(savedInstanceState); setContent { MaterialTheme { Surface(Modifier.fillMaxSize(),color=Bg){ CinemaApp() } } } }
}

@Composable private fun CinemaApp(){
 val context = LocalContext.current
 var page by remember { mutableStateOf("Startseite") }
 var category by remember { mutableStateOf("Alle") }
 var selected by remember { mutableStateOf<Film?>(null) }
 var query by remember { mutableStateOf("") }
 var favorites by remember { mutableStateOf(setOf<String>()) }
 fun back(){ if(selected!=null) selected=null else page="Startseite" }
 BackHandler(enabled=selected!=null || page!="Startseite"){ back() }
 Column(Modifier.fillMaxSize().background(Bg)){
  Row(Modifier.fillMaxWidth().background(Color(0xFF0F1119)).padding(horizontal=24.dp, vertical=12.dp),verticalAlignment=Alignment.CenterVertically){
   Text("PVUL",color=Accent,fontSize=22.sp,fontWeight=FontWeight.Black); Spacer(Modifier.width(7.dp)); Text("CINEMA",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.width(20.dp))
   listOf("Startseite","Filme","Serien","Suche","Meine Liste","Einstellungen").forEach { label -> FocusButton(label,Modifier.padding(end=4.dp),page==label){ selected=null; page=label } }
  }
  if(selected!=null){
   val film=selected!!
   Column(Modifier.fillMaxSize().padding(28.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
    FocusButton("← Zurück",Modifier.width(120.dp),false){ selected=null }
    Box(Modifier.fillMaxWidth().height(150.dp).background(Brush.horizontalGradient(listOf(Color(0xFF1D5360),Color(0xFF211D35))),RoundedCornerShape(14.dp)).padding(20.dp),contentAlignment=Alignment.CenterStart){
     Column { Text(film.tag,color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold); Text(film.title,color=Color.White,fontSize=30.sp,fontWeight=FontWeight.Black); Text(film.year+" · Film · "+film.genre,color=Muted) }
    }
    Text("Beschreibung",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold); Text(film.description,color=Muted)
    FocusButton(if(favorites.contains(film.title)) "✓ Auf Merkliste" else "+ Merkliste",Modifier.width(180.dp),false){
     favorites=if(favorites.contains(film.title)) favorites-film.title else favorites+film.title
    }
    Text("Online-Wiedergabe",color=Color.White,fontSize=17.sp,fontWeight=FontWeight.Bold)
    FocusButton("OFFIZIELLE ONLINE-QUELLEN ÖFFNEN",Modifier.width(310.dp),false){
     context.startActivity(Intent(context, StreamBrowserActivity::class.java))
    }
    Text("Der native Web-Player erkennt direkte HLS/DASH-Streams auf freigegebenen öffentlichen Anbieterseiten. Demo-Titel sind noch nicht automatisch mit einem Stream verknüpft.",color=Muted,fontSize=13.sp)
   }
  } else when(page){
   "Suche" -> Column(Modifier.fillMaxSize().padding(28.dp)){
    Text("Suche",color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(12.dp))
    BasicTextField(query,{query=it},singleLine=true,textStyle=TextStyle(color=Color.White,fontSize=16.sp),modifier=Modifier.fillMaxWidth().background(Panel,RoundedCornerShape(9.dp)).padding(15.dp),decorationBox={inner-> if(query.isEmpty()) Text("Film oder Genre suchen …",color=Muted); inner() })
    Spacer(Modifier.height(15.dp)); Text(films.count{it.title.contains(query,true)||it.genre.contains(query,true)}.toString()+" Treffer im Demo-Katalog",color=Muted)
    LazyColumn { items(films.filter{it.title.contains(query,true)||it.genre.contains(query,true)}){ f-> FocusButton(f.title+" · "+f.year+" · "+f.genre,Modifier.fillMaxWidth().padding(vertical=4.dp),false){selected=f} } }
   }
   "Filme" -> Catalog("Filme entdecken",films){selected=it}
   "Serien" -> InfoPage("Serien","Die Serienverwaltung wird ergänzt: Staffeln, Episoden, Beschreibungen und Fortsetzen-Funktion.")
   "Einstellungen" -> InfoPage("Einstellungen","Sprache: Deutsch\nPlattform: Android TV / Android\nVersion: 0.2.0 – Navigation & Demo-Katalog\nKatalogstatus: Demo-Daten. Online-Metadaten und Videoprovider sind noch nicht verbunden.")
   "Meine Liste" -> Catalog("Meine Liste",films.filter{favorites.contains(it.title)}){selected=it}
   "Kategorie" -> Catalog(category,if(category=="Alle") films else films.filter{it.genre==category}){selected=it}
   else -> Home({category=it;page="Kategorie"},{selected=it},{page="Filme"})
  }
 }
}

@Composable private fun Home(onGenre:(String)->Unit,onFilm:(Film)->Unit,onAll:()->Unit){
 LazyColumn(Modifier.fillMaxSize().padding(horizontal=28.dp),verticalArrangement=Arrangement.spacedBy(18.dp)){
  item{
   Column(Modifier.padding(top=22.dp)){
    Text("Dein Kino. Eine Oberfläche.",color=Color.White,fontSize=29.sp,fontWeight=FontWeight.Bold)
    Text("Filme entdecken und deine persönliche Merkliste aufbauen.",color=Muted)
    Spacer(Modifier.height(14.dp))
    Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFF1E3440),Color(0xFF28213B))),RoundedCornerShape(14.dp)).padding(18.dp)){
     Column { Text("WILLKOMMEN BEI PVUL CINEMA",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Bold); Text("Deine Filmwelt beginnt hier.",color=Color.White,fontSize=23.sp,fontWeight=FontWeight.Bold); Text("Demo-Katalog mit Filmklassikern. Online-Katalog und Streaming-Anbindung folgen.",color=Muted,fontSize=12.sp) }
    }
   }
  }
  item{ Text("Kategorien",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(8.dp)); LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)){items(genres){g->FocusButton(g,Modifier.width(120.dp),false){onGenre(g)}}} }
  item{ Row(verticalAlignment=Alignment.CenterVertically){Text("Filmklassiker im Demo-Katalog",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.weight(1f)); FocusButton("Alle Filme",Modifier,false,onAll)}; Spacer(Modifier.height(9.dp)); LazyRow(horizontalArrangement=Arrangement.spacedBy(10.dp)){items(films.take(6)){f->Poster(f){onFilm(f)}}} }
  item{ Text("Science-Fiction & Abenteuer",color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold); Spacer(Modifier.height(9.dp)); LazyRow(horizontalArrangement=Arrangement.spacedBy(10.dp)){items(films.filter{it.genre=="Science-Fiction"||it.genre=="Abenteuer"}){f->Poster(f){onFilm(f)}}} }
  item{ Text("Hinweis: Dies ist noch kein vollständiger Online-Katalog. Die TMDB-Metadaten und autorisierten Wiedergabequellen werden separat angebunden.",color=Muted,fontSize=11.sp,modifier=Modifier.padding(bottom=20.dp)) }
 }
}

@Composable private fun Catalog(title:String,list:List<Film>,onFilm:(Film)->Unit){
 Column(Modifier.fillMaxSize().padding(28.dp)){
  Text(title,color=Color.White,fontSize=27.sp,fontWeight=FontWeight.Bold); Text(list.size.toString()+" Titel im Demo-Katalog",color=Muted,fontSize=12.sp,modifier=Modifier.padding(vertical=10.dp))
  if(list.isEmpty()) Text("Noch keine Einträge vorhanden.",color=Muted) else LazyColumn(verticalArrangement=Arrangement.spacedBy(10.dp)){items(list.chunked(4)){chunk->Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){chunk.forEach{Poster(it){onFilm(it)}}}}}
 }
}
@Composable private fun Poster(f:Film,onClick:()->Unit){
 var focused by remember{mutableStateOf(false)}
 Column(Modifier.width(142.dp).background(Panel,RoundedCornerShape(9.dp)).border(if(focused)2.dp else 1.dp,if(focused)Accent else Color(0xFF303442),RoundedCornerShape(9.dp)).onFocusChanged{focused=it.isFocused}.clickable(onClick=onClick).focusable().padding(7.dp)){
  Box(Modifier.fillMaxWidth().height(160.dp).background(Brush.linearGradient(listOf(Color(0xFF1D5360),Color(0xFF211D35))),RoundedCornerShape(6.dp)),contentAlignment=Alignment.Center){
   Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.padding(6.dp)){Text("PVUL",color=Accent,fontSize=11.sp,fontWeight=FontWeight.Black);Text(f.title.uppercase(),color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Black,lineHeight=16.sp);Text(f.year,color=Muted,fontSize=11.sp)}
  }
  Spacer(Modifier.height(6.dp)); Text(f.title,color=Color.White,fontSize=12.sp,fontWeight=FontWeight.Bold,maxLines=2); Text(f.year+" · "+f.genre,color=Muted,fontSize=10.sp)
 }
}
@Composable private fun FocusButton(label:String,modifier:Modifier=Modifier,selected:Boolean=false,onClick:()->Unit){
 var focused by remember{mutableStateOf(false)}
 Box(modifier.background(if(focused||selected)FocusPanel else Panel,RoundedCornerShape(8.dp)).border(if(focused)2.dp else 1.dp,if(focused)Accent else Color(0xFF303442),RoundedCornerShape(8.dp)).onFocusChanged{focused=it.isFocused}.clickable(onClick=onClick).focusable().padding(horizontal=10.dp,vertical=10.dp),contentAlignment=Alignment.Center){
  Text(label,color=if(focused||selected)Accent else Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
 }
}
@Composable private fun InfoPage(title:String,body:String){Column(Modifier.fillMaxSize().padding(28.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){Text(title,color=Color.White,fontSize=28.sp,fontWeight=FontWeight.Bold);Text(body,color=Muted,fontSize=14.sp)}}
