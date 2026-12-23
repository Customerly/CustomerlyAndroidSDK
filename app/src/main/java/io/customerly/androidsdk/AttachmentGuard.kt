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

    fun isAllowed(context: Context, uri: Uri): Boolean = when (uri.scheme?.lowercase()) {
        ContentResolver.SCHEME_CONTENT -> !isOwnProvider(context, uri)
        ContentResolver.SCHEME_FILE -> uri.path?.let { !isPrivateFile(File(it), privateRoots(context)) } ?: false
        else -> false
    }

    internal fun isPrivateFile(file: File, roots: List<File>): Boolean = try {
        val target = file.comparable()
        roots.any { target.startsWith(it.comparable()) }
    } catch (e: IOException) {
        true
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
        return SYSTEM_ROOTS + File(context.applicationInfo.dataDir) + externalRoots
    }
}
