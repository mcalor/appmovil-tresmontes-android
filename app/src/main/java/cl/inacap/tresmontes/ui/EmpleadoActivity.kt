package cl.inacap.tresmontes.ui

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityEmpleadoBinding

class EmpleadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmpleadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpleadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Recuperamos el RUT que nos envió el Login o el Home
        val rutUsuario = intent.getStringExtra("RUT_USUARIO") ?: ""

        if (rutUsuario.isNotEmpty()) {
            cargarDatosDesdeNube(rutUsuario)
        } else {
            Toast.makeText(this, "Error de sesión: RUT vacío", Toast.LENGTH_LONG).show()
            finish()
        }

        binding.btnVolver.setOnClickListener { finish() }
    }

    private fun cargarDatosDesdeNube(rut: String) {
        // Lanzamos una "Corrutina" (Hilo secundario) para no congelar la pantalla
        lifecycleScope.launch {

            // Llamamos a nuestro Repo de Firebase
            val usuario = FirebaseRepo.obtenerUsuarioPorRut(rut)

            if (usuario != null) {
                // --- LÓGICA DE NEGOCIO ---

                // A. Definimos el Tipo de Caja
                if (usuario.contrato == "INDEFINIDO") {
                    binding.tvTipoCaja.text = "🎁 CAJA PREMIUM"
                    binding.tvTipoCaja.setTextColor(Color.parseColor("#2A9D8F")) // Verde azulado
                    binding.tvDetalleContrato.text = "(Beneficio por contrato Indefinido)"
                } else {
                    binding.tvTipoCaja.text = "📦 CAJA ESTÁNDAR"
                    binding.tvTipoCaja.setTextColor(Color.parseColor("#E9C46A")) // Amarillo
                    binding.tvDetalleContrato.text = "(Beneficio por contrato Plazo Fijo)"
                }

                // B. Definimos el Estado (¿Ya la retiró?)
                if (usuario.entregado) {
                    binding.tvEstado.text = "RETIRADO ✅"
                    binding.tvEstado.setTextColor(Color.GREEN)
                    // Hacemos el QR medio transparente para indicar que ya se usó
                    binding.imgQr.alpha = 0.2f
                } else {
                    binding.tvEstado.text = "PENDIENTE ⏳"
                    binding.tvEstado.setTextColor(Color.parseColor("#E76F51")) // Naranja rojizo
                    binding.imgQr.alpha = 1.0f
                }

            } else {
                Toast.makeText(this@EmpleadoActivity, "Usuario no encontrado en la Base de Datos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}