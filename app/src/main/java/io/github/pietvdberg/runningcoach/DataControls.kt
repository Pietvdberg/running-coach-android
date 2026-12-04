package io.github.pietvdberg.runningcoach

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction

@Composable
fun DataControls(coach: TrainingCoach, onReplaced: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var rawImport by remember { mutableStateOf<String?>(null) }
    var preview by remember { mutableStateOf<BackupPreview?>(null) }
    var delete by remember { mutableStateOf(false) }
    fun operation(action: suspend () -> Unit) {
        if (busy) return
        busy = true; error = null; message = null
        scope.launch {
            try { action() } catch (cancelled: CancellationException) { throw cancelled } catch (failure: Exception) { error = failure.message ?: "The operation could not complete." }
            finally { busy = false }
        }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) operation {
            withContext(Dispatchers.IO) {
                val raw = coach.exportBackup()
                checkNotNull(context.contentResolver.openOutputStream(uri, "wt")) { "The destination cannot be opened." }.use { it.write(raw.toByteArray(Charsets.UTF_8)) }
            }
            message = "Backup saved to the destination you selected. Keep that file private."
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) operation {
            val selected = withContext(Dispatchers.IO) {
                val bytes = ByteArrayOutputStream()
                checkNotNull(context.contentResolver.openInputStream(uri)) { "The selected file cannot be opened." }.use { input ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(bytes.size().toLong() + count <= coach.maxBackupBytes()) { "Backup exceeds the supported 64 MiB size." }
                        bytes.write(buffer, 0, count)
                    }
                }
                val raw = Charsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes.toByteArray())).toString()
                raw to coach.inspectBackup(raw)
            }
            rawImport = selected.first; preview = selected.second
        }
    }
    Text("Manual backup and data", style = MaterialTheme.typography.titleLarge)
    Text("Choose where to save a complete, versioned backup. Import replaces the current phone data after validation and confirmation. Automatic cloud/device backup stays disabled.")
    OutlinedButton(onClick = { export.launch("running-coach-${coach.today()}.coach-backup.json") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Export backup file") }
    OutlinedButton(onClick = { import.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Import backup file") }
    TextButton(onClick = { delete = true }, enabled = !busy) { Text("Delete all data") }
    message?.let { Text(it) }
    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    preview?.let { selected ->
        AlertDialog(onDismissRequest = { preview = null; rawImport = null }, title = { Text("Replace current phone data?") },
            text = { Text("${selected.goalLabel}\n${selected.workoutCount} workouts · ${selected.reportCount} reports · ${selected.reportRevisionCount} prior report revisions\n\nAll current profile, training, history and preferences will be replaced by this validated file. This is not a merge.") },
            confirmButton = { TextButton(onClick = {
                val raw = rawImport ?: return@TextButton; preview = null; rawImport = null
                operation { withContext(Dispatchers.IO) { coach.importBackup(raw, selected.fingerprint) }; onReplaced("Backup imported.") }
            }) { Text("Replace phone data") } },
            dismissButton = { TextButton(onClick = { preview = null; rawImport = null }) { Text("Cancel") } })
    }
    if (delete) AlertDialog(onDismissRequest = { delete = false }, title = { Text("Delete all phone data?") },
        text = { Text("This removes this app's profile, goals, plans, reports, history, preferences and pending reminders. Previously exported backup files remain at their chosen destinations.") },
        confirmButton = { TextButton(onClick = {
            delete = false
            operation { withContext(Dispatchers.IO) { coach.deleteAllData(true) }; onReplaced("All local app data deleted. Previously exported files remain at their chosen destinations.") }
        }) { Text("Confirm delete all") } }, dismissButton = { TextButton(onClick = { delete = false }) { Text("Cancel") } })
    if (busy) AlertDialog(onDismissRequest = {}, title = { Text("Processing backup or data change") }, text = { CircularProgressIndicator() }, confirmButton = {})
}
