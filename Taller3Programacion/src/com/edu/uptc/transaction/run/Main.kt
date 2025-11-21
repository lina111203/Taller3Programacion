package com.edu.uptc.transaction.run

import com.edu.uptc.transaction.model.Cliente
import com.edu.uptc.transaction.model.User
import com.edu.uptc.transaction.persistence.ClientePersistence
import com.edu.uptc.transaction.persistence.UserPersistence
import com.edu.uptc.transaction.model.Transaccion
import com.edu.uptc.transaction.persistence.TransaccionPersistence
import com.edu.uptc.transaction.utils.binarySearch
import java.util.Scanner

fun main() {
    val scanner = Scanner(System.`in`)
    // Rutas
    val usersFile = "data/users.txt"
    val clientesFile = "data/clientes.txt"

    // Cargar persistencias
    val userPersistence = UserPersistence(mutableListOf(), usersFile)
    userPersistence.loadFile()

    val clientePersistence = ClientePersistence(mutableListOf(), clientesFile)
    clientePersistence.loadFile()

    println("=== Sistema - Login ===")
    while (true) {
        println("1) Ingresar")
        println("2) Crear usuario")
        println("3) Salir")
        print("Elija: ")
        when (scanner.nextLine().trim()) {
            "1" -> {
                print("Usuario: "); val username = scanner.nextLine().trim()
                print("Contraseña: "); val password = scanner.nextLine().trim()
                val u = userPersistence.findByUsername(username)
                if (u != null && u.password == password) {
                    println("Bienvenido $username")
                    menuPrincipal(scanner, clientePersistence, userPersistence, u)
                } else {
                    println("Credenciales inválidas.")
                }
            }
            "2" -> {
                print("Nuevo usuario (username): "); val username = scanner.nextLine().trim()
                if (userPersistence.findByUsername(username) != null) {
                    println("Usuario ya existe.")
                    return
                }
                print("Contraseña: "); val pwd = scanner.nextLine().trim()
                print("Pregunta de seguridad (ej: ¿tu ciudad?): "); val q = scanner.nextLine().trim()
                print("Respuesta: "); val a = scanner.nextLine().trim()
                val added = userPersistence.addUser(User(username, pwd, q, a))
                println(if (added) "Usuario creado." else "No se pudo crear usuario.")
            }
            "3" -> {
                println("Saliendo...")
                break
            }
            else -> println("Opción inválida")
        }
    }
}

fun menuPrincipal(scanner: Scanner, clientePersistence: ClientePersistence, userPersistence: UserPersistence, currentUser: User) {
    while (true) {
        println("\n=== Menú Principal ===")
        println("1) Gestionar Clientes")
        println("2) Gestionar Transacciones")
        println("3) Gestionar Usuarios")
        println("4) Reportes Gráficos")
        println("5) Cerrar sesión")
        print("Elija: ")
        when (scanner.nextLine().trim()) {
            "1" -> menuClientes(scanner, clientePersistence)
            "2" -> menuTransacciones(scanner, clientePersistence)
            "3" -> { menuUsuarios(scanner, userPersistence) }
            "4" -> { menuGraficos(scanner)}
            "5" -> {
                println("Cerrando sesión...")
                return
            }
            else -> println("Opción inválida")
        }
    }
}

fun menuClientes(scanner: Scanner, clientePersistence: ClientePersistence) {
    while (true) {
        println("\n--- Gestión de Clientes ---")
        println("1) Agregar cliente")
        println("2) Buscar cliente por id")
        println("3) Actualizar cliente")
        println("4) Eliminar cliente")
        println("5) Listar clientes")
        println("6) Volver")
        print("Elija: ")

        when (scanner.nextLine().trim()) {

            "1" -> {
                //agregar Cliente
                print("Id (número): ")
                val idInput = scanner.nextLine().trim()
                val id = idInput.toIntOrNull()
                if (id == null) { println("Id inválido"); continue }

                print("Nombre: "); val nombre = scanner.nextLine().trim()
                print("Correo: "); val correo = scanner.nextLine().trim()
                print("Teléfono: "); val tel = scanner.nextLine().trim()

                val ok = clientePersistence.addCliente(Cliente(id, nombre, correo, tel))
                println(if (ok) "Cliente agregado." else "Ya existe cliente con ese id.")
            }

            "2" -> {
                //Buscar Cliente
                print("Id a buscar: ")
                val idInput = scanner.nextLine().trim()
                val id = idInput.toIntOrNull()
                if (id == null) { println("Id inválido"); continue }

                val c = clientePersistence.findById(id)
                println(c ?: "No se encontró cliente con id $id")
            }

            "3" -> {
                //Actualizar Cliente
                print("Id a actualizar: ")
                val idInput = scanner.nextLine().trim()
                val id = idInput.toIntOrNull()
                if (id == null) { println("Id inválido"); continue }

                print("Nuevo nombre (enter para omitir): "); val nombre = scanner.nextLine()
                print("Nuevo correo (enter para omitir): "); val correo = scanner.nextLine()
                print("Nuevo teléfono (enter para omitir): "); val tel = scanner.nextLine()

                val ok = clientePersistence.updateCliente(
                    id,
                    if (nombre.isBlank()) null else nombre,
                    if (correo.isBlank()) null else correo,
                    if (tel.isBlank()) null else tel
                )
                println(if (ok) "Cliente actualizado." else "No se encontró cliente.")
            }

            "4" -> {
                //Eliminar Cliente
                print("Id a eliminar: ")
                val idInput = scanner.nextLine().trim()
                val id = idInput.toIntOrNull()
                if (id == null) { println("Id inválido"); continue }

                val ok = clientePersistence.deleteCliente(id)
                println(if (ok) "Cliente eliminado." else "No se encontró cliente.")
            }

            "5" -> {
                println("Listado de clientes:")
                clientePersistence.listClientes().forEach { println(it) }
            }

            "6" -> return
            else -> println("Opción inválida")
        }
    }
}

