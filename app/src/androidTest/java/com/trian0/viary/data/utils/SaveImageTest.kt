package com.trian0.viary.data.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SaveImageTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val created = mutableListOf<File>()

    @After
    fun cleanUp() = created.forEach { it.delete() }

    private fun photo(width: Int, height: Int, orientation: Int = ExifInterface.ORIENTATION_NORMAL): Uri {
        val file = File.createTempFile("source", ".jpg", context.cacheDir).also(created::add)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        // metade esquerda vermelha, para conferir o sentido da rotacao
        val pixels = IntArray(width * height) { if (it % width < width / 2) Color.RED else Color.BLUE }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        ExifInterface(file).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, orientation.toString())
            saveAttributes()
        }
        return Uri.fromFile(file)
    }

    private fun save(uri: Uri): Bitmap {
        val path = saveImageToInternalStorage(context, uri)!!
        created.add(File(path))
        return BitmapFactory.decodeFile(path)
    }

    @Test
    fun largePhotoIsReducedToTheLimit() {
        val saved = save(photo(4000, 3000))

        assertEquals(2048, saved.width)
        assertEquals(1536, saved.height)
    }

    @Test
    fun smallPhotoKeepsItsSize() {
        val saved = save(photo(800, 600))

        assertEquals(800, saved.width)
        assertEquals(600, saved.height)
    }

    @Test
    fun exifRotationIsAppliedToThePixels() {
        val saved = save(photo(4000, 3000, ExifInterface.ORIENTATION_ROTATE_90))

        assertEquals(1536, saved.width)
        assertEquals(2048, saved.height)
        // girando 90 graus no sentido horario, a metade esquerda vai para o topo
        assertTrue(Color.red(saved.getPixel(700, 100)) > 200)
        assertTrue(Color.blue(saved.getPixel(700, 1900)) > 200)
    }

    @Test
    fun twoPhotosSavedInARowDoNotShareTheFile() {
        val uri = photo(100, 100)
        val first = saveImageToInternalStorage(context, uri)!!.also { created.add(File(it)) }
        val second = saveImageToInternalStorage(context, uri)!!.also { created.add(File(it)) }

        assertNotEquals(first, second)
    }

    @Test
    fun unreadableFileReturnsNull() {
        val file = File.createTempFile("broken", ".jpg", context.cacheDir).also(created::add)
        file.writeText("isto nao e uma imagem")

        assertNull(saveImageToInternalStorage(context, Uri.fromFile(file)))
    }
}
