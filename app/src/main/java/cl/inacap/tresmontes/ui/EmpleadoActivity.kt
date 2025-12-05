package cl.inacap.tresmontes.ui

import android.os.Bundle
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import cl.inacap.tresmontes.data.Repositorio
import cl.inacap.tresmontes.databinding.ActivityEmpleadoBinding
import cl.inacap.tresmontes.model.TipoContrato

class EmpleadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmpleadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpleadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. RECUPERAR EL RUT DEL USUARIO LOGUEADO
        // (Truco: Debimos haberlo pasado desde el Home, ahora lo arreglamos)
        val rutUsuario = intent.getStringExtra("RUT_USUARIO") ?: ""

        // Buscamos los datos frescos en el repositorio
        val usuario = Repositorio.buscarPorRut(rutUsuario)

        if (usuario != null) {

            // 2. LOGICA DE NEGOCIO (Definir tipo de caja)
            if (usuario.contrato == TipoContrato.INDEFINIDO) {
                binding.tvTipoCaja.text = "🎁 CAJA PREMIUM"
                binding.tvTipoCaja.setTextColor(Color.parseColor("#2A9D8F")) // Verde

                binding.tvDetalleContrato.text = "(Según tu contrato Indefinido)"
            } else {
                binding.tvTipoCaja.text = "📦 CAJA ESTÁNDAR"
                binding.tvTipoCaja.setTextColor(Color.parseColor("#E9C46A")) // Amarillo

                binding.tvDetalleContrato.text = "(Según tu contrato Plazo Fijo)"
            }

            // 3. LOGICA DE ESTADO (¿Ya retiró?)
            if (usuario.entregado) {
                binding.tvEstado.text = "RETIRADO ✅"
                binding.tvEstado.setTextColor(Color.GREEN)
                binding.imgQr.alpha = 0.2f // Oscurecemos el QR porque ya no sirve
            } else {
                binding.tvEstado.text = "PENDIENTE ⏳"
                binding.tvEstado.setTextColor(Color.RED)
                binding.imgQr.alpha = 1.0f
            }
        }

        binding.btnVolver.setOnClickListener { finish() }
    }
}