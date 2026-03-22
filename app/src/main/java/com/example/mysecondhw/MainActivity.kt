package com.example.mysecondhw

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mysecondhw.ui.theme.MySecondHWTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MySecondHWTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RecipeApp()
                }
            }
        }
    }
}


data class Dish (
    val id: Int,
    val dish: String,
    val category: String,
    val complexity: Double,
)

data class DishDetails(
    val id: Int,
    val dish: String,
    val category: String,
    val complexity: Double,
    val ingredients: String,
    val description: String,
    val recipe: String,
)

enum class DishStatus {
    WANT_TO_COOK,
    COOKING,
    COOKED
}
val sampleDishList = listOf(
    Dish(1, "Chicken Pasta with Creamy Sauce", "Основное блюдо", 5.5),
    Dish(2, "Omelette with Vegetables", "Завтрак", 2.3),
    Dish(3, "Traditional Borscht", "Суп", 8.1),
    Dish(4, "Chicken Caesar Salad", "Салат", 4.5),
    Dish(5, "Roasted Potatoes with Herbs", "Гарнир", 4.3),
    Dish(6, "Chocolate Cake", "Десерт", 7.5)
)

val sampleDishDetailsList = listOf(
    DishDetails(
        id = 1,
        dish = "Паста с курицей и сливочным соусом",
        category = "Основное блюдо",
        complexity = 5.5,
        ingredients = "Паста, Куриное филе, Сливки, сыр, соль, перец, оливкое масло",
        description = "Нежная паста с кусочками курицы в ароматном сливочном соусе с чесноком и сыром",
        recipe = "Отварить пасту. Обжарить курицу с чесноком, добавить сливки и сыр. Смешать с пастой и прогреть."
    ),
    DishDetails(
        id = 2,
        dish = "Омлет с овощами",
        category = "Завтрак",
        complexity = 2.3,
        ingredients = "Яйца, помидоры, перец, лук, молоко, соль",
        description = "Легкий и полезный завтрак с яйцами и свежими овощами",
        recipe = "Нарезать овощи и слегка обжарить. Взбить яйца с молоком, залить овощи и готовить до схватывания."
    ),
    DishDetails(
        id = 3,
        dish = "Борщ классический",
        category = "Суп",
        complexity = 8.1,
        ingredients = "Говядина, свекла, капуста, картофель, морковь, томатная паста, чеснок",
        description = "Традиционный суп со свеклой, капустой и мясом",
        recipe = "Сварить бульон. Добавить картофель, капусту. Отдельно обжарить свеклу с овощами и томатной пастой, добавить в суп и варить до готовности."
    ),
    DishDetails(
        id = 4,
        dish = "Салат Цезарь с курицей",
        category = "Салат",
        complexity = 4.5,
        ingredients = "Куриное филе, листья салата, сухарики, пармезан, соус",
        description = "Популярный салат с хрустящими сухариками, курицей и соусом Цезарь",
        recipe = "Обжарить курицу. Смешать салат, курицу, сухарики и сыр, заправить соусом."
    ),
    DishDetails(
        id = 5,
        dish = "Картофель запеченный с травами",
        category = "Гарнир",
        complexity = 4.3,
        ingredients = "Картофель, чеснок, розмарин, оливкое масло, соль",
        description = "Ароматный картофель с розмарином и чесноком, запеченный до золотистой корочки",
        recipe = "Нарезать картофель, смешать с маслом, чесноком и травами. Запекать до румяной корочки."
    ),
    DishDetails(
        id = 6,
        dish = "Шоколадный торт",
        category = "Десерт",
        complexity = 7.5,
        ingredients = "Мука, какао, яйца, сахар, масло, разрыхлитель",
        description = "Насыщенный шоколадный десерт с мягкой текстурой",
        recipe = "Смешать сухие и жидкие ингредиенты, вылить в форму и выпекать до готовности."
    ),
)

data class DishListUiState(
    val searchQuery: String = "",
    val dishList: List<Dish> = sampleDishList,
    val statusMap: Map<Int, DishStatus> = emptyMap(),
    val showOnlyWant: Boolean = false
)

class DishViewModel : ViewModel(){

    var uiState by mutableStateOf(DishListUiState())
    private set

