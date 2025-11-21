package com.edu.uptc.transaction.persistence

import com.edu.uptc.transaction.constants.CommonConstants
import com.edu.uptc.transaction.model.Cliente
import com.edu.uptc.transaction.utils.binarySearch
import java.io.File

class ClientePersistence(var clientes: MutableList<Cliente>, val pathFile: String) {

    fun loadFile() {
        val archivo = File(this.pathFile)
        if (!archivo.exists()) {
            clientes = mutableListOf()
            return
        }
        clientes = archivo.readLines().mapNotNull { Cliente.fromLine(it, CommonConstants.SEPARATOR_FILE) }.toMutableList()
        clientes.sortBy { it.id } // importante para búsqueda binaria
    }

    fun dumpFile() {
        val archivo = File(this.pathFile)
        val contenido = clientes.joinToString("\n") { it.toString() }
        archivo.parentFile?.mkdirs()
        archivo.writeText(contenido)
    }

    // Búsqueda binaria
    fun findById(id: Int): Cliente? {
        clientes.sortBy { it.id } // asegurar orden
        return binarySearch(clientes, id) { it.id }
    }


    fun addCliente(c: Cliente): Boolean {
        if (findById(c.id) != null) return false
        clientes.add(c)
        clientes.sortBy { it.id }
        dumpFile()
        return true
    }

    fun updateCliente(id: Int, nombre: String?, correo: String?, telefono: String?): Boolean {
        clientes.sortBy { it.id }
        val cliente = binarySearch(clientes, id) { it.id } ?: return false

        if (!nombre.isNullOrBlank()) cliente.nombre = nombre
        if (!correo.isNullOrBlank()) cliente.correo = correo
        if (!telefono.isNullOrBlank()) cliente.telefono = telefono

        dumpFile()
        return true
    }

    fun deleteCliente(id: Int): Boolean {
        clientes.sortBy { it.id }
        val cliente = binarySearch(clientes, id) { it.id } ?: return false

        clientes.remove(cliente)
        dumpFile()
        return true
    }

    fun listClientes(): List<Cliente> = clientes.toList()
}
