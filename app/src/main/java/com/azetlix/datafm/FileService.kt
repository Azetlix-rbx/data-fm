package com.azetlix.datafm

import java.io.File
import kotlin.system.exitProcess

// Работает в процессе Shizuku (права shell), поэтому видит Android/data
class FileService : IFileService.Stub() {
    override fun destroy() { exitProcess(0) }

    override fun list(path: String): Array<String> =
        File(path).listFiles()
            ?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() }))
            ?.map { "${if (it.isDirectory) "d" else "f"}|${it.length()}|${it.name}" }
            ?.toTypedArray() ?: arrayOf("e|0|нет доступа")

    override fun copy(src: String, dstDir: String): Boolean = runCatching {
        val s = File(src)
        s.copyRecursively(File(dstDir, s.name), true)
    }.getOrDefault(false)

    override fun move(src: String, dstDir: String): Boolean = runCatching {
        val s = File(src)
        val t = File(dstDir, s.name)
        s.renameTo(t) || (s.copyRecursively(t, true) && s.deleteRecursively())
    }.getOrDefault(false)

    override fun delete(path: String): Boolean =
        runCatching { File(path).deleteRecursively() }.getOrDefault(false)

    override fun mkdir(path: String): Boolean =
        runCatching { File(path).mkdirs() }.getOrDefault(false)
}