    fun onSearchChange(text: String) {
        uiState = uiState.copy(
            searchQuery = text)
            applyFilters()

    }
    fun toggleFilter(){
        uiState = uiState.copy(showOnlyWant = !uiState.showOnlyWant)
        applyFilters()
    }
    fun changeStatus(id: Int) {
        val current = uiState.statusMap[id] ?: DishStatus.WANT_TO_COOK

        val next = when (current) {
            DishStatus.WANT_TO_COOK -> DishStatus.COOKING
            DishStatus.COOKING -> DishStatus.COOKED
            DishStatus.COOKED -> DishStatus.WANT_TO_COOK
        }

        val newMap = uiState.statusMap.toMutableMap()
        newMap[id] = next

        uiState = uiState.copy(statusMap = newMap)
        applyFilters()
    }

    private fun applyFilters() {
        var list = sampleDishList

        if (uiState.searchQuery.isNotBlank()) {
            list = list.filter {
                it.dish.contains(uiState.searchQuery, true)
            }
        }

        if (uiState.showOnlyWant) {
            list = list.filter {
                (uiState.statusMap[it.id] ?: DishStatus.WANT_TO_COOK) == DishStatus.WANT_TO_COOK
            }
        }

        uiState = uiState.copy(dishList = list)
    }

    fun getDetails(id: Int) =
        sampleDishDetailsList.find { it.id == id }
}

object Routes {
    const val LIST = "list"
    const val DETAILS = "details/{id}"
    fun details(id: Int) = "details/$id"
}

@Composable
fun RecipeApp() {
    val vm: DishViewModel = viewModel()
    val nav = rememberNavController()

    NavHost(nav, startDestination = Routes.LIST) {

        composable(Routes.LIST) {
            DishListScreen(
                ui = vm.uiState,
                onSearch = vm::onSearchChange,
                onClick = { nav.navigate(Routes.details(it)) },
                onToggleFilter = vm::toggleFilter,
                onChangeStatus = vm::changeStatus
            )
        }

        composable(
            Routes.DETAILS,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("id")!!

            DishDetailsScreen(
                dish = vm.getDetails(id),
                status = vm.uiState.statusMap[id] ?: DishStatus.WANT_TO_COOK,
                onChangeStatus = { vm.changeStatus(id) },
                onBack = { nav.navigateUp() }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishListScreen(
    ui: DishListUiState,
    onSearch: (String) -> Unit,
    onClick: (Int) -> Unit,
    onToggleFilter: () -> Unit,
    onChangeStatus: (Int) -> Unit
) {
    val cooked = ui.statusMap.values.count { it == DishStatus.COOKED }
    val cooking = ui.statusMap.values.count { it == DishStatus.COOKING }
    val want = ui.statusMap.size - cooked - cooking

    Scaffold(
        topBar = { TopAppBar(title = { Text("Recipes") }) }
    ) { padding ->

        Column(Modifier.padding(padding).padding(16.dp)) {

            OutlinedTextField(
                value = ui.searchQuery,
                onValueChange = onSearch,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Search") }
            )

            Spacer(Modifier.height(8.dp))

            Button(onClick = onToggleFilter) {
                Text("Filter: Want to cook")
            }

            Spacer(Modifier.height(8.dp))

            Text("Want: $want | Cooking: $cooking | Cooked: $cooked")

            Spacer(Modifier.height(16.dp))

            LazyColumn {
                items(ui.dishList) { dish ->
                    val status = ui.statusMap[dish.id] ?: DishStatus.WANT_TO_COOK

                    DishCard(
                        dish = dish,
                        status = status,
                        onClick = { onClick(dish.id) },
                        onChangeStatus = { onChangeStatus(dish.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun DishCard(
    dish: Dish,
    status: DishStatus,
    onClick: () -> Unit,
    onChangeStatus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(dish.dish, fontWeight = FontWeight.Bold)
            Text("Категория: ${dish.category}")
            Text("Сложность: ${dish.complexity}")
            Text("Статус: $status")
        }

        Button(onClick = onChangeStatus) {
            Text("Change")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishDetailsScreen(
    dish: DishDetails?,
    status: DishStatus,
    onChangeStatus: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Details") }) }
    ) { padding ->

        Column(Modifier.padding(padding).padding(16.dp)) {

            Button(onClick = onBack) {
                Text("Back")
            }

            Spacer(Modifier.height(16.dp))

            dish?.let {
                Text(it.dish, fontWeight = FontWeight.Bold)
                Text("Категория: ${it.category}")
                Text("Сложность: ${it.complexity}")
                Text("Ингредиенты: ${it.ingredients}")
                Text("Описание: ${it.description}")

                Spacer(Modifier.height(8.dp))

                Spacer(Modifier.height(8.dp))

                Text("Рецепт: ${it.recipe}")

                Text("Статус: $status")

                Button(onClick = onChangeStatus) {
                    Text("Change status")
                }


            }
        }
    }
}