package io.github.pietvdberg.runningcoach

import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING

interface StateStore {
    fun read(): String?
    fun write(value: String)
}

/** Local JVM persistence adapter; Android uses its own transactional adapter. */
class FileStateStore(private val path: Path) : StateStore {
    override fun read(): String? = if (Files.exists(path)) String(Files.readAllBytes(path), Charsets.UTF_8) else null

    override fun write(value: String) {
        Files.createDirectories(path.toAbsolutePath().parent)
        val temporary = Files.createTempFile(path.toAbsolutePath().parent, "coach-", ".tmp")
        try {
            Files.write(temporary, value.toByteArray(Charsets.UTF_8))
            try {
                Files.move(temporary, path, ATOMIC_MOVE, REPLACE_EXISTING)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temporary, path, REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(temporary)
        }
    }
}
