package com.edu.uptc.transaction.model

data class Cliente(
    val id: Int,
    var nombre: String,
    var correo: String,
    var telefono: String
) {
    override fun toString(): String {
        return "$id;${nombre};${correo};${telefono}"
    }

    companion object {
        fun fromLine(line: String, separator: String = ";"): Cliente? {
            val parts = line.split(separator).map { it.trim() }
            return if (parts.size >= 4) {
                val id = parts[0].toIntOrNull() ?: return null
                Cliente(id, parts[1], parts[2], parts[3])
            } else null
        }
    }
}
