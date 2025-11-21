package com.edu.uptc.transaction.persistence

import com.edu.uptc.transaction.model.Transaccion
import java.io.File

class TransaccionPersistence(private val filePath: String = "data/transacciones.txt") {

    fun save(transaccion: Transaccion) {
        File(filePath).appendText("${transaccion.id};${transaccion.clienteId};${transaccion.descripcion};${transaccion.valor}\n")
    }

    fun readAll(): MutableList<Transaccion> {
        val lista = mutableListOf<Transaccion>()
        val file = File(filePath)

        if (!file.exists()) return lista

        file.forEachLine { line ->
            val data = line.split(";")
            lista.add(
                Transaccion(
                    data[0].toInt(),
                    data[1].toInt(),
                    data[2],
                    data[3].toDouble()
                )
            )
        }
        return lista
    }

    fun writeAll(transacciones: List<Transaccion>) {
        File(filePath).writeText("")
        transacciones.forEach { save(it) }
    }
}
