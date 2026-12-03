@file:OptIn(FlowPreview::class)

package com.innofy.flightecho.watcher

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import java.nio.file.FileSystems
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.StandardWatchEventKinds
import java.nio.file.WatchKey
import java.nio.file.WatchService
import java.nio.file.attribute.BasicFileAttributes
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Dosya sistemi olay türü.
 */
enum class FileWatchKind {
    CREATE,
    MODIFY,
    DELETE
}

/**
 * Dosya sistemi olay detayı.
 */
data class FileWatchEvent(
    val path: Path,
    val kind: FileWatchKind
)

/**
 * Belirtilen [rootPath] klasörünü izleyen ve dosya olaylarını yayınlayan bir [Flow] döndürür.
 *
 * @param rootPath İzlenecek dizin yolu.
 * @param recursive Alt klasörlerin de izlenip izlenmeyeceği (Varsayılan: true).
 */
fun watchDirectoryFlow(
    rootPath: Path,
    recursive: Boolean = true
): Flow<FileWatchEvent> = channelFlow {
    if (!Files.exists(rootPath)) return@channelFlow

    val watchService: WatchService = FileSystems.getDefault().newWatchService()
    val watchKeys = mutableMapOf<WatchKey, Path>()

    fun registerDirectory(dir: Path) {
        val key = dir.register(
            watchService,
            StandardWatchEventKinds.ENTRY_CREATE,
            StandardWatchEventKinds.ENTRY_DELETE,
            StandardWatchEventKinds.ENTRY_MODIFY
        )
        watchKeys[key] = dir
    }

    fun registerAll(start: Path) {
        runCatching {
            if (recursive) {
                Files.walkFileTree(start, object : SimpleFileVisitor<Path>() {
                    override fun preVisitDirectory(
                        dir: Path,
                        attrs: BasicFileAttributes
                    ): FileVisitResult {
                        registerDirectory(dir)
                        return FileVisitResult.CONTINUE
                    }
                })
            } else {
                registerDirectory(start)
            }
        }
    }

    registerAll(rootPath)

    try {
        while (true) {
            val key = watchService.take()
            val dir = watchKeys[key]

            if (dir != null) {
                for (event in key.pollEvents()) {
                    val kind = event.kind()
                    if (kind == StandardWatchEventKinds.OVERFLOW) continue

                    @Suppress("UNCHECKED_CAST")
                    val ev = event as java.nio.file.WatchEvent<Path>
                    val child = dir.resolve(ev.context())

                    val watchKind = when (kind) {
                        StandardWatchEventKinds.ENTRY_CREATE -> FileWatchKind.CREATE
                        StandardWatchEventKinds.ENTRY_DELETE -> FileWatchKind.DELETE
                        StandardWatchEventKinds.ENTRY_MODIFY -> FileWatchKind.MODIFY
                        else -> continue
                    }

                    // Yeni bir klasör oluşturulduysa ve recursive aktifse onu da izlemeye ekle
                    if (recursive && kind == StandardWatchEventKinds.ENTRY_CREATE && Files.isDirectory(
                            child
                        )
                    ) {
                        registerAll(child)
                    }

                    send(FileWatchEvent(child, watchKind))
                }
            }

            val valid = key.reset()
            if (!valid) {
                watchKeys.remove(key)
                if (watchKeys.isEmpty()) break
            }
        }
    } catch (e: Exception) {
        // Scope iptal edildiğinde veya WatchService kapatıldığında temiz çıkar
    } finally {
        runCatching { watchService.close() }
    }
}

/**
 * Herhangi bir [Path] (klasör) üzerinde dosya değişikliklerini izlemeyi başlatan uzantı fonksiyonu.
 *
 * @param scope İzleme coroutine'inin çalışacağı scope.
 * @param debounceMs Değişiklik olaylarını birleştirmek için ms cinsinden süre (Varsayılan: 500ms). 0 verilirse debounce yapılmaz.
 * @param recursive Alt klasörlerin de izlenip izlenmeyeceği (Varsayılan: true).
 * @param onChange Değişiklik algılandığında çalışacak callback.
 */
fun Path.watch(
    scope: CoroutineScope,
    debounce: Duration = 500.milliseconds,
    recursive: Boolean = true,
    onChange: suspend (FileWatchEvent) -> Unit
): Job {
    return scope.launch(Dispatchers.IO) {
        val flow = watchDirectoryFlow(this@watch, recursive)
        val targetFlow = if (debounce > Duration.ZERO) flow.debounce(debounce) else flow
        targetFlow.collectLatest { event ->
            onChange(event)
        }
    }
}

/**
 * Herhangi bir [Path] üzerinde sadece değişiklik bildirimi (herhangi bir dosya değiştiğinde) almak için basit uzantı fonksiyonu.
 */
fun Path.watchSimple(
    scope: CoroutineScope,
    debounce: Duration = 500.milliseconds,
    recursive: Boolean = true,
    onChange: suspend () -> Unit
): Job {
    return watch(scope, debounce, recursive) {
        onChange()
    }
}

/**
 * [CoroutineScope] üzerinden herhangi bir [Path] klasörünü izlemek için yardımcı fonksiyon.
 */
fun watchDirectory(
    path: Path,
    scope: CoroutineScope,
    debounce: Duration = 500.milliseconds,
    recursive: Boolean = true,
    onChange: suspend () -> Unit
): Job {
    return path.watchSimple(scope, debounce, recursive, onChange)
}
