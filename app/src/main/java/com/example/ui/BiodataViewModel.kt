package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.util.BiodataPdfGenerator
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BiodataUiState(
  val showSplash: Boolean = true,
  val photoBitmap: Bitmap? = null,
  val isGeneratingPdf: Boolean = false,
  val messageRes: Int? = null,
)

class BiodataViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(BiodataUiState())
  val uiState: StateFlow<BiodataUiState> = _uiState.asStateFlow()

  private var initializedPhoto = false

  init {
    viewModelScope.launch {
      delay(1100L)
      _uiState.update { it.copy(showSplash = false) }
    }
  }

  fun loadSavedPhotoIfNeeded(context: Context) {
    if (initializedPhoto) return
    initializedPhoto = true
    val appContext = context.applicationContext
    viewModelScope.launch {
      val loaded =
        withContext(Dispatchers.IO) {
          val file = File(appContext.filesDir, GROOM_PHOTO_FILENAME)
          if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
        }
      if (loaded != null) {
        _uiState.update { it.copy(photoBitmap = loaded) }
      }
    }
  }

  fun importPhotoFromUri(context: Context, uri: Uri) {
    val appContext = context.applicationContext
    viewModelScope.launch {
      val bitmap =
        withContext(Dispatchers.IO) {
          runCatching {
              val decoded = decodeScaledBitmap(appContext, uri)
              if (decoded != null) {
                val targetFile = File(appContext.filesDir, GROOM_PHOTO_FILENAME)
                FileOutputStream(targetFile).use { fos ->
                  decoded.compress(Bitmap.CompressFormat.JPEG, 92, fos)
                }
              }
              decoded
            }
            .getOrNull()
        }
      if (bitmap != null) {
        _uiState.update {
          it.copy(photoBitmap = bitmap, messageRes = R.string.msg_photo_updated)
        }
      } else {
        _uiState.update { it.copy(messageRes = R.string.msg_photo_error) }
      }
    }
  }

  fun removePhoto(context: Context) {
    val appContext = context.applicationContext
    viewModelScope.launch {
      withContext(Dispatchers.IO) {
        val file = File(appContext.filesDir, GROOM_PHOTO_FILENAME)
        if (file.exists()) file.delete()
      }
      _uiState.update { it.copy(photoBitmap = null, messageRes = R.string.msg_photo_removed) }
    }
  }

  fun savePdfToUri(context: Context, destinationUri: Uri) {
    val appContext = context.applicationContext
    val photo = _uiState.value.photoBitmap
    viewModelScope.launch {
      _uiState.update { it.copy(isGeneratingPdf = true) }
      val success =
        withContext(Dispatchers.IO) {
          runCatching {
              appContext.contentResolver.openOutputStream(destinationUri)?.use { out ->
                BiodataPdfGenerator.writePdfToOutputStream(appContext, photo, out)
              } ?: error("Cannot open output stream")
            }
            .isSuccess
        }
      _uiState.update {
        it.copy(
          isGeneratingPdf = false,
          messageRes = if (success) R.string.msg_pdf_saved else R.string.msg_pdf_error,
        )
      }
    }
  }

  fun prepareSharePdf(context: Context, onReady: (Uri) -> Unit) {
    val appContext = context.applicationContext
    val photo = _uiState.value.photoBitmap
    viewModelScope.launch {
      _uiState.update { it.copy(isGeneratingPdf = true) }
      val uri =
        withContext(Dispatchers.IO) {
          runCatching { BiodataPdfGenerator.createShareablePdfUri(appContext, photo) }.getOrNull()
        }
      _uiState.update { it.copy(isGeneratingPdf = false) }
      if (uri != null) {
        onReady(uri)
      } else {
        _uiState.update { it.copy(messageRes = R.string.msg_pdf_error) }
      }
    }
  }

  fun showMessage(resId: Int) {
    _uiState.update { it.copy(messageRes = resId) }
  }

  fun clearMessage() {
    _uiState.update { it.copy(messageRes = null) }
  }

  private fun decodeScaledBitmap(context: Context, uri: Uri): Bitmap? {
    val maxDim = 1024
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
      val source = ImageDecoder.createSource(context.contentResolver, uri)
      ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        val w = info.size.width
        val h = info.size.height
        if (w > maxDim || h > maxDim) {
          val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
          decoder.setTargetSize(
            (w * scale).toInt().coerceAtLeast(1),
            (h * scale).toInt().coerceAtLeast(1),
          )
        }
        decoder.isMutableRequired = false
      }
    } else {
      val raw =
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
        } ?: return null
      if (raw.width <= maxDim && raw.height <= maxDim) {
        raw
      } else {
        val scale = maxDim.toFloat() / maxOf(raw.width, raw.height).toFloat()
        val scaled =
          Bitmap.createScaledBitmap(
            raw,
            (raw.width * scale).toInt().coerceAtLeast(1),
            (raw.height * scale).toInt().coerceAtLeast(1),
            true,
          )
        raw.recycle()
        scaled
      }
    }
  }

  companion object {
    private const val GROOM_PHOTO_FILENAME = "groom_photo.jpg"
  }
}
