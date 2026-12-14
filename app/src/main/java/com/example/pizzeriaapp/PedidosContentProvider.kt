package com.example.pizzeriaapp

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.example.pizzeriaapp.model.Pedido
import com.example.pizzeriaapp.model.PedidoRegistrado
import java.io.File
import java.io.FileNotFoundException
import java.util.UUID

class PedidosContentProvider : ContentProvider() {

    companion object {

        private const val DIRECTORIO =
            "exportaciones_pedidos"

        const val TIPO_MIME = "text/csv"

        // =====================================
        // EXPORTACIÓN ORIGINAL
        // =====================================

        fun crearExportacion(

            context: Context,

            pedidos: List<Pedido>

        ): Uri {

            val contenido = buildString {

                appendLine("ID,Cantidad,Estado")

                pedidos.forEach { pedido ->

                    appendLine(

                        "${pedido.id}," +
                                "${pedido.cantidadPizzas}," +
                                "\"${pedido.estado}\""
                    )
                }
            }

            return crearArchivo(context, contenido)
        }

        // =====================================
        // EXPORTACIÓN DE FIRESTORE
        // =====================================

        fun crearExportacionPersistente(

            context: Context,

            pedidos: List<PedidoRegistrado>

        ): Uri {

            val contenido = buildString {

                appendLine("ID,Tipo,Tamano,Cantidad,Estado")

                pedidos.forEach { pedido ->

                    appendLine(

                        listOf(

                            escaparCSV(pedido.id),

                            escaparCSV(pedido.tipoPizza),

                            escaparCSV(pedido.tamano),

                            pedido.cantidad.toString(),

                            escaparCSV(pedido.estado)

                        ).joinToString(",")
                    )
                }
            }

            return crearArchivo(context, contenido)
        }

        private fun escaparCSV(valor: String): String {

            val texto = valor.replace("\"", "\"\"")

            return "\"$texto\""
        }

        // =====================================
        // GENERACIÓN DEL ARCHIVO
        // =====================================

        private fun crearArchivo(

            context: Context,

            contenido: String

        ): Uri {

            val directorio = File(

                context.cacheDir,

                DIRECTORIO
            )

            directorio.mkdirs()

            val nombreArchivo =
                "${UUID.randomUUID()}.csv"

            val archivo = File(

                directorio,

                nombreArchivo
            )

            archivo.writeText(

                contenido,

                Charsets.UTF_8
            )

            return Uri.Builder()

                .scheme("content")

                .authority("${context.packageName}.pedidos")

                .appendPath("exportaciones")

                .appendPath(nombreArchivo)

                .build()
        }
    }

    override fun onCreate(): Boolean {

        return true
    }

    // =====================================
    // VALIDACIÓN DE URI
    // =====================================

    private fun obtenerArchivo(uri: Uri): File {

        val segmentos = uri.pathSegments

        if (

            segmentos.size != 2 ||

            segmentos[0] != "exportaciones" ||

            !segmentos[1].matches(

                Regex("[0-9a-f-]{36}\\.csv")
            )

        ) {

            throw FileNotFoundException("URI no válida.")
        }

        val directorio = File(

            requireNotNull(context).cacheDir,

            DIRECTORIO
        )

        val archivo = File(

            directorio,

            segmentos[1]
        )

        if (!archivo.isFile) {

            throw FileNotFoundException(
                "Exportación no disponible."
            )
        }

        return archivo
    }

    override fun getType(uri: Uri): String {

        return TIPO_MIME
    }

    // =====================================
    // INFORMACIÓN DEL ARCHIVO
    // =====================================

    override fun query(

        uri: Uri,

        projection: Array<out String>?,

        selection: String?,

        selectionArgs: Array<out String>?,

        sortOrder: String?

    ): Cursor {

        val archivo = obtenerArchivo(uri)

        val columnas = projection ?: arrayOf(

            OpenableColumns.DISPLAY_NAME,

            OpenableColumns.SIZE
        )

        val cursor = MatrixCursor(columnas)

        val valores = columnas.map { columna ->

            when (columna) {

                OpenableColumns.DISPLAY_NAME ->
                    "pedidos.csv"

                OpenableColumns.SIZE ->
                    archivo.length()

                else -> null
            }
        }

        cursor.addRow(valores.toTypedArray())

        return cursor
    }

    // =====================================
    // ACCESO DE SOLO LECTURA
    // =====================================

    override fun openFile(

        uri: Uri,

        mode: String

    ): ParcelFileDescriptor {

        if (mode != "r") {

            throw SecurityException(

                "El proveedor es de solo lectura."
            )
        }

        return ParcelFileDescriptor.open(

            obtenerArchivo(uri),

            ParcelFileDescriptor.MODE_READ_ONLY
        )
    }

    override fun insert(

        uri: Uri,

        values: ContentValues?

    ): Uri? {

        throw UnsupportedOperationException(

            "Operación no permitida."
        )
    }

    override fun update(

        uri: Uri,

        values: ContentValues?,

        selection: String?,

        selectionArgs: Array<out String>?

    ): Int {

        throw UnsupportedOperationException(

            "Operación no permitida."
        )
    }

    override fun delete(

        uri: Uri,

        selection: String?,

        selectionArgs: Array<out String>?

    ): Int {

        throw UnsupportedOperationException(

            "Operación no permitida."
        )
    }
}