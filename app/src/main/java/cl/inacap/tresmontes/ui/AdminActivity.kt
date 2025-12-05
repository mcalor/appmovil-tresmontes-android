package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import cl.inacap.tresmontes.data.Repositorio
import cl.inacap.tresmontes.databinding.ActivityAdminBinding
import cl.inacap.tresmontes.model.Rol

class AdminActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cargarEstadisticas()
        cargarLista()

        binding.btnVolverA.setOnClickListener { finish() }
    }

    private fun cargarEstadisticas() {
        // Filtramos solo los EMPLEADOS (Ignoramos al admin y al guardia para la estadistica)
        val soloEmpleados = Repositorio.listaUsuarios.filter { it.rol == Rol.EMPLEADO }

        val entregados = soloEmpleados.count { it.entregado } // Cuenta los true
        val pendientes = soloEmpleados.count { !it.entregado } // Cuenta los false

        binding.tvCantEntregados.text = entregados.toString()
        binding.tvCantPendientes.text = pendientes.toString()
    }

    private fun cargarLista() {
        // Limpiamos la lista por si acaso
        binding.llListaEmpleados.removeAllViews()

        // Recorremos todos los usuarios
        for (usuario in Repositorio.listaUsuarios) {
            // Solo mostramos empleados en la lista
            if (usuario.rol == Rol.EMPLEADO) {

                // Creamos un TextView por código (Truco simple)
                val texto = TextView(this)
                texto.textSize = 16f
                texto.setPadding(0, 20, 0, 20) // Un poco de espacio

                // Definimos qué dice
                val estadoIcono = if (usuario.entregado) "✅" else "⏳"
                texto.text = "$estadoIcono ${usuario.nombre} ${usuario.apellido} (${usuario.contrato})"

                // Color según estado
                if (usuario.entregado) {
                    texto.setTextColor(Color.parseColor("#2A9D8F")) // Verde
                } else {
                    texto.setTextColor(Color.parseColor("#E76F51")) // Naranja
                }

                // Lo agregamos al layout
                binding.llListaEmpleados.addView(texto)
            }
        }
    }
}