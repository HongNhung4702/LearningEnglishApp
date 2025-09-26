package com.example.englishlearningapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.englishlearningapp.data.entity.Vocabulary
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditVocabularyScreen(
    vocabulary: Vocabulary? = null,
    onSave: (Any) -> Unit,
    onNavigateBack: () -> Unit
) {
    var word by remember { mutableStateOf(vocabulary?.word ?: "") }
    var meaning by remember { mutableStateOf(vocabulary?.meaning ?: "") }
    var example by remember { mutableStateOf(vocabulary?.example ?: "") }
    var pronunciation by remember { mutableStateOf(vocabulary?.pronunciation ?: "") }
    var topic by remember { mutableStateOf(vocabulary?.topic ?: "") }

    var isBulkMode by remember { mutableStateOf(false) }
    var bulkText by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (vocabulary == null) "Add Vocabulary" else "Edit Vocabulary") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            if (isBulkMode) {
                                val entries = bulkText.lines()
                                    .mapNotNull { line ->
                                        val parts = line.split(",")
                                        if (parts.size >= 2) {
                                            Vocabulary(
                                                word = parts[0].trim(),
                                                meaning = parts[1].trim(),
                                                example = parts.getOrNull(2)?.trim().orEmpty(),
                                                pronunciation = parts.getOrNull(3)?.trim(),
                                                topic = parts.getOrNull(4)?.trim().orEmpty()
                                            )
                                        } else null
                                    }

                                if (entries.isNotEmpty()) {
                                    onSave(entries)
                                    snackbarHostState.showSnackbar("Saved ${entries.size} words")
                                    onNavigateBack()
                                } else {
                                    snackbarHostState.showSnackbar("No valid lines found")
                                }
                            }
                            else {
                                if (word.isNotBlank() && meaning.isNotBlank() && topic.isNotBlank()) {
                                    val newVocabulary = Vocabulary(
                                        id = vocabulary?.id ?: 0,
                                        word = word,
                                        meaning = meaning,
                                        example = example,
                                        pronunciation = pronunciation.takeIf { it.isNotBlank() },
                                        topic = topic
                                    )
                                    onSave(newVocabulary)
                                    snackbarHostState.showSnackbar("Vocabulary saved successfully")
                                    onNavigateBack()
                                } else {
                                    snackbarHostState.showSnackbar("Please fill in all required fields")
                                }
                            }
                        }

                    })
                    {
                        Icon(Icons.Default.Check, contentDescription = "Save")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Bulk Input Mode")
                Switch(checked = isBulkMode, onCheckedChange = { isBulkMode = it })
            }

            if (!isBulkMode) {
                OutlinedTextField(
                    value = word,
                    onValueChange = { word = it },
                    label = { Text("Word") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = word.isBlank()
                )

                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text("Meaning") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = meaning.isBlank()
                )

                OutlinedTextField(
                    value = example,
                    onValueChange = { example = it },
                    label = { Text("Example (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = pronunciation,
                    onValueChange = { pronunciation = it },
                    label = { Text("Pronunciation (Optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic") },
                    modifier = Modifier.fillMaxWidth(),
                    isError = topic.isBlank()
                )
            }
            else {
                OutlinedTextField(
                    value = bulkText,
                    onValueChange = { bulkText = it },
                    label = { Text("Enter multiple vocabularies") },
                    placeholder = {
                        Text("word,meaning,example,pronunciation,topic")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp),
                    singleLine = false,
                    maxLines = 15
                )
            }
        }
    }
}
