package com.example.rrhh_kotlin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.rrhh_kotlin.ui.theme.RRHHkotlinTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RRHHkotlinTheme {
                AppScaffold(onExit = { finishAffinity() })
            }
        }
    }
}

/* =====================  CÁLCULOS  ===================== */

data class SalaryResult(
    val inss: Double,
    val ir: Double,
    val totalDeduccion: Double,
    val salarioNeto: Double
)

fun calculateINSS(salary: Double): Double = salary * 0.07

fun calculateIR(salary: Double, inss: Double): Double {
    val netMonthly = salary - inss
    val netAnnual = netMonthly * 12
    val irAnual = when {
        netAnnual <= 100_000 -> 0.0
        netAnnual <= 200_000 -> (netAnnual - 100_000) * 0.15
        netAnnual <= 350_000 -> 15_000 + (netAnnual - 200_000) * 0.20
        netAnnual <= 500_000 -> 45_000 + (netAnnual - 350_000) * 0.25
        else -> 82_500 + (netAnnual - 500_000) * 0.30
    }
    return irAnual / 12
}

fun calculateSalary(nombre: String, salario: Double): SalaryResult? {
    if (nombre.isBlank() || salario <= 0) return null
    val inss = calculateINSS(salario)
    val ir = calculateIR(salario, inss)
    val total = inss + ir
    val neto = salario - total
    return SalaryResult(inss, ir, total, neto)
}

/* =====================  UI  ===================== */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(onExit: () -> Unit) {
    val scroll = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Cálculo de Ingresos", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "RRHH • Nómina mensual",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    TextButton(onClick = onExit) {
                        Icon(Icons.Default.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Salir")
                    }
                }
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scroll),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HeaderCard()
                    RRHHForm()
                    HelpCard()
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun HeaderCard() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                "Ingrese los datos del colaborador",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Calcularemos INSS, IR, deducciones totales y salario neto automáticamente.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RRHHForm(modifier: Modifier = Modifier) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var salarioInput by rememberSaveable { mutableStateOf("") }
    var result by remember { mutableStateOf<SalaryResult?>(null) }
    var nombreError by remember { mutableStateOf<String?>(null) }
    var salarioError by remember { mutableStateOf<String?>(null) }

    val focus = LocalFocusManager.current
    val currency = remember { NumberFormat.getCurrencyInstance(Locale("es", "NI")) }

    fun limpiar() {
        nombre = ""
        salarioInput = ""
        result = null
        nombreError = null
        salarioError = null
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
                .animateContentSize(
                    animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            OutlinedTextField(
                value = nombre,
                onValueChange = {
                    nombre = it
                    if (it.isNotBlank()) nombreError = null
                },
                label = { Text("Nombre completo") },
                singleLine = true,
                isError = nombreError != null,
                supportingText = {
                    if (nombreError != null) Text(nombreError!!, color = MaterialTheme.colorScheme.error)
                    else Text("Ej.: María López", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
            )

            OutlinedTextField(
                value = salarioInput,
                onValueChange = { input ->
                    // Permite solo números y un punto decimal
                    if (input.isEmpty() || input.matches(Regex("""\d*([.]\d{0,2})?"""))) {
                        salarioInput = input
                        if (input.isNotBlank()) salarioError = null
                    }
                },
                label = { Text("Salario mensual") },
                placeholder = { Text("Ej.: 15000.00") },
                singleLine = true,
                isError = salarioError != null,
                supportingText = {
                    if (salarioError != null) Text(salarioError!!, color = MaterialTheme.colorScheme.error)
                    else Text("Monto en córdobas", color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focus.clearFocus()
                        // Dispara cálculo al presionar Done
                        calcular(nombre, salarioInput)?.let { (res, eNombre, eSalario) ->
                            result = res
                            nombreError = eNombre
                            salarioError = eSalario
                        }
                    }
                ),
                trailingIcon = {
                    Icon(imageVector = Icons.Default.Calculate, contentDescription = null)
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        focus.clearFocus()
                        calcular(nombre, salarioInput)?.let { (res, eNombre, eSalario) ->
                            result = res
                            nombreError = eNombre
                            salarioError = eSalario
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Calculate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Calcular")
                }
                OutlinedButton(
                    onClick = { limpiar() },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Limpiar")
                }
            }

            if (result != null) {
                Divider()
                ResultCard(result = result!!, currency = currency)
            }
        }
    }
}

@Composable
private fun ResultCard(result: SalaryResult, currency: NumberFormat) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

        Text(
            "Resultados",
            style = MaterialTheme.typography.titleMedium
        )

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RowLine(label = "INSS (7%)", value = currency.format(result.inss))
                RowLine(label = "IR mensual", value = currency.format(result.ir))
                RowLine(label = "Total deducción", value = currency.format(result.totalDeduccion))
                Divider(Modifier.padding(vertical = 8.dp))
                RowLine(
                    label = "Salario neto",
                    value = currency.format(result.salarioNeto),
                    emphasize = true
                )
            }
        }

        AssistChip(
            onClick = {},
            label = { Text("Desglose mensual") }
        )
    }
}

@Composable
private fun RowLine(label: String, value: String, emphasize: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (emphasize) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium)
        Text(
            value,
            textAlign = TextAlign.End,
            style = if (emphasize) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasize) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun HelpCard() {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.elevatedCardColors()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("¿Cómo usar?", style = MaterialTheme.typography.titleSmall)
            Text("1) Escriba el nombre y el salario mensual.", style = MaterialTheme.typography.bodyMedium)
            Text("2) Presione «Calcular» o la tecla Done del teclado.", style = MaterialTheme.typography.bodyMedium)
            Text("3) «Limpiar» borra los campos y resultados.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/* ============= Helpers de validación/acción ============= */

@Composable
private fun calcular(
    nombre: String,
    salarioInput: String
): Triple<SalaryResult?, String?, String?>? {
    val salario = salarioInput.toDoubleOrNull()
    var eNombre: String? = null
    var eSalario: String? = null

    if (nombre.isBlank()) eNombre = "Ingrese el nombre completo."
    if (salario == null || salario <= 0) eSalario = "Ingrese un salario válido (ej.: 15000.00)."

    val res = if (eNombre == null && eSalario == null) calculateSalary(nombre, salario!!) else null
    return Triple(res, eNombre, eSalario)
}