fun menuTransacciones(scanner: Scanner, clientePersistence: ClientePersistence) {
    val transaccionPersistence = TransaccionPersistence()

    while (true) {
        println("\n--- Gestión de Transacciones ---")
        println("1) Agregar transacción")
        println("2) Buscar transacción por ID")
        println("3) Actualizar transacción")
        println("4) Eliminar transacción")
        println("5) Listar transacciones")
        println("6) Volver")
        print("Elija: ")

        when (scanner.nextLine().trim()) {

            "1" -> {
                //Agregar transaccion
                val transacciones = transaccionPersistence.readAll()
                val clientes = clientePersistence.listClientes().sortedBy { it.id }

                print("ID de transacción: ")
                val id = scanner.nextLine().trim().toInt()

                print("ID del cliente: ")
                val clienteId = scanner.nextLine().trim().toInt()

                val cliente = binarySearch(clientes, clienteId) { it.id }
                if (cliente == null) {
                    println(" Cliente no encontrado.")
                    return
                }

                print("Descripción: ")
                val desc = scanner.nextLine()

                print("Valor: ")
                val valor = scanner.nextLine().trim().toDouble()

                transaccionPersistence.save(Transaccion(id, clienteId, desc, valor))
                println(" Transacción registrada.")
            }

            "2" -> {
                //Busccar transaccion
                print("ID transacción: ")
                val id = scanner.nextLine().trim().toInt()
                val lista = transaccionPersistence.readAll().sortedBy { it.id }
                val t = binarySearch(lista, id) { it.id }
                println(t ?: "No encontrada.")
            }

            "3" -> {
                //Actualizar transaccion
                print("ID a actualizar: ")
                val id = scanner.nextLine().trim().toInt()
                val lista = transaccionPersistence.readAll().sortedBy { it.id }.toMutableList()
                val t = binarySearch(lista, id) { it.id }

                if (t != null) {
                    print("Nueva descripción (Enter = igual): ")
                    val d = scanner.nextLine()
                    if (d.isNotBlank()) t.descripcion = d

                    print("Nuevo valor (Enter = igual): ")
                    val v = scanner.nextLine()
                    if (v.isNotBlank()) t.valor = v.toDouble()

                    transaccionPersistence.writeAll(lista)
                    println("✅ Actualizada.")
                } else println("No encontrada.")
            }

            "4" -> {
                //Eliminar transaccion
                print("ID a eliminar: ")
                val id = scanner.nextLine().trim().toInt()
                val lista = transaccionPersistence.readAll().toMutableList()
                val newList = lista.filter { it.id != id }
                transaccionPersistence.writeAll(newList)
                println(" Eliminada si existía.")
            }

            "5" -> {
                println("\n--- Transacciones Registradas ---")
                transaccionPersistence.readAll().forEach { println(it) }
            }

            "6" -> return
            else -> println("Opción inválida")
        }
    }
}
fun menuUsuarios(scanner: Scanner, userPersistence: UserPersistence) {
    while (true) {
        println("\n--- Gestión de Usuarios ---")
        println("1) Agregar usuario")
        println("2) Buscar usuario")
        println("3) Actualizar contraseña (con pregunta de seguridad)")
        println("4) Eliminar usuario")
        println("5) Listar usuarios")
        println("6) Volver")
        print("Elija: ")

        when (scanner.nextLine().trim()) {

            //  Agregar usuario
            "1" -> {
                print("Nuevo username: ")
                val username = scanner.nextLine().trim()
                if (userPersistence.findByUsername(username) != null) {
                    println(" Ya existe un usuario con ese nombre.")
                    return
                }
                print("Contraseña: ")
                val pwd = scanner.nextLine().trim()
                print("Pregunta de seguridad: ")
                val q = scanner.nextLine().trim()
                print("Respuesta: ")
                val a = scanner.nextLine().trim()
                val ok = userPersistence.addUser(User(username, pwd, q, a))
                println(if (ok) " Usuario agregado." else " No se pudo agregar.")
            }

            // Buscar usuario
            "2" -> {
                print("Username a buscar: ")
                val username = scanner.nextLine().trim()
                val user = userPersistence.findByUsername(username)
                println(user ?: " No encontrado.")
            }

            // Cambiar contraseña
            "3" -> {
                print("Username: ")
                val username = scanner.nextLine().trim()
                val user = userPersistence.findByUsername(username)
                if (user == null) {
                    println("Usuario no encontrado.")
                } else {
                    print("Pregunta de seguridad: ")
                    val q = scanner.nextLine().trim()
                    if (q == user.questionSecurity) {
                        print("Respuesta: ")
                        val a = scanner.nextLine().trim()
                        if (a == user.answerSecurity) {
                            print("Nueva contraseña: ")
                            val np = scanner.nextLine().trim()
                            userPersistence.updatePassword(username, np)
                            println("✅ Contraseña actualizada.")
                        } else println("Respuesta incorrecta.")
                    } else println("Pregunta incorrecta.")
                }
            }

            // Eliminar usuario
            "4" -> {
                print("Username a eliminar: ")
                val username = scanner.nextLine().trim()
                val ok = userPersistence.removeUser(username)
                println(if (ok) "Usuario eliminado." else " No encontrado.")
            }

            //Listar usuarios
            "5" -> {
                println("Usuarios registrados:")
                userPersistence.listUsers().forEach { println("- ${it.username}") }
            }

            //Volver
            "6" -> return

            else -> println("Opción inválida")
        }
    }
}
fun menuGraficos(scanner: Scanner) {
    while (true) {
        println("\n--- Menú de Reportes ---")
        println("1) Gráficos de Clientes")
        println("2) Gráficos de Usuarios")
        println("3) Gráficos de Transacciones")
        println("4) Volver")
        print("Elija una opción: ")

        when (scanner.nextLine().trim()) {
            "1" -> MainGraph.showClienteGraphs()
            "2" -> MainGraph.showUserGraphs()
            "3" -> MainGraph.showTransaccionGraphs()
            "4" -> return
            else -> println("Opción inválida.")
        }
    }
}

