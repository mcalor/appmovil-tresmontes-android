package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import cl.inacap.tresmontes.data.Repositorio
import cl.inacap.tresmontes.databinding.ActivityGuardiaBinding
import cl.inacap.tresmontes.model.TipoContrato

class GuardiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuardiaBinding
    private var rutEncontrado: String? = null // Para recordar a quién estamos atendiendo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuardiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. BOTÓN BUSCAR (Simula el Scanner)
        binding.btnBuscar.setOnClickListener {
            val rutBusqueda = binding.etRutBusqueda.text.toString()
            if (rutBusqueda.isEmpty()) {
                binding.etRutBusqueda.error = "Ingresa un RUT"
                return@setOnClickListener
            }

            buscarEmpleado(rutBusqueda)
        }

        // 2. BOTÓN CONFIRMAR ENTREGA
        binding.btnConfirmarEntrega.setOnClickListener {
            if (rutEncontrado != null) {
                confirmarEntrega(rutEncontrado!!)
            }
        }

        binding.btnVolverG.setOnClickListener { finish() }
    }

    private fun buscarEmpleado(rut: String) {
        val usuario = Repositorio.buscarPorRut(rut)

        if (usuario != null) {
            // ¡ENCONTRADO! Mostramos la tarjeta
            binding.cardResultado.visibility = View.VISIBLE
            rutEncontrado = usuario.rut // Guardamos el RUT para usarlo al confirmar

            binding.tvNombreEmp.text = "${usuario.nombre} ${usuario.apellido}"

            // Lógica de qué caja le toca
            if (usuario.contrato == TipoContrato.INDEFINIDO) {
                binding.tvCajaCorresponde.text = "Entregar: 🎁 CAJA PREMIUM"
            } else {
                binding.tvCajaCorresponde.text = "Entregar: 📦 CAJA ESTÁNDAR"
            }

            // Lógica de Estado
            if (usuario.entregado) {
                binding.tvEstadoActual.text = "ESTADO: YA RETIRADO ❌"
                binding.tvEstadoActual.setTextColor(Color.RED)
                binding.btnConfirmarEntrega.isEnabled = false // Desactivamos el botón
                binding.btnConfirmarEntrega.text = "YA FUE ENTREGADO"
            } else {
                binding.tvEstadoActual.text = "ESTADO: PENDIENTE ✅"
                binding.tvEstadoActual.setTextColor(Color.GREEN)
                binding.btnConfirmarEntrega.isEnabled = true
                binding.btnConfirmarEntrega.text = "CONFIRMAR ENTREGA"
            }

        } else {
            // NO EXISTE
            binding.cardResultado.visibility = View.GONE
            Toast.makeText(this, "Usuario no encontrado en la nómina", Toast.LENGTH_SHORT).show()
        }
    }

    private fun confirmarEntrega(rut: String) {
        // Buscamos al usuario en la "Base de Datos" y le cambiamos el estado
        val usuario = Repositorio.buscarPorRut(rut)
        if (usuario != null) {
            usuario.entregado = true // <--- AQUÍ CAMBIAMOS EL DATO EN MEMORIA

            Toast.makeText(this, "Entrega registrada exitosamente", Toast.LENGTH_LONG).show()

            // Refrescamos la pantalla para que se bloquee el botón
            buscarEmpleado(rut)
        }
    }
}