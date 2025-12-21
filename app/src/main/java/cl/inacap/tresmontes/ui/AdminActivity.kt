package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
// Ya no necesitamos lifecycleScope ni launch porque el Listener es automático
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityAdminBinding
import cl.inacap.tresmontes.model.Usuario

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // CAMBIO CLAVE: En lugar de cargar una vez, escuchamos en tiempo real
        activarDashboardEnVivo()

        binding.btnVolverA.setOnClickListener { finish() }
    }

    private fun activarDashboardEnVivo() {
        // Esta función se ejecuta sola cada vez que la BD cambia
        FirebaseRepo.escucharUsuariosEnTiempoReal { listaTotal ->

            // 1. Filtrar: Solo nos interesan los EMPLEADOS
            val soloEmpleados = listaTotal.filter { it.rol == "EMPLEADO" }

            // 2. Calcular Estadísticas
            val totalEntregados = soloEmpleados.count { it.entregado == true }
            val totalPendientes = soloEmpleados.count { it.entregado == false }

            // 3. Actualizar los números de las tarjetas
            binding.tvCantEntregados.text = totalEntregados.toString()
            binding.tvCantPendientes.text = totalPendientes.toString()

            // 4. Actualizar la lista visual de abajo (Nombres y ticks ✅)
            llenarListaVisual(soloEmpleados)
        }
    }

    // ESTA FUNCIÓN LA DEJÉ IGUAL PORQUE ESTABA PERFECTA
    private fun llenarListaVisual(empleados: List<Usuario>) {
        // Limpiamos la lista anterior para no duplicar
        binding.llListaEmpleados.removeAllViews()

        for (usuario in empleados) {
            val texto = TextView(this)
            texto.textSize = 16f
            texto.setPadding(10, 20, 10, 20)

            val icono = if (usuario.entregado) "✅" else "⏳"

            texto.text = "$icono ${usuario.nombre} ${usuario.apellido} - ${usuario.contrato}"

            if (usuario.entregado) {
                texto.setTextColor(Color.parseColor("#2A9D8F")) // Verde
            } else {
                texto.setTextColor(Color.parseColor("#E76F51")) // Naranja
            }

            binding.llListaEmpleados.addView(texto)
        }
    }
}