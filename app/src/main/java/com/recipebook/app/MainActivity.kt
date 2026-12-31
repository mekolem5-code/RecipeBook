package com.recipebook.app

import android.os.Bundle
import android.net.Uri
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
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

private val Ink = Color(0xFF17191B)
private val Panel = Color(0xFF292C2F)
private val Line = Color(0xFF777B80)
private val Orange = Color(0xFFC96B35)
private val Cream = Color(0xFFF4F0EB)
private val Navy = Color(0xFF203344)

private data class Recipe(val name: String, val photo: Uri? = null, val ingredients: List<String> = emptyList(), val steps: List<String> = emptyList())

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(201,107,53)
        window.navigationBarColor = android.graphics.Color.BLACK
        setContent { RecipeBookApp() }
    }
}

@Composable
private fun RecipeBookApp() {
    var page by remember { mutableStateOf("recipes") }
    val recipes = remember { mutableStateListOf(
        Recipe("Cake"), Recipe("Lasagne"), Recipe("Spaghetti Bolognese")
    ) }
    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Cream)) {
            when (page) {
                "create" -> CreateRecipeScreen(
                    onBack = { page = "recipes" },
                    onSave = { recipe -> recipes.add(0, recipe); page = "recipes" }
                )
                "settings" -> SettingsScreen(onBack = { page = "recipes" })
                else -> RecipeHome(recipes, onCreate = { page = "create" }, onSettings = { page = "settings" })
            }
        }
    }
}

@Composable
private fun RecipeHome(recipes: List<Recipe>, onCreate: () -> Unit, onSettings: () -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxWidth().background(Orange).padding(start = 22.dp, end = 22.dp, top = 28.dp, bottom = 22.dp)
        ) {
            Text("Рецепты", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${recipes.size} saved", color = Color.White.copy(alpha = .85f), fontSize = 14.sp)
                OutlinedButton(onClick = {}, shape = RoundedCornerShape(30.dp), border = BorderStroke(1.dp, Color.White.copy(.55f)), colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                    Text("↥  Import", fontSize = 14.sp)
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFD88A58)).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌕", fontSize = 28.sp, color = Navy)
                Spacer(Modifier.width(12.dp))
                BasicTextField(value = query, onValueChange = { query = it }, modifier = Modifier.weight(1f), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 16.sp), decorationBox = { inner ->
                    if (query.isEmpty()) Text("Пошук рецептів...", color = Color.White.copy(.85f), fontSize = 16.sp)
                    inner()
                })
            }
            Spacer(Modifier.height(14.dp))
            val filtered = recipes.filter { it.name.contains(query, ignoreCase = true) }
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered) { recipe -> RecipeCard(recipe) }
            }
        }
        Box(Modifier.fillMaxWidth().height(78.dp), contentAlignment = Alignment.Center) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(58.dp).clip(RoundedCornerShape(36.dp))
                    .background(Panel).border(1.dp, Color(0xFF777B80), RoundedCornerShape(36.dp)).padding(horizontal = 26.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("♨", color = Color.White, fontSize = 25.sp, modifier = Modifier.clickable { })
                Spacer(Modifier.width(56.dp))
                Text("⚙", color = Color.White, fontSize = 25.sp, modifier = Modifier.clickable { onSettings() })
            }
            Box(
                Modifier.size(64.dp).clip(CircleShape).background(Orange).border(3.dp, Cream, CircleShape).clickable { onCreate() },
                contentAlignment = Alignment.Center
            ) { Text("+", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Light) }
        }
    }
}

@Composable
private fun RecipeCard(recipe: Recipe) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White)) {
        if (recipe.photo != null) {
            AndroidView(factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP; setImageURI(recipe.photo) } }, modifier = Modifier.fillMaxWidth().height(168.dp))
        } else {
            Box(Modifier.fillMaxWidth().height(168.dp).background(
                when (recipe.name.lowercase()) {
                    "cake" -> Color(0xFFB78A6B)
                    "lasagne" -> Color(0xFFB96C38)
                    else -> Color(0xFF8D7259)
                }
            ), contentAlignment = Alignment.Center) {
                Text(when (recipe.name.lowercase()) { "cake" -> "🍰"; "lasagne" -> "🍝"; else -> "🍝" }, fontSize = 58.sp)
            }
        }
        Text(recipe.name, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), color = Navy, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun CreateRecipeScreen(onBack: () -> Unit, onSave: (Recipe) -> Unit) {
    var name by remember { mutableStateOf("") }
    var photo by remember { mutableStateOf<Uri?>(null) }
    val ingredients = remember { mutableStateListOf("") }
    val steps = remember { mutableStateListOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { photo = it }
    Column(Modifier.fillMaxSize().background(Ink)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("‹", color = Color.White, fontSize = 34.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(14.dp))
            Text("Новый рецепт", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp)) {
            SectionLabel("Фото")
            Box(Modifier.fillMaxWidth().height(145.dp).clip(RoundedCornerShape(18.dp)).border(1.dp, Line, RoundedCornerShape(18.dp)).clickable { picker.launch("image/*") }, contentAlignment = Alignment.Center) {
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
        Text("+", color = Orange, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(8.dp))
        Text(label, color = Color(0xFFD58A5B), fontSize = 14.sp)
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
}
