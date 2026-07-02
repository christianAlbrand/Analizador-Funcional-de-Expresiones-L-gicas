package com.example.analizadorfuncionaldeexpresioneslgicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BooleanAnalyzer()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooleanAnalyzer() {

    val values = remember { mutableStateListOf<Boolean>() }

    var selected by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }

    var results by remember { mutableStateOf<ResultData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                expanded = !expanded
            }
        ) {

            TextField(
                value = if (selected) "TRUE" else "FALSE",
                onValueChange = {},
                readOnly = true,
                label = { Text("Seleccionar valor") },
                modifier = Modifier.menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                DropdownMenuItem(
                    text = { Text("TRUE") },
                    onClick = {
                        selected = true
                        expanded = false
                    }
                )

                DropdownMenuItem(
                    text = { Text("FALSE") },
                    onClick = {
                        selected = false
                        expanded = false
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                values.add(selected)
            }
        ) {
            Text("Agregar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Lista de valores")

        LazyColumn(
            modifier = Modifier.height(180.dp)
        ) {
            items(values) { item ->
                Text(
                    text = if (item) "TRUE" else "FALSE",
                    modifier = Modifier.padding(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {

                if (values.isNotEmpty()) {

                    val trueCount = values.count { it }
                    val falseCount = values.count { !it }

                    val total = values.fold(0) { acc, _ -> acc + 1 }

                    val truePercent = trueCount * 100.0 / total
                    val falsePercent = falseCount * 100.0 / total

                    results = ResultData(
                        trueCount = trueCount,
                        falseCount = falseCount,
                        truePercent = truePercent,
                        falsePercent = falsePercent,
                        allTrue = values.all { it },
                        anyTrue = values.any { it },
                        noneTrue = values.none { it },
                        inverted = values.map { !it },
                        onlyTrue = values.filter { it },
                        onlyFalse = values.filter { !it }
                    )
                }
            }
        ) {
            Text("Analizar")
        }

        Spacer(modifier = Modifier.height(20.dp))

        results?.let { r ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text("Cantidad de TRUE: ${r.trueCount}")
                    Text("Cantidad de FALSE: ${r.falseCount}")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Porcentaje TRUE: %.2f %%".format(r.truePercent))
                    Text("Porcentaje FALSE: %.2f %%".format(r.falsePercent))

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("¿Todos son TRUE?: ${r.allTrue}")
                    Text("¿Existe al menos un TRUE?: ${r.anyTrue}")
                    Text("¿Ninguno es TRUE?: ${r.noneTrue}")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Invertidos (NOT)")
                    Text(
                        r.inverted.joinToString(", ") {
                            if (it) "TRUE" else "FALSE"
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Solo TRUE")
                    Text(
                        r.onlyTrue.joinToString(", ") {
                            if (it) "TRUE" else "FALSE"
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("Solo FALSE")
                    Text(
                        r.onlyFalse.joinToString(", ") {
                            if (it) "TRUE" else "FALSE"
                        }
                    )
                }
            }
        }
    }
}

data class ResultData(
    val trueCount: Int,
    val falseCount: Int,
    val truePercent: Double,
    val falsePercent: Double,
    val allTrue: Boolean,
    val anyTrue: Boolean,
    val noneTrue: Boolean,
    val inverted: List<Boolean>,
    val onlyTrue: List<Boolean>,
    val onlyFalse: List<Boolean>
)