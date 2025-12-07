package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope // NECESARIO PARA CORRUTINAS
import kotlinx.coroutines.launch      // NECESARIO PARA CORRUTINAS
import cl.inacap.tresmontes.data.FirebaseRepo // Usamos el Repo Nuevo
import cl.inacap.tresmontes.databinding.ActivityGuardiaBinding
import cl.inacap.tresmontes.model.Usuario // Tu modelo

class GuardiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuardiaBinding

    // Guardamos el objeto usuario completo encontrado para usar sus datos (email, rut) luego
    private var usuarioEncontrado: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuardiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. BOTÓN BUSCAR
        binding.btnBuscar.setOnClickListener {
            val rutBusqueda = binding.etRutBusqueda.text.toString()
            if (rutBusqueda.isEmpty()) {
                binding.etRutBusqueda.error = "Ingresa un RUT"
                return@setOnClickListener
            }

            // Llamamos a la función que usa corrutinas
            buscarEmpleadoEnNube(rutBusqueda)
        }

        // 2. BOTÓN CONFIRMAR ENTREGA
        binding.btnConfirmarEntrega.setOnClickListener {
            // Verificamos que tengamos un usuario cargado
            usuarioEncontrado?.let { usuario ->
                confirmarEntregaEnNube(usuario)
            }
        }

        binding.btnVolverG.setOnClickListener { finish() }
    }

    private fun buscarEmpleadoEnNube(rut: String) {
        // Iniciamos Corrutina (Hilo secundario)
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE // (Opcional) Mostrar carga

            // Llamada a Firebase (Puede tardar 1 seg)
            val usuario = FirebaseRepo.obtenerUsuarioPorRut(rut)

            binding.progressBar.visibility = View.GONE // Ocultar carga

            if (usuario != null) {
                // ¡ENCONTRADO! Actualizamos la UI
                usuarioEncontrado = usuario // Guardamos referencia global
                actualizarUI(usuario)
            } else {
                // NO EXISTE
                binding.cardResultado.visibility = View.GONE
                Toast.makeText(this@GuardiaActivity, "RUT no encontrado en BD", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun actualizarUI(usuario: Usuario) {
        binding.cardResultado.visibility = View.VISIBLE
        binding.tvNombreEmp.text = "${usuario.nombre} ${usuario.apellido}"

        // Lógica de Caja (String comparison)
        if (usuario.contrato == "INDEFINIDO") {
            binding.tvCajaCorresponde.text = "Entregar: 🎁 CAJA PREMIUM"
        } else {
            binding.tvCajaCorresponde.text = "Entregar: 📦 CAJA ESTÁNDAR"
        }

        // Lógica de Estado
        if (usuario.entregado) {
            binding.tvEstadoActual.text = "ESTADO: YA RETIRADO ❌"
            binding.tvEstadoActual.setTextColor(Color.RED)
            binding.btnConfirmarEntrega.isEnabled = false
            binding.btnConfirmarEntrega.text = "YA ENTREGADO"
        } else {
            binding.tvEstadoActual.text = "ESTADO: PENDIENTE ✅"
            binding.tvEstadoActual.setTextColor(Color.GREEN)
            binding.btnConfirmarEntrega.isEnabled = true
            binding.btnConfirmarEntrega.text = "CONFIRMAR ENTREGA"
        }
    }

    private fun confirmarEntregaEnNube(usuario: Usuario) {
        lifecycleScope.launch {
            // 1. FEEDBACK VISUAL INMEDIATO
            binding.btnConfirmarEntrega.isEnabled = false // Bloquear botón
            binding.btnConfirmarEntrega.text = "PROCESANDO..."
            binding.progressBar.visibility = View.VISIBLE

            try {
                // 2. VALIDACIÓN DE SEGURIDAD
                if (usuario.email.isEmpty()) {
                    throw Exception("El usuario no tiene Email asociado (ID inválido)")
                }

                // 3. LLAMADA A FIREBASE
                FirebaseRepo.marcarComoEntregado(usuario.email)

                // 4. ÉXITO
                Toast.makeText(this@GuardiaActivity, "✅ Entrega registrada correctamente", Toast.LENGTH_SHORT).show()

                // Actualizamos la pantalla del guardia automáticamente
                buscarEmpleadoEnNube(usuario.rut)

            } catch (e: Exception) {
                // 5. ERROR
                binding.progressBar.visibility = View.GONE
                binding.btnConfirmarEntrega.isEnabled = true
                binding.btnConfirmarEntrega.text = "REINTENTAR ENTREGA"

                Toast.makeText(this@GuardiaActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}