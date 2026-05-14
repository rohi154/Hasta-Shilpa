package com.hastashilpa.artisan.presentation.tracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hastashilpa.artisan.data.local.BatchEntity
import com.hastashilpa.artisan.data.local.DesignEntity
import com.hastashilpa.artisan.data.remote.GroqApi
import com.hastashilpa.artisan.data.remote.GroqRequest
import com.hastashilpa.artisan.data.remote.Message
import com.hastashilpa.artisan.data.repository.BatchRepo
import com.hastashilpa.artisan.data.repository.DesignRepo
import com.hastashilpa.artisan.utils.PriceCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
class TrackerViewModel @Inject constructor(
    private val designRepo: DesignRepo,
    private val batchRepo: BatchRepo,
    private val groqApi: GroqApi
) : ViewModel() {

    val designs = designRepo.getAllDesigns()

    private val _aiResult = MutableStateFlow<AiPricingResult?>(null)
    val aiResult: StateFlow<AiPricingResult?> = _aiResult

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun calculatePrice(
        productName: String, poles: Int, poleCost: Double,
        strips: Int, stripCost: Double, hours: Int
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val apiKey = com.hastashilpa.artisan.BuildConfig.GROQ_API_KEY
                if (apiKey.isBlank() || apiKey == "your_groq_key_here") {
                    // No valid API key — use local calculator
                    _aiResult.value = calculateLocally(productName, poles, poleCost, strips, stripCost, hours)
                } else {
                    // Try Groq API
                    try {
                        val prompt = """
                            You are a pricing assistant for a rural artisan in India who makes bamboo and cane products. Given:
                            - Product: $productName
                            - Bamboo poles used: $poles, cost per pole: ₹$poleCost
                            - Cane strips used: $strips, cost per strip: ₹$stripCost  
                            - Hours worked: $hours
                            - Assumed labor rate: ₹80/hour (rural India average)
                            Calculate: Total material cost, Labor cost, Suggested selling price (with 40% margin), and Premium price (for urban/export market with 80% margin). 
                            Respond ONLY in JSON format with keys: material_cost, labor_cost, suggested_price, premium_price, reasoning
                        """.trimIndent()

                        val request = GroqRequest(
                            model = "llama3-8b-8192",
                            messages = listOf(Message(role = "user", content = prompt))
                        )

                        val response = groqApi.getPriceSuggestion(request)
                        val jsonContent = response.choices.firstOrNull()?.message?.content ?: ""

                        val jsonStart = jsonContent.indexOf("{")
                        val jsonEnd = jsonContent.lastIndexOf("}")
                        if (jsonStart != -1 && jsonEnd != -1) {
                            val cleanJson = jsonContent.substring(jsonStart, jsonEnd + 1)
                            val jsonObject = org.json.JSONObject(cleanJson)
                            val result = AiPricingResult(
                                materialCost = jsonObject.optDouble("material_cost", 0.0),
                                laborCost = jsonObject.optDouble("labor_cost", 0.0),
                                suggestedPrice = jsonObject.optDouble("suggested_price", 0.0),
                                premiumPrice = jsonObject.optDouble("premium_price", 0.0),
                                reasoning = jsonObject.optString("reasoning", ""),
                                source = "AI (Groq)"
                            )
                            _aiResult.value = result
                            saveBatch(productName, poles, poleCost, strips, stripCost, hours, result.suggestedPrice)
                        } else {
                            // Fallback if JSON parse fails
                            _aiResult.value = calculateLocally(productName, poles, poleCost, strips, stripCost, hours)
                        }
                    } catch (apiEx: Exception) {
                        // API failed — silently fall back to local calculation
                        _aiResult.value = calculateLocally(productName, poles, poleCost, strips, stripCost, hours)
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An error occurred"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateLocally(
        productName: String, poles: Int, poleCost: Double,
        strips: Int, stripCost: Double, hours: Int
    ): AiPricingResult {
        val laborRate = 80.0
        val materialCost = (poles * poleCost) + (strips * stripCost)
        val laborCost = hours * laborRate
        val totalCost = materialCost + laborCost
        val suggestedPrice = totalCost * 1.40   // 40% margin
        val premiumPrice = totalCost * 1.80     // 80% margin

        viewModelScope.launch {
            saveBatch(productName, poles, poleCost, strips, stripCost, hours, suggestedPrice)
        }

        return AiPricingResult(
            materialCost = materialCost,
            laborCost = laborCost,
            suggestedPrice = Math.round(suggestedPrice).toDouble(),
            premiumPrice = Math.round(premiumPrice).toDouble(),
            reasoning = "Material cost: ₹${materialCost} (${poles} poles × ₹${poleCost} + ${strips} strips × ₹${stripCost}). " +
                        "Labor cost: ₹${laborCost} (${hours} hours × ₹${laborRate}/hr). " +
                        "Local price = total cost + 40% margin. Urban/export price = total cost + 80% margin.",
            source = "Local Calculator"
        )
    }

    private suspend fun saveBatch(
        productName: String, poles: Int, poleCost: Double,
        strips: Int, stripCost: Double, hours: Int, sellingPrice: Double
    ) {
        val totalCost = PriceCalculator.calculateTotalCost(poles, poleCost, strips, stripCost, hours, 80.0)
        batchRepo.insertBatch(
            BatchEntity(
                productName = productName,
                poles = poles,
                strips = strips,
                hours = hours,
                poleCost = poleCost,
                stripCost = stripCost,
                totalCost = totalCost,
                sellingPrice = sellingPrice
            )
        )
    }
}

data class AiPricingResult(
    val materialCost: Double,
    val laborCost: Double,
    val suggestedPrice: Double,
    val premiumPrice: Double,
    val reasoning: String,
    val source: String = "Local Calculator"
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    viewModel: TrackerViewModel = hiltViewModel()
) {
    val designs by viewModel.designs.collectAsState(initial = emptyList())
    val aiResult by viewModel.aiResult.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedDesign by remember { mutableStateOf<DesignEntity?>(null) }
    var expanded by remember { mutableStateOf(false) }

    var poles by remember { mutableStateOf("") }
    var poleCost by remember { mutableStateOf("") }
    var strips by remember { mutableStateOf("") }
    var stripCost by remember { mutableStateOf("") }
    var hours by remember { mutableStateOf("") }
    
    var showErrors by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(errorMessage) {
        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text("Material Tracker", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = selectedDesign?.name ?: "Select Product",
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    isError = showErrors && selectedDesign == null
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    designs.forEach { design ->
                        DropdownMenuItem(
                            text = { Text(design.name) },
                            onClick = {
                                selectedDesign = design
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = poles,
                    onValueChange = { poles = it },
                    label = { Text("Bamboo Poles") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    isError = showErrors && poles.isBlank()
                )
                OutlinedTextField(
                    value = poleCost,
                    onValueChange = { poleCost = it },
                    label = { Text("Cost/Pole (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    isError = showErrors && poleCost.isBlank()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = strips,
                    onValueChange = { strips = it },
                    label = { Text("Cane Strips") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    isError = showErrors && strips.isBlank()
                )
                OutlinedTextField(
                    value = stripCost,
                    onValueChange = { stripCost = it },
                    label = { Text("Cost/Strip (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    isError = showErrors && stripCost.isBlank()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = hours,
                onValueChange = { hours = it },
                label = { Text("Hours Worked") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                isError = showErrors && hours.isBlank()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (selectedDesign == null || poles.isBlank() || poleCost.isBlank() || strips.isBlank() || stripCost.isBlank() || hours.isBlank()) {
                        showErrors = true
                    } else {
                        showErrors = false
                        viewModel.calculatePrice(
                            productName = selectedDesign!!.name,
                            poles = poles.toIntOrNull() ?: 0,
                            poleCost = poleCost.toDoubleOrNull() ?: 0.0,
                            strips = strips.toIntOrNull() ?: 0,
                            stripCost = stripCost.toDoubleOrNull() ?: 0.0,
                            hours = hours.toIntOrNull() ?: 0
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Calculate Price")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            aiResult?.let { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Price Suggestion", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (result.source.contains("AI")) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = result.source,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("Material Cost: ₹${result.materialCost}")
                        Text("Labor Cost: ₹${result.laborCost}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Suggested Price (Local): ₹${result.suggestedPrice}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("Premium Price (Urban): ₹${result.premiumPrice}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                        
                        var showReasoning by remember { mutableStateOf(false) }
                        TextButton(onClick = { showReasoning = !showReasoning }) {
                            Text(if (showReasoning) "Hide Reasoning" else "Show Reasoning")
                        }
                        if (showReasoning) {
                            Text(result.reasoning, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
