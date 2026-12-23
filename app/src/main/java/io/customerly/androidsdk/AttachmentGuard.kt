package io.customerly.androidsdk

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

/** WebView reads the picked files as the host app, so the result can't point to the host app's own storage. */
internal object AttachmentGuard {
    // Every app's internal storage lives under /data, reachable through several aliases of the same path.
    private val SYSTEM_ROOTS = listOf(File("/data"), File("/proc"))

    /** The uri to give to the WebView, or null when the file can't be attached. */
    fun checked(context: Context, uri: Uri): Uri? = when (uri.scheme?.lowercase()) {
        ContentResolver.SCHEME_CONTENT -> uri.takeUnless { isOwnProvider(context, it) }
        // The WebView resolves ".." before the symlinks, so the original path could lead it to another file.
        ContentResolver.SCHEME_FILE ->
            uri.path?.let { sharedFile(File(it), privateRoots(context)) }?.let(Uri::fromFile)
        else -> null
    }

    /** The resolved path of [file], or null when it is inside one of the private [roots]. */
    internal fun sharedFile(file: File, roots: List<File>): File? = try {
        val target = file.comparable()
        file.canonicalFile.takeUnless { roots.any { root -> target.startsWith(root.comparable()) } }
    } catch (e: IOException) {
        null
    }

    // Shared storage ignores the case of a path, and the canonical path keeps it as it was given.
    private fun File.comparable(): File = File(canonicalPath.lowercase())

    private fun isOwnProvider(context: Context, uri: Uri): Boolean {
        // The authority can carry a user id prefix, e.g. "10@com.example.provider".
        val authority = uri.authority?.substringAfterLast('@') ?: return true
        val provider = context.packageManager.resolveContentProvider(authority, 0)
        return provider?.packageName == context.packageName
    }

    private fun privateRoots(context: Context): List<File> {
        val externalRoots = context.getExternalFilesDirs(null).mapNotNull { it?.parentFile }
        val dataRoots = with(context.applicationInfo) { listOfNotNull(dataDir, deviceProtectedDataDir) }.map(::File)
        return SYSTEM_ROOTS + dataRoots + externalRoots
    }
}
