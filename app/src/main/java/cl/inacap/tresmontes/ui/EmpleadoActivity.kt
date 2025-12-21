package cl.inacap.tresmontes.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityEmpleadoBinding
import cl.inacap.tresmontes.model.Usuario // Asegúrate de importar tu modelo

class EmpleadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmpleadoBinding

    // Variable para saber si es la primera carga (para no mostrar el Toast apenas entra)
    private var esPrimeraCarga = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpleadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val rutUsuario = intent.getStringExtra("RUT_USUARIO") ?: ""

        if (rutUsuario.isNotEmpty()) {
            // 1. Generamos el QR una sola vez al inicio
            val bitmapQR = generarCodigoQR(rutUsuario)
            if (bitmapQR != null) {
                binding.ivCodigoQr.setImageBitmap(bitmapQR)
            }

            // 2. ACTIVAMOS EL MODO "EN VIVO" 📡
            // Esta función se ejecutará AUTOMÁTICAMENTE cada vez que el Guardia
            // haga un cambio en la base de datos.
            FirebaseRepo.escucharMisDatosEnTiempoReal(rutUsuario) { usuarioActualizado ->
                actualizarPantalla(usuarioActualizado)
            }

        } else {
            Toast.makeText(this, "Error: RUT vacío", Toast.LENGTH_LONG).show()
            finish()
        }

        binding.btnVerMapa.setOnClickListener { abrirMapa() }
        binding.btnVolver.setOnClickListener { finish() }
    }

    // --- FUNCIÓN QUE REACCIONA A LOS CAMBIOS ---
    private fun actualizarPantalla(usuario: Usuario) {

        // A. Tipo de Caja (Esto casi nunca cambia, pero lo actualizamos igual)
        if (usuario.contrato == "INDEFINIDO") {
            binding.tvTipoCaja.text = "🎁 CAJA PREMIUM"
            binding.tvTipoCaja.setTextColor(Color.parseColor("#2A9D8F"))
            binding.tvDetalleContrato.text = "(Beneficio por contrato Indefinido)"
        } else {
            binding.tvTipoCaja.text = "📦 CAJA ESTÁNDAR"
            binding.tvTipoCaja.setTextColor(Color.parseColor("#E9C46A"))
            binding.tvDetalleContrato.text = "(Beneficio por contrato Plazo Fijo)"
        }

        // B. ESTADO DEL RETIRO (Aquí ocurre la magia) 🎩✨
        if (usuario.entregado) {
            // 1. Cambiamos el texto
            binding.tvEstado.text = "¡RETIRADO! ✅"
            binding.tvEstado.setTextColor(Color.GREEN)

            // 2. EFECTO VISUAL: "Borramos" el QR (lo ponemos transparente)
            binding.ivCodigoQr.alpha = 0.1f

            // 3. Avisamos con un Toast (Solo si no es la primera vez que abre la app)
            if (!esPrimeraCarga) {
                Toast.makeText(this, "✅ ¡Entrega confirmada por el Guardia!", Toast.LENGTH_LONG).show()
            }
        } else {
            binding.tvEstado.text = "PENDIENTE ⏳"
            binding.tvEstado.setTextColor(Color.parseColor("#E76F51"))
            binding.ivCodigoQr.alpha = 1.0f // QR totalmente visible
        }

        // Ya cargó la primera vez, las siguientes veces serán actualizaciones reales
        esPrimeraCarga = false
    }

    // --- (El resto de tus funciones: generarCodigoQR y abrirMapa siguen igual abajo) ---
    private fun generarCodigoQR(texto: String): Bitmap? {
        val writer = QRCodeWriter()
        try {
            val bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            return bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun abrirMapa() {
        val lat = "-33.04488"
        val lon = "-71.61593"
        val etiqueta = "Punto de Retiro Tresmontes"
        val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($etiqueta)")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        mapIntent.setPackage("com.google.android.apps.maps")
        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon"))
            startActivity(webIntent)
        }
    }
}