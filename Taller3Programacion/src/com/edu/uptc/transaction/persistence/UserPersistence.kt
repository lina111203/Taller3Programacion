package com.edu.uptc.transaction.persistence

import com.edu.uptc.transaction.constants.CommonConstants
import com.edu.uptc.transaction.model.User
import java.io.File

class UserPersistence(var users: MutableList<User>, val pathFile: String) {

    fun loadFile() {
        val archivo = File(this.pathFile)
        if (!archivo.exists()) {
            users = mutableListOf()
            return
        }
        users = archivo.readLines().mapNotNull { User.fromLine(it, CommonConstants.SEPARATOR_FILE) }.toMutableList()
    }

    fun dumpFile() {
        val archivo = File(this.pathFile)
        val contenido = users.joinToString("\n") { it.toString() }
        archivo.parentFile?.mkdirs()
        archivo.writeText(contenido)
    }

    fun findByUsername(username: String): User? {
        return users.find { it.username.equals(username, ignoreCase = true) }
    }

    fun addUser(u: User): Boolean {
        if (findByUsername(u.username) != null) return false
        users.add(u)
        dumpFile()
        return true
    }

    fun removeUser(username: String): Boolean {
        val toRemove = findByUsername(username) ?: return false
        users.remove(toRemove)
        dumpFile()
        return true
    }

    fun updatePassword(username: String, newPassword: String): Boolean {
        val u = findByUsername(username) ?: return false
        u.password = newPassword
        dumpFile()
        return true
    }

    fun listUsers(): List<User> = users.toList()
}
