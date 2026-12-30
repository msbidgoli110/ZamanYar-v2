package ir.forsat.app.ui.notes

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import ir.forsat.app.ui.theme.ForsatPalette
import ir.forsat.app.util.AudioRecorderHelper
import java.io.File

@Composable
fun NotesScreen(viewModel: NoteViewModel) {
    val context = LocalContext.current
    val notes by viewModel.notes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val recorder = remember { AudioRecorderHelper(context) }

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordedAudioPath by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var playingNoteId by remember { mutableStateOf<Long?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> if (uri != null) selectedImageUri = uri }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != null) {
            selectedImageUri = pendingCameraUri
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (recorder.startRecording() != null) isRecording = true
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val dir = File(context.filesDir, "note_images").apply { mkdirs() }
            val file = File(dir, "img_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }
    }

    DisposableEffect(Unit) {
        onDispose { recorder.stopPlayback() }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("یادداشت‌های صوتی و تصویری", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.updateSearch(it) },
            placeholder = { Text("جستجو در یادداشت‌ها...") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("عنوان (اختیاری)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = { Text("یادداشت خود را بنویسید...") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (recordedAudioPath != null || selectedImageUri != null) {
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (recordedAudioPath != null) {
                            AssistChip(
                                onClick = {},
                                label = { Text("صدا ضبط شد") },
                                leadingIcon = { Icon(Icons.Outlined.GraphicEq, null, Modifier.size(16.dp)) }
                            )
                        }
                        if (selectedImageUri != null) {
                            AssistChip(
                                onClick = {},
                                label = { Text("تصویر پیوست شد") },
                                leadingIcon = { Icon(Icons.Outlined.Image, null, Modifier.size(16.dp)) }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row {
                        IconButton(onClick = {
                            if (isRecording) {
                                recordedAudioPath = recorder.stopRecording()
                                isRecording = false
                            } else {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) {
                                    if (recorder.startRecording() != null) isRecording = true
                                } else {
                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            }
                        }) {
                            Icon(
                                if (isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                                contentDescription = "ضبط صدا",
                                tint = if (isRecording) ForsatPalette.CoralSoft else ForsatPalette.IndigoSoft
                            )
                        }
                        IconButton(onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val dir = File(context.filesDir, "note_images").apply { mkdirs() }
                                val file = File(dir, "img_${System.currentTimeMillis()}.jpg")
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                pendingCameraUri = uri
                                cameraLauncher.launch(uri)
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }) {
                            Icon(
                                Icons.Outlined.PhotoCamera,
                                contentDescription = "گرفتن عکس",
                                tint = ForsatPalette.TealPrimary
                            )
                        }
                        IconButton(onClick = { galleryPicker.launch("image/*") }) {
                            Icon(
                                Icons.Outlined.Image,
                                contentDescription = "انتخاب از گالری",
                                tint = ForsatPalette.SkyCalm
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (title.isNotBlank() || content.isNotBlank() || recordedAudioPath != null || selectedImageUri != null) {
                                viewModel.saveNote(title, content, recordedAudioPath, selectedImageUri?.toString())
                                title = ""
                                content = ""
                                recordedAudioPath = null
                                selectedImageUri = null
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ذخیره")
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            itemsIndexed(notes, key = { _, it -> it.id }) { idx, note ->
                val accent = ForsatPalette.accentAt(idx)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (note.isPinned) ForsatPalette.IndigoSoft.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.title.ifBlank { "یادداشت" },
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.togglePin(note) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    Icons.Outlined.PushPin,
                                    contentDescription = "سنجاق",
                                    tint = if (note.isPinned) ForsatPalette.IndigoSoft
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteNote(note) }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = "حذف",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        if (note.content.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = note.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (note.audioPath != null) {
                            Spacer(Modifier.height(6.dp))
                            val isPlaying = playingNoteId == note.id
                            AssistChip(
                                onClick = {
                                    if (isPlaying) {
                                        recorder.stopPlayback()
                                        playingNoteId = null
                                    } else {
                                        playingNoteId = note.id
                                        recorder.playAudio(note.audioPath) { playingNoteId = null }
                                    }
                                },
                                label = { Text(if (isPlaying) "توقف پخش صدا" else "پخش یادداشت صوتی") },
                                leadingIcon = {
                                    Icon(
                                        if (isPlaying) Icons.Outlined.Stop else Icons.Outlined.PlayArrow,
                                        null,
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                        }

                        if (note.imagePaths.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            AsyncImage(
                                model = Uri.parse(note.imagePaths),
                                contentDescription = "تصویر یادداشت",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(165.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                }
            }
        }
    }
}
