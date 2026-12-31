package com.recipebook.app

import android.os.Bundle
import android.net.Uri
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.viewinterop.AndroidView

private val Ink = Color(0xFF000000)
private val Panel = Color(0xFF292929)
private val Line = Color(0xFF858585)
private val Orange = Color(0xFF777777)
private val Cream = Color(0xFF000000)
private val Navy = Color(0xFFEDEDED)

private data class Recipe(val name: String, val photo: Uri? = null, val ingredients: List<String> = emptyList(), val steps: List<String> = emptyList())
private fun loadRecipes(c: android.content.Context): List<Recipe> = try {
 val a=JSONArray(c.getSharedPreferences("recipe_book",0).getString("recipes","[]") ?: "[]")
 (0 until a.length()).map { i -> val o=a.getJSONObject(i); Recipe(o.optString("name"),o.optString("photo").takeIf{it.isNotBlank()}?.let{Uri.parse(it)},o.optJSONArray("ingredients").strings(),o.optJSONArray("steps").strings()) }
} catch(_:Exception){ emptyList() }
private fun JSONArray?.strings(): List<String> = if(this==null) emptyList() else (0 until length()).map{optString(it)}
private fun saveRecipes(c:android.content.Context,rs:List<Recipe>){ val a=JSONArray(); rs.forEach{r->a.put(JSONObject().put("name",r.name).put("photo",r.photo?.toString() ?: "").put("ingredients",JSONArray(r.ingredients)).put("steps",JSONArray(r.steps)))}; c.getSharedPreferences("recipe_book",0).edit().putString("recipes",a.toString()).apply() }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { RecipeBookApp() }
    }
}

@Composable
private fun RecipeBookApp() {
 val ctx=LocalContext.current
 val recipes=remember{mutableStateListOf<Recipe>().apply{addAll(loadRecipes(ctx))}}
 var page by remember{mutableStateOf("recipes")}
 var edit by remember{mutableIntStateOf(-1)}
 var selected by remember{mutableStateOf<Recipe?>(null)}
 fun persist(){saveRecipes(ctx,recipes)}
 MaterialTheme { Box(Modifier.fillMaxSize().background(Color.Black)) {
  when(page){
   "create"->CreateRecipeScreen(null,{page="recipes"}){r->recipes.add(0,r);persist();page="recipes"}
   "edit"->CreateRecipeScreen(recipes.getOrNull(edit),{page="recipes"}){r->if(edit in recipes.indices)recipes[edit]=r;persist();page="recipes"}
   "detail"->selected?.let{RecipeDetailScreen(it){page="recipes"}}
   "settings"->SettingsScreen{page="recipes"}
   else->RecipeHome(recipes,{edit=-1;page="create"},{page="settings"},{selected=it;page="detail"},{edit=recipes.indexOf(it);page="edit"},{recipes.remove(it);persist()})
  }
 }}
}

@Composable
private fun RecipeCard(recipe:Recipe,onOpen:()->Unit,onEdit:()->Unit,onDelete:()->Unit){
 var menu by remember{mutableStateOf(false)}
 Box {
  Column(Modifier.fillMaxWidth().combinedClickable(onClick=onOpen,onLongClick={menu=true})){
   Box(Modifier.fillMaxWidth().height(168.dp).clip(RoundedCornerShape(16.dp)).border(1.dp,Line,RoundedCornerShape(16.dp))){
    if(recipe.photo!=null) AndroidView(factory={ctx->ImageView(ctx).apply{scaleType=ImageView.ScaleType.CENTER_CROP;setImageURI(recipe.photo)}},modifier=Modifier.fillMaxSize())
    else Box(Modifier.fillMaxSize().background(Panel),contentAlignment=Alignment.Center){Text("Фото не добавлено",color=Color.Gray)}
   }
   Text(recipe.name,Modifier.fillMaxWidth().padding(top=9.dp,bottom=5.dp),color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold,maxLines=2,overflow=TextOverflow.Ellipsis)
  }
  DropdownMenu(expanded=menu,onDismissRequest={menu=false},modifier=Modifier.background(Panel)){
   DropdownMenuItem(text={Text("Изменить",color=Color.White)},onClick={menu=false;onEdit()})
   DropdownMenuItem(text={Text("Удалить",color=Color(0xFFFF7777))},onClick={menu=false;onDelete()})
  }
 }
}

@Composable
private fun CreateRecipeScreen(initial: Recipe?, onBack: () -> Unit, onSave: (Recipe) -> Unit) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var photo by remember(initial) { mutableStateOf(initial?.photo) }
    val ingredients = remember(initial) { mutableStateListOf<String>().apply { addAll(initial?.ingredients ?: listOf("")); if(isEmpty())add("") } }
    val steps = remember(initial) { mutableStateListOf<String>().apply { addAll(initial?.steps ?: listOf("")); if(isEmpty())add("") } }
    val ctx=LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null){try{ctx.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)}catch(_:Exception){};photo=uri} }
    Column(Modifier.fillMaxSize().background(Ink)) {
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 36.dp, bottom = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(14.dp))
            Text(if(initial==null) "Новый рецепт" else "Изменить рецепт", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            SectionLabel("Фото")
            Box(Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(18.dp)).border(1.dp, Line, RoundedCornerShape(18.dp)).clickable { picker.launch(arrayOf("image/*")) }, contentAlignment = Alignment.Center) {
                if (photo != null) AndroidView(factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP; setImageURI(photo) } }, modifier = Modifier.fillMaxSize())
                else Text("+", color = Color.White, fontSize = 38.sp)
            }
            Spacer(Modifier.height(20.dp))
            SectionLabel("Название")
            InputPill(name, { name = it }, "Название рецепта")
            Spacer(Modifier.height(20.dp))
            SectionLabel("Ингредиенты")
            ingredients.forEachIndexed { index, value ->
                NumberedInput(index + 1, value, { ingredients[index] = it })
                Spacer(Modifier.height(9.dp))
            }
            AddRow("Добавить ингредиент") { ingredients.add("") }
            Spacer(Modifier.height(22.dp))
            SectionLabel("Приготовление")
            steps.forEachIndexed { index, value ->
                NumberedInput(index + 1, value, { steps[index] = it }, multiline = true)
                Spacer(Modifier.height(9.dp))
            }
            AddRow("Добавить шаг") { steps.add("") }
            Spacer(Modifier.height(24.dp))
            Box(Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(30.dp)).background(Orange).clickable {
                if (name.isNotBlank()) onSave(Recipe(name.trim(), photo, ingredients.filter { it.isNotBlank() }, steps.filter { it.isNotBlank() }))
            }, contentAlignment = Alignment.Center) {
                Text("Сохранить", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun RecipeDetailScreen(recipe:Recipe,onBack:()->Unit){
 Column(Modifier.fillMaxSize().background(Ink).verticalScroll(rememberScrollState())){
  Row(Modifier.fillMaxWidth().padding(start=20.dp,end=20.dp,top=36.dp,bottom=16.dp),verticalAlignment=Alignment.CenterVertically){
   Text("‹",color=Color.White,fontSize=34.sp,modifier=Modifier.clickable{onBack()});Spacer(Modifier.width(14.dp));Text("Рецепт",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)
  }
  if(recipe.photo!=null)AndroidView(factory={ctx->ImageView(ctx).apply{scaleType=ImageView.ScaleType.CENTER_CROP;setImageURI(recipe.photo)}},modifier=Modifier.fillMaxWidth().height(250.dp))
  Text(recipe.name,Modifier.padding(22.dp),color=Color.White,fontSize=26.sp,fontWeight=FontWeight.Bold)
  if(recipe.ingredients.isNotEmpty()){SectionLabel("Ингредиенты");recipe.ingredients.forEachIndexed{i,s->Text("${i+1}.  $s",Modifier.padding(horizontal=22.dp,vertical=6.dp),color=Color.White,fontSize=16.sp)}}
  if(recipe.steps.isNotEmpty()){Spacer(Modifier.height(18.dp));SectionLabel("Приготовление");recipe.steps.forEachIndexed{i,s->Text("${i+1}.  $s",Modifier.padding(horizontal=22.dp,vertical=7.dp),color=Color.White,fontSize=16.sp)}}
 }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(bottom = 10.dp))
}

@Composable
private fun InputPill(value: String, onChange: (String) -> Unit, hint: String) {
    Box(Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).clip(RoundedCornerShape(26.dp)).border(1.dp, Line, RoundedCornerShape(26.dp)).padding(horizontal = 16.dp, vertical = 13.dp)) {
        if (value.isEmpty()) Text(hint, color = Color.Gray, fontSize = 15.sp)
        BasicTextField(value, onChange, modifier = Modifier.fillMaxWidth(), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 15.sp), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
    }
}

