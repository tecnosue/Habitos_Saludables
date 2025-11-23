package com.campusdigitalfp.habitossaludables.screens

import android.content.res.Configuration
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import com.campusdigitalfp.habitossaludables.R
import com.campusdigitalfp.habitossaludables.sampledata.SampleData
import com.campusdigitalfp.habitossaludables.sampledata.SampleData.habitSample
import com.campusdigitalfp.habitossaludables.ui.theme.HabitosSaludablesTheme

// CLASE DE DATOS (Necesita ID para la navegación)
data class Habito(val id: Int, val titulo:String, val descripcion: String)

@Composable
fun HabitListScreen(navController: NavHostController) {

    // 1. GESTIÓN DEL ESTADO DE LA LISTA DE HÁBITOS (Para que el borrado funcione)
    val habits = remember {
        mutableStateListOf<Habito>().apply { addAll(SampleData.habitSample) }
    }

    // 2. LÓGICA DE NAVEGACIÓN Y RESULTADOS (Para el Toast al volver)
    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    if (savedStateHandle != null) {
        val context = LocalContext.current
        val result by savedStateHandle.getLiveData<String>("key_result").observeAsState()
        result.let {
            LaunchedEffect(it) {
                if (it != null) {
                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                    savedStateHandle.remove<String>("key_result")
                }
            }
        }
    }

    // 3. LÓGICA DE SELECCIÓN (Modo de acción)
    val isActionMode = remember { mutableStateOf(false) }
    val selectedHabits = remember { mutableStateListOf<Habito>() }

    HabitosSaludablesTheme {
        Scaffold (topBar = {
            // Pasamos la lista mutable de hábitos al TopBar para el borrado
            BarraSuperiorComun(navController, false, isActionMode, selectedHabits, habits)
        }) { paddingValues ->

            // LLAMADA A VISTA LISTA HÁBITOS
            VistaListaHabitos(
                habitos = habits, // Usamos la lista de ESTADO
                paddingValues = paddingValues,
                navController = navController,
                isActionMode = isActionMode,
                selectedHabits = selectedHabits
            )

        }
    }
}

// -------------------------------------------------------------------------------------------------
// COMPONENTES DE VISTA
// -------------------------------------------------------------------------------------------------

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun VistaHabito(habito: Habito, onClick: () -> Unit, onLongClick: () -> Unit, isSelected: Boolean = false) {

    // NOTA: Se asume que has creado R.drawable.selected
    Row(
        modifier = Modifier.padding(all = 8.dp).combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Image(
            painter = painterResource(if (isSelected) R.drawable.selected  else  R.drawable.estilo_de_vida),
            contentDescription = "Icono estilo de vida",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        var isExpanded by remember { mutableStateOf(false) }
        val surfaceColor by animateColorAsState(
            if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            label = "AnimacionDeColor",
        )
        Column(modifier = Modifier.clickable { isExpanded = !isExpanded }) {
            Text(
                text = habito.titulo,
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                shape = MaterialTheme.shapes.medium,
                shadowElevation = 1.dp,
                color = surfaceColor,
                modifier = Modifier
                    .animateContentSize()
                    .padding(1.dp)
            ) {
                Text(
                    text = habito.descripcion,
                    modifier = Modifier.padding(4.dp),
                    maxLines = if (isExpanded) Int.MAX_VALUE else 1,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun VistaListaHabitos(
    habitos: List<Habito>,
    paddingValues: PaddingValues,
    navController: NavHostController,
    isActionMode: MutableState<Boolean>,
    selectedHabits: MutableList<Habito>
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            items(habitos) { habito ->

                val isSelected = selectedHabits.contains(habito)

                VistaHabito(
                    habito = habito,

                    onClick = {
                        if (isActionMode.value) {
                            // Clic en modo acción: selecciona/deselecciona
                            if (isSelected) {
                                selectedHabits.remove(habito)
                            } else {
                                selectedHabits.add(habito)
                            }
                            if (selectedHabits.isEmpty()) { // Desactiva si ya no hay nada seleccionado
                                isActionMode.value = false
                            }
                        } else {
                            // Clic normal: navega a detalles
                            navController.navigate("details/${habito.id}")
                        }
                    },

                    onLongClick = {
                        // Clic largo: activa el modo selección
                        isActionMode.value = true
                        if (!isSelected) {
                            selectedHabits.add(habito)
                        }
                    },
                    isSelected = isSelected
                )
            }
        }
        IrAcercaDe(navController = navController)
    }
}

@Composable
fun IrAcercaDe(navController: NavHostController) {
    Button(
        onClick = { navController.navigate("about") },
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text("Acerca de")
    }
}

// -------------------------------------------------------------------------------------------------
// BARRA SUPERIOR (Se añade aquí para que todo compile)
// -------------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperiorComun (
    navController: NavHostController,
    atras: Boolean = true,
    isActionMode: MutableState<Boolean>,
    selectedHabits: MutableList<Habito>,
    habits: MutableList<Habito> // La lista de estado para el borrado
) {
    TopAppBar (
        title = {
            if (isActionMode.value) {
                Text(text = "${selectedHabits.size} seleccionados")
            } else {
                Text(text = "Habitos Saludables")
            }
        },
        actions = {
            if (isActionMode.value) {
                IconButton(onClick = {
                    // Acción de eliminación
                    habits.removeAll(selectedHabits) // Opera sobre la lista de ESTADO
                    selectedHabits.clear()
                    isActionMode.value = false
                }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Borrar seleccionados"
                    )
                }
            }
        }
    )
}

// -------------------------------------------------------------------------------------------------
// PREVIEWS
// -------------------------------------------------------------------------------------------------

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewListaHabitos() {
    val isActionMode = remember { mutableStateOf(false) }
    val selectedHabits = remember { mutableStateListOf<Habito>() }

    HabitosSaludablesTheme {
        VistaListaHabitos(
            habitos = habitSample,
            paddingValues = PaddingValues(8.dp),
            navController = null as NavHostController,
            isActionMode = isActionMode,
            selectedHabits = selectedHabits
        )
    }
}

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    showBackground = true,
    name = "Dark Mode"
)
@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewVistaHabito() {
    HabitosSaludablesTheme {
        VistaHabito(Habito(id= 1,"Comer saludable", "Objetivo de comer saludable todos los días de la semana"), onClick = {}, onLongClick = {} )
    }
}

private fun NavController.Companion.navigate(string: String) {}