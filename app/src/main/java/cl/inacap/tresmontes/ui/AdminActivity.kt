package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityAdminBinding
import cl.inacap.tresmontes.model.Usuario

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Apenas entramos, cargamos la data
        cargarDashboard()

        binding.btnVolverA.setOnClickListener { finish() }
    }

    private fun cargarDashboard() {
        lifecycleScope.launch {
            // 1. Obtener la lista completa desde Firebase
            val listaTotal = FirebaseRepo.obtenerTodosLosUsuarios()

            // 2. Filtrar: Solo nos interesan los EMPLEADOS para la nómina
            val soloEmpleados = listaTotal.filter { it.rol == "EMPLEADO" }

            // 3. Calcular Estadísticas (Matemática simple con Kotlin)
            val totalEntregados = soloEmpleados.count { it.entregado == true }
            val totalPendientes = soloEmpleados.count { it.entregado == false }

            // 4. Actualizar las tarjetas de resumen
            binding.tvCantEntregados.text = totalEntregados.toString()
            binding.tvCantPendientes.text = totalPendientes.toString()

            // 5. Dibujar la lista abajo
            llenarListaVisual(soloEmpleados)
        }
    }

    private fun llenarListaVisual(empleados: List<Usuario>) {
        // Limpiamos la lista anterior para no duplicar si recargamos
        binding.llListaEmpleados.removeAllViews()

        for (usuario in empleados) {
            // Creamos un TextView por código dinámicamente
            val texto = TextView(this)
            texto.textSize = 16f
            texto.setPadding(10, 20, 10, 20)

            // Icono visual según estado
            val icono = if (usuario.entregado) "✅" else "⏳"

            texto.text = "$icono ${usuario.nombre} ${usuario.apellido} - ${usuario.contrato}"

            // Color del texto según estado
            if (usuario.entregado) {
                texto.setTextColor(Color.parseColor("#2A9D8F")) // Verde
            } else {
                texto.setTextColor(Color.parseColor("#E76F51")) // Naranja
            }

            // Agregamos el texto al Layout contenedor (LinearLayout)
            binding.llListaEmpleados.addView(texto)
        }
    }
}