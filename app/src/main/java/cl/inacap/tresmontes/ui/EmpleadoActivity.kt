package cl.inacap.tresmontes.ui

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri // Para el Mapa
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.google.zxing.BarcodeFormat // Importante para el QR
import com.google.zxing.qrcode.QRCodeWriter // Importante para el QR
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityEmpleadoBinding

class EmpleadoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmpleadoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmpleadoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Recuperamos el RUT
        val rutUsuario = intent.getStringExtra("RUT_USUARIO") ?: ""

        // 2. Generar QR Real
        if (rutUsuario.isNotEmpty()) {
            val bitmapQR = generarCodigoQR(rutUsuario)
            if (bitmapQR != null) {
                binding.ivCodigoQr.setImageBitmap(bitmapQR)
            }
            cargarDatosDesdeNube(rutUsuario)
        } else {
            Toast.makeText(this, "Error de sesión: RUT vacío", Toast.LENGTH_LONG).show()
            finish()
        }

        // 3. Botón MAPA (Requisito Rúbrica)
        binding.btnVerMapa.setOnClickListener {
            abrirMapa()
        }

        // 4. Botón VOLVER
        binding.btnVolver.setOnClickListener { finish() }
    }

    // --- FUNCIÓN GENERAR QR (ZXing) ---
    private fun generarCodigoQR(texto: String): Bitmap? {
        val writer = QRCodeWriter()
        try {
            // Crea una matriz de bits (negro/blanco) de 512x512 pixeles
            val bitMatrix = writer.encode(texto, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            // Pinta pixel por pixel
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

    // --- FUNCIÓN ABRIR MAPA (Intent Implicito) ---
    private fun abrirMapa() {
        // Coordenadas ficticias de la planta Tresmontes (Ej: Valparaíso)
        val lat = "-33.04498"
        val lon = "-71.61592"
        val etiqueta = "Punto de Retiro Tresmontes"

        // Uri geo:lat,lon?q=lat,lon(Etiqueta)
        val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon($etiqueta)")
        val mapIntent = Intent(Intent.ACTION_VIEW, uri)
        mapIntent.setPackage("com.google.android.apps.maps") // Intentar abrir con App de Google

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            // Fallback (Plan B): Si no tiene Maps, abrir en navegador
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon"))
            startActivity(webIntent)
        }
    }

    // --- LOGICA FIRESTORE ---
    private fun cargarDatosDesdeNube(rut: String) {
        lifecycleScope.launch {
            val usuario = FirebaseRepo.obtenerUsuarioPorRut(rut)

            if (usuario != null) {
                // A. Tipo de Caja
                if (usuario.contrato == "INDEFINIDO") {
                    binding.tvTipoCaja.text = "🎁 CAJA PREMIUM"
                    binding.tvTipoCaja.setTextColor(Color.parseColor("#2A9D8F"))
                    binding.tvDetalleContrato.text = "(Beneficio por contrato Indefinido)"
                } else {
                    binding.tvTipoCaja.text = "📦 CAJA ESTÁNDAR"
                    binding.tvTipoCaja.setTextColor(Color.parseColor("#E9C46A"))
                    binding.tvDetalleContrato.text = "(Beneficio por contrato Plazo Fijo)"
                }

                // B. Estado
                if (usuario.entregado) {
                    binding.tvEstado.text = "RETIRADO ✅"
                    binding.tvEstado.setTextColor(Color.GREEN)
                    binding.ivCodigoQr.alpha = 0.2f // QR Transparente si ya retiró
                } else {
                    binding.tvEstado.text = "PENDIENTE ⏳"
                    binding.tvEstado.setTextColor(Color.parseColor("#E76F51"))
                    binding.ivCodigoQr.alpha = 1.0f
                }
            } else {
                Toast.makeText(this@EmpleadoActivity, "Usuario no encontrado", Toast.LENGTH_SHORT).show()
            }
        }
    }
}