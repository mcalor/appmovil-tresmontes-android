package cl.inacap.tresmontes.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.google.zxing.integration.android.IntentIntegrator // IMPORTANTE PARA CAMARA
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityGuardiaBinding
import cl.inacap.tresmontes.model.Usuario

class GuardiaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuardiaBinding

    // Variable global para guardar al usuario mientras decidimos si confirmar o no
    private var usuarioEncontrado: Usuario? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuardiaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // BOTÓN 1: ESCANEAR QR (CÁMARA)
        binding.btnEscanear.setOnClickListener {
            escanearQR()
        }

        // BOTÓN 2: BUSCAR MANUALMENTE POR RUT
        binding.btnBuscar.setOnClickListener {
            val rutBusqueda = binding.etRutBusqueda.text.toString()
            if (rutBusqueda.isEmpty()) {
                binding.etRutBusqueda.error = "Ingresa un RUT"
                return@setOnClickListener
            }
            buscarEmpleadoEnNube(rutBusqueda)
        }

        // BOTÓN 3: CONFIRMAR ENTREGA
        binding.btnConfirmarEntrega.setOnClickListener {
            usuarioEncontrado?.let { usuario ->
                confirmarEntregaEnNube(usuario)
            }
        }

        // BOTÓN VOLVER
        binding.btnVolverG.setOnClickListener { finish() }
    }

    // --- LÓGICA DE LA CÁMARA ---
    private fun escanearQR() {
        val intentIntegrator = IntentIntegrator(this)

        // 1. ESTA ES LA LÍNEA MÁGICA: Usar nuestra clase vertical
        intentIntegrator.setCaptureActivity(CaptureActivityPortrait::class.java)

        // 2. Bloqueamos la orientación (ahora se bloqueará en Vertical, que es lo que definimos en el Manifest)
        intentIntegrator.setOrientationLocked(true)

        intentIntegrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE)
        intentIntegrator.setPrompt("Escanea el QR del Empleado")
        intentIntegrator.setBeepEnabled(true)
        intentIntegrator.initiateScan()
    }

    // --- RECIBIR RESULTADO DE LA CÁMARA ---
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        val result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data)
        if (result != null) {
            if (result.contents == null) {
                Toast.makeText(this, "Escaneo cancelado", Toast.LENGTH_SHORT).show()
            } else {
                // ¡ÉXITO! El QR se leyó bien
                val rutEscaneado = result.contents
                binding.etRutBusqueda.setText(rutEscaneado) // Ponemos el RUT en la caja
                buscarEmpleadoEnNube(rutEscaneado) // Buscamos automáticamente
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    // --- LÓGICA DE FIREBASE (BUSCAR) ---
    private fun buscarEmpleadoEnNube(rut: String) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE

            // Ocultar teclado virtual para ver mejor
            val imm = getSystemService(INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }

            val usuario = FirebaseRepo.obtenerUsuarioPorRut(rut)

            binding.progressBar.visibility = View.GONE

            if (usuario != null) {
                usuarioEncontrado = usuario
                actualizarUI(usuario)
            } else {
                binding.cardResultado.visibility = View.GONE
                Toast.makeText(this@GuardiaActivity, "RUT no encontrado en BD", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // --- ACTUALIZAR PANTALLA ---
    private fun actualizarUI(usuario: Usuario) {
        binding.cardResultado.visibility = View.VISIBLE
        binding.tvNombreEmp.text = "${usuario.nombre} ${usuario.apellido}"

        // Tipo de Caja
        if (usuario.contrato == "INDEFINIDO") {
            binding.tvCajaCorresponde.text = "Entregar: 🎁 CAJA PREMIUM"
        } else {
            binding.tvCajaCorresponde.text = "Entregar: 📦 CAJA ESTÁNDAR"
        }

        // Estado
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

    // --- LÓGICA DE FIREBASE (CONFIRMAR) ---
    private fun confirmarEntregaEnNube(usuario: Usuario) {
        lifecycleScope.launch {
            binding.btnConfirmarEntrega.isEnabled = false
            binding.btnConfirmarEntrega.text = "PROCESANDO..."
            binding.progressBar.visibility = View.VISIBLE

            try {
                if (usuario.email.isEmpty()) throw Exception("Usuario sin email")

                FirebaseRepo.marcarComoEntregado(usuario.email)

                Toast.makeText(this@GuardiaActivity, "✅ Entrega registrada", Toast.LENGTH_SHORT).show()
                buscarEmpleadoEnNube(usuario.rut) // Refrescar pantalla

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                binding.btnConfirmarEntrega.isEnabled = true
                binding.btnConfirmarEntrega.text = "REINTENTAR"
                Toast.makeText(this@GuardiaActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}