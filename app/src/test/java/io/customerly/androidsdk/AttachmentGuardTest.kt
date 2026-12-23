package io.customerly.androidsdk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.file.Files

class AttachmentGuardTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val privateRoot by lazy { folder.newFolder("private") }
    private val sharedRoot by lazy { folder.newFolder("shared") }

    private fun isPrivate(file: File) = AttachmentGuard.sharedFile(file, listOf(privateRoot)) == null

    @Test
    fun `detects files inside a private root`() {
        assertTrue(isPrivate(File(privateRoot, "shared_prefs/session.xml")))
    }

    @Test
    fun `detects private files reached through parent segments`() {
        assertTrue(isPrivate(File(sharedRoot, "../private/session.xml")))
    }

    @Test
    fun `detects private files written with a different case`() {
        assertTrue(isPrivate(File(folder.root, "PRIVATE/session.xml")))
    }

    @Test
    fun `detects private files reached through a symlink`() {
        val target = File(privateRoot, "session.xml").apply { writeText("x") }
        val link = File(sharedRoot, "photo.jpg")
        Files.createSymbolicLink(link.toPath(), target.toPath())

        assertTrue(isPrivate(link))
    }

    @Test
    fun `returns the checked path when parent segments follow a symlink`() {
        val target = File(sharedRoot, "emulated/0").apply { mkdirs() }
        val link = File(folder.root, "sdcard")
        Files.createSymbolicLink(link.toPath(), target.toPath())

        val checked = AttachmentGuard.sharedFile(File(link, "../private/session.xml"), listOf(privateRoot))

        assertEquals(File(sharedRoot.canonicalFile, "emulated/private/session.xml"), checked)
    }

    @Test
    fun `accepts shared files, also when a root is only a name prefix`() {
        assertFalse(isPrivate(File(sharedRoot, "photo.jpg")))
        assertFalse(isPrivate(File(folder.root, "private-photos/photo.jpg")))
    }
}