@Composable
private fun NumberedInput(number: Int, value: String, onChange: (String) -> Unit, multiline: Boolean = false) {
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 5.dp).size(30.dp).clip(CircleShape).background(Color(0xFF55595D)), contentAlignment = Alignment.Center) {
            Text(number.toString(), color = Color.White, fontSize = 14.sp)
        }
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).defaultMinSize(minHeight = 42.dp).clip(RoundedCornerShape(22.dp)).border(1.dp, Line, RoundedCornerShape(22.dp)).padding(horizontal = 14.dp, vertical = 11.dp)) {
            if (value.isEmpty()) Text(if (multiline) "Опишите шаг..." else "Ингредиент", color = Color.Gray, fontSize = 14.sp)
            BasicTextField(value, onChange, modifier = Modifier.fillMaxWidth(), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp), singleLine = !multiline, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences))
        }
    }
}

@Composable
private fun AddRow(label: String, onClick: () -> Unit) {
    Row(Modifier.clickable { onClick() }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("+", color = Color(0xFFBBBBBB), fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color(0xFFBBBBBB), fontSize = 14.sp)
    }
}

@Composable
private fun SettingsScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Ink).padding(22.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(14.dp))
            Text("Настройки", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}@Composable
private fun RecipeHome(recipes: List<Recipe>, onCreate: () -> Unit, onSettings: () -> Unit, onOpen:(Recipe)->Unit, onEdit:(Recipe)->Unit, onDelete:(Recipe)->Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxWidth().padding(start = 22.dp, end = 22.dp, top = 54.dp, bottom = 18.dp)) {
            Text("Рецепты", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("${recipes.size} saved", color = Color(0xFFAAAAAA), fontSize = 14.sp)
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
            Row(
                Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF292929)).border(1.dp, Color(0xFF555555), RoundedCornerShape(22.dp)).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌕", fontSize = 28.sp, color = Color(0xFFCCCCCC))
                Spacer(Modifier.width(12.dp))
                BasicTextField(value = query, onValueChange = { query = it }, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp), decorationBox = { inner ->
                    if (query.isEmpty()) Text("Поиск рецептов...", color = Color(0xFFAAAAAA), fontSize = 16.sp)
                    inner()
                })
            }
            Spacer(Modifier.height(18.dp))
            val filtered = recipes.filter { it.name.contains(query, ignoreCase = true) }
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("пока нет рецептов", color = Color(0xFF888888), fontSize = 16.sp)
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filtered) { recipe -> RecipeCard(recipe,{onOpen(recipe)},{onEdit(recipe)},{onDelete(recipe)}) }
                }
            }
        }
        Box(Modifier.fillMaxWidth().navigationBarsPadding().height(112.dp), contentAlignment = Alignment.Center) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 26.dp).height(60.dp).clip(RoundedCornerShape(40.dp))
                    .background(Panel).border(1.dp, Color(0xFF858585), RoundedCornerShape(40.dp)).padding(horizontal = 34.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SmoothPress(onClick = {}) {
                    Icon(Icons.Outlined.Restaurant, contentDescription = "Рецепты", tint = Color.White, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.width(58.dp))
                SmoothPress(onClick = onSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Настройки", tint = Color.White, modifier = Modifier.size(27.dp))
                }
            }
            SmoothPress(onClick = onCreate, modifier = Modifier.size(66.dp).clip(CircleShape).background(Color(0xFF777777)).border(3.dp, Color.Black, CircleShape)) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("+", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
                }
            }
        }
    }
}

@Composable
private fun SmoothPress(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.91f else 1f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f), label = "pressScale")
    Box(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clickable(interactionSource = interaction, indication = ripple(), onClick = onClick), contentAlignment = Alignment.Center) {
        content()
    }
}

