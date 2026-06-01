package com.example.moodjourney.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.moodjourney.data.MoodEntry
import com.google.android.gms.location.LocationServices
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    entryId: Int,
    viewModel: MoodViewModel,
    entries: List<MoodEntry>,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = entryId != -1
    val existingEntry = if (isEditMode) viewModel.getEntryById(entryId, entries) else null

    var selectedMood by remember { mutableStateOf(existingEntry?.mood ?: "😊") }
    var noteText by remember { mutableStateOf(existingEntry?.note ?: "") }


    var latitude by remember { mutableStateOf(existingEntry?.latitude) }
    var longitude by remember { mutableStateOf(existingEntry?.longitude) }
    var imagePath by remember { mutableStateOf(existingEntry?.imagePath) }
    var bitmapPreview by remember { mutableStateOf<Bitmap?>(null) }

    val moods = listOf("😊 Super", "😐 Ok", "😢 Sad", "😡 Angry", "😴 Tired")


    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            bitmapPreview = bitmap
            imagePath = saveBitmapToInternalStorage(context, bitmap)
        }
    }


    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraLauncher.launch()
        }
    }


    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }


    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (fineGranted || coarseGranted) {
            @SuppressLint("MissingPermission")
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    if (location != null) {
                        latitude = location.latitude
                        longitude = location.longitude
                    }
                }
            } catch (e: SecurityException) {

            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Редактирай спомен" else "Добави спомен") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (noteText.isNotBlank()) {
                        val currentDate = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())

                        if (isEditMode && existingEntry != null) {
                            val updatedEntry = existingEntry.copy(
                                mood = selectedMood,
                                note = noteText,
                                dateTime = currentDate,
                                imagePath = imagePath,
                                latitude = latitude,
                                longitude = longitude
                            )
                            viewModel.update(updatedEntry)
                        } else {
                            val newEntry = MoodEntry(
                                mood = selectedMood,
                                note = noteText,
                                dateTime = currentDate,
                                imagePath = imagePath,
                                latitude = latitude,
                                longitude = longitude
                            )
                            viewModel.insert(newEntry)
                        }
                        onNavigateBack()
                    }
                }
            ) {
                Icon(Icons.Default.Check, contentDescription = "Запази")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Как се чувстваш днес?", style = MaterialTheme.typography.titleMedium)


            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                moods.forEach { moodItem ->
                    val emoji = moodItem.split(" ")[0]
                    val isSelected = selectedMood == emoji
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedMood = emoji },
                        label = { Text(moodItem) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }


            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Напиши нещо за този ден...") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                singleLine = false
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Button(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📸 Снимай")
                }


                Button(
                    onClick = {
                        locationPermissionLauncher.launch(
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                        )
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("📍 Локация")
                }
            }


            if (bitmapPreview != null) {
                Image(
                    bitmap = bitmapPreview!!.asImageBitmap(),
                    contentDescription = "Снимка преглед",
                    modifier = Modifier.size(120.dp).padding(8.dp)
                )
            } else if (imagePath != null) {
                Text("✅ Има прикачена снимка", color = MaterialTheme.colorScheme.primary)
            }

            if (latitude != null && longitude != null) {
                Text(
                    text = "📍 Координати: ${String.format(Locale.US, "%.4f", latitude)}, ${String.format(Locale.US, "%.4f", longitude)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}


private fun saveBitmapToInternalStorage(context: Context, bitmap: Bitmap): String {
    val filename = "mood_${UUID.randomUUID()}.jpg"
    val file = File(context.filesDir, filename)
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
    }
    return file.absolutePath
}