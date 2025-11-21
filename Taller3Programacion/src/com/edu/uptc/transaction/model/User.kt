package com.edu.uptc.transaction.model

data class User(
    val username: String,
    var password: String,
    val questionSecurity: String,
    var answerSecurity: String
) {
    override fun toString(): String {
        return "$username;${password};${questionSecurity};${answerSecurity}"
    }

    companion object {
        fun fromLine(line: String, separator: String = ";"): User? {
            val parts = line.split(separator).map { it.trim() }
            return if (parts.size >= 4) {
                User(parts[0], parts[1], parts[2], parts[3])
            } else null
        }
    }
}
