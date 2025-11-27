package com.ariel.tripapp.utils

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile

object UriUtils {
    /** Lee todo el contenido del URI y lo devuelve como ByteArray.
     * Devuelve null si ocurre algún error al abrir o leer el InputStream. */
    fun uriToByteArray(context: Context, uri: Uri): ByteArray? =
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }

    /** Extrae el nombre (filename) de un URI utilizando DocumentFile.
     * Si no se puede obtener el nombre, genera un nombre de archivo genérico con la marca de tiempo. */
    fun getFileName(context: Context, uri: Uri): String =
        DocumentFile.fromSingleUri(context, uri)?.name ?: "file_${System.currentTimeMillis()}"
}