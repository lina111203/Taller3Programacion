package com.edu.uptc.transaction.run

import com.edu.uptc.transaction.model.Cliente
import com.edu.uptc.transaction.model.User
import com.edu.uptc.transaction.model.Transaccion
import org.jfree.chart.ChartFactory
import org.jfree.chart.ChartFrame
import org.jfree.chart.JFreeChart
import org.jfree.chart.plot.PlotOrientation
import org.jfree.data.category.DefaultCategoryDataset
import org.jfree.data.general.DefaultPieDataset
import org.jfree.data.xy.XYSeries
import org.jfree.data.xy.XYSeriesCollection
import java.awt.Color
import java.awt.Font
import java.io.File

object MainGraph {

    // ---------- ARCHIVOS --
    private fun loadClientes(): List<Cliente> {
        val file = File("data/clientes.txt")
        if (!file.exists()) return emptyList()
        return file.readLines().mapNotNull {
            val p = it.split(";")
            if (p.size >= 4) Cliente(p[0].toInt(), p[1], p[2], p[3]) else null
        }
    }

    private fun loadUsers(): List<User> {
        val file = File("data/users.txt")
        if (!file.exists()) return emptyList()
        return file.readLines().mapNotNull {
            val p = it.split(";")
            if (p.size >= 4) User(p[0], p[1], p[2], p[3]) else null
        }
    }

    private fun loadTransacciones(): List<Transaccion> {
        val file = File("data/transacciones.txt")
        if (!file.exists()) return emptyList()
        return file.readLines().mapNotNull {
            val p = it.split(";")
            if (p.size >= 4) Transaccion(p[0].toInt(), p[1].toInt(), p[2], p[3].toDouble()) else null
        }
    }

    // ---------- ESTILO GENERAL ----------
    private fun beautify(chart: JFreeChart) {
        chart.backgroundPaint = Color(250, 250, 250)
        chart.title.paint = Color(40, 40, 40)
        chart.title.font = Font("SansSerif", Font.BOLD, 15)
    }

    private fun showChart(title: String, chart: JFreeChart) {
        beautify(chart)
        val frame = ChartFrame(title, chart)
        frame.setSize(650, 420)
        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }

    // ---------- CLIENTES ----------
    fun showClienteGraphs() {
        val clientes = loadClientes()
        if (clientes.isEmpty()) {
            println("⚠️ No hay datos de clientes.")
            return
        }

        println("📊 Generando gráficos reales de Clientes...")

        // 1️⃣ Barras: cantidad de clientes por dominio de correo
        val datasetBar = DefaultCategoryDataset()
        val dominios = clientes.groupBy { it.correo.substringAfter("@", "desconocido") }
        dominios.forEach { (dom, lista) -> datasetBar.addValue(lista.size, "Clientes", dom) }

        val chartBar = ChartFactory.createBarChart(
            "Clientes por dominio de correo",
            "Dominio",
            "Cantidad",
            datasetBar,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        )
        showChart("Clientes - Dominios de Correo", chartBar)

        // 2️⃣ Torta: porcentaje de clientes con teléfono válido
        val datasetPie = DefaultPieDataset<String>()
        val conTelefono = clientes.count { it.telefono.isNotBlank() }
        val sinTelefono = clientes.size - conTelefono
        datasetPie.setValue("Con teléfono", conTelefono)
        datasetPie.setValue("Sin teléfono", sinTelefono)

        val chartPie = ChartFactory.createPieChart(
            "Clientes con y sin número de teléfono",
            datasetPie,
            true,
            true,
            false
        )
        showChart("Clientes - Disponibilidad de contacto", chartPie)
    }

    // ---------- USUARIOS ----------
    fun showUserGraphs() {
        val users = loadUsers()
        if (users.isEmpty()) {
            println("⚠️ No hay datos de usuarios.")
            return
        }

        println("📊 Generando gráficos reales de Usuarios...")

        // Barras: usuarios agrupados por tipo de pregunta de seguridad
        val dataset = DefaultCategoryDataset()
        val preguntas = users.groupBy { it.questionSecurity.lowercase() }
        preguntas.forEach { (preg, lista) ->
            dataset.addValue(lista.size, "Usuarios", preg)
        }

        val chart = ChartFactory.createBarChart(
            "Usuarios por tipo de pregunta de seguridad",
            "Pregunta de seguridad",
            "Cantidad",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        )
        showChart("Usuarios - Seguridad", chart)
    }

    // ---------- TRANSACCIONES ----------
    fun showTransaccionGraphs() {
        val trans = loadTransacciones()
        val clientes = loadClientes()
        if (trans.isEmpty() || clientes.isEmpty()) {
            println("⚠️ No hay datos suficientes de transacciones o clientes.")
            return
        }

        println("📊 Generando gráficos reales de Transacciones...")

        // === 1️⃣ Línea: valor total de transacciones por cliente ===
        val totalPorCliente: Map<Int, Double> = trans
            .groupBy { it.clienteId }   // ✅ corregido
            .mapValues { (_, lista) -> lista.sumOf { it.valor } }

        val datasetLine = XYSeriesCollection()
        val serie = XYSeries("Total por Cliente")

        totalPorCliente.forEach { (clienteId, total) ->
            serie.add(clienteId.toDouble(), total)
        }
        datasetLine.addSeries(serie)

        val chartLine = ChartFactory.createXYLineChart(
            "Valor total de transacciones por cliente",
            "ID Cliente",
            "Valor Total ($)",
            datasetLine,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        )
        showChart("Transacciones - Totales por Cliente", chartLine)

        // === 2️⃣ Barras: promedio de valor por cliente ===
        val promedioPorCliente: Map<Int, Double> = trans
            .groupBy { it.clienteId }   // ✅ corregido
            .mapValues { (_, lista) -> lista.map { it.valor }.average() }

        val datasetBar = DefaultCategoryDataset()
        promedioPorCliente.forEach { (clienteId, promedio) ->
            val clienteNombre = clientes.find { it.id == clienteId }?.nombre ?: "Cliente $clienteId"
            datasetBar.addValue(promedio, "Promedio", clienteNombre)
        }

        val chartBar = ChartFactory.createBarChart(
            "Promedio de valor de transacción por cliente",
            "Cliente",
            "Promedio ($)",
            datasetBar,
            PlotOrientation.VERTICAL,
            false,
            true,
            false
        )
        showChart("Transacciones - Promedios", chartBar)
    }
}