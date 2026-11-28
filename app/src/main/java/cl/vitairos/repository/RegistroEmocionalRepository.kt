package cl.vitairos.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import cl.vitairos.model.Emocion
import cl.vitairos.model.EntradaEmocional
import cl.vitairos.model.RegistroEmocional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface DiarioEmocional {
    suspend fun listar(): List<RegistroEmocional>
    suspend fun guardar(anterior: RegistroEmocional?, entrada: EntradaEmocional): RegistroEmocional
    suspend fun eliminar(id: Long): Boolean
}

class RegistroEmocionalRepository(context: Context, correo: String) : DiarioEmocional {
    private val app = context.applicationContext
    private val cuenta = correo.trim().lowercase()

    init { require(cuenta.isNotEmpty()) }

    override suspend fun listar(): List<RegistroEmocional> = operar { helper ->
        helper.readableDatabase.query(
            TABLA, arrayOf("id", "emocion", "intensidad", "nota", "fecha"),
            "cuenta = ?", arrayOf(cuenta), null, null, "fecha DESC, id DESC"
        ).use { cursor ->
            buildList {
                while (cursor.moveToNext()) {
                    add(RegistroEmocional(
                        cursor.getLong(0), Emocion.valueOf(cursor.getString(1)),
                        cursor.getInt(2), cursor.getString(3), cursor.getLong(4)
                    ))
                }
            }
        }
    }

    override suspend fun guardar(anterior: RegistroEmocional?, entrada: EntradaEmocional): RegistroEmocional =
        operar { helper ->
            val valores = ContentValues().apply {
                put("emocion", entrada.emocion.name)
                put("intensidad", entrada.intensidad)
                put("nota", entrada.nota)
            }
            val db = helper.writableDatabase
            if (anterior == null) {
                val fecha = System.currentTimeMillis()
                valores.put("fecha", fecha)
                valores.put("cuenta", cuenta)
                val id = db.insertOrThrow(TABLA, null, valores)
                RegistroEmocional(id, entrada.emocion, entrada.intensidad, entrada.nota, fecha)
            } else {
                check(db.update(TABLA, valores, "id = ? AND cuenta = ?", arrayOf(anterior.id.toString(), cuenta)) == 1)
                anterior.copy(emocion = entrada.emocion, intensidad = entrada.intensidad, nota = entrada.nota)
            }
        }

    override suspend fun eliminar(id: Long): Boolean = operar { helper ->
        helper.writableDatabase.delete(TABLA, "id = ? AND cuenta = ?", arrayOf(id.toString(), cuenta)) == 1
    }

    private suspend fun <T> operar(accion: (BaseEmocional) -> T): T = withContext(Dispatchers.IO) {
        BaseEmocional(app).use(accion)
    }

    private class BaseEmocional(context: Context) : SQLiteOpenHelper(context, "vitairos_emociones.db", null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE registro_emocional (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    cuenta TEXT NOT NULL,
                    emocion TEXT NOT NULL,
                    intensidad INTEGER NOT NULL CHECK (intensidad BETWEEN 1 AND 5),
                    nota TEXT NOT NULL CHECK (length(nota) <= 500),
                    fecha INTEGER NOT NULL
                )
            """.trimIndent())
            db.execSQL("CREATE INDEX registro_cuenta_fecha ON registro_emocional(cuenta, fecha DESC)")
        }

        override fun onUpgrade(db: SQLiteDatabase, anterior: Int, nueva: Int) {
            error("Falta migración del diario emocional de la versión $anterior a $nueva")
        }
    }

    private companion object { const val TABLA = "registro_emocional" }
}
