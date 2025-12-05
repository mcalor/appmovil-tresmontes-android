package cl.inacap.tresmontes.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import cl.inacap.tresmontes.MainActivity // Asegúrate que importe esto
import cl.inacap.tresmontes.data.Repositorio
import cl.inacap.tresmontes.databinding.ActivityLoginBinding
import cl.inacap.tresmontes.model.Rol

class LoginActivity : AppCompatActivity() {

    // Configuración del ViewBinding (El puente entre el XML y el Código)
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Inflamos la vista (Preparamos el diseño)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. Programamos el Botón
        binding.btnIngresar.setOnClickListener {
            // Obtenemos lo que escribió el usuario
            val rut = binding.etRut.text.toString()
            val clave = binding.etClave.text.toString()

            // VALIDACIÓN 1: Que no estén vacíos
            if (rut.isEmpty() || clave.isEmpty()) {
                binding.etRut.error = "Completa este campo"
                return@setOnClickListener
            }

            // VALIDACIÓN 2: Preguntamos al Repositorio si existe
            val usuario = Repositorio.login(rut, clave)

            if (usuario != null) {
                // ¡EXISTE!
                Toast.makeText(this, "Bienvenido ${usuario.nombre}", Toast.LENGTH_SHORT).show()

                // NAVEGACIÓN (INTENT EXPLICITO)
                val intent = Intent(this, HomeActivity::class.java)

                // PASO DE PARÁMETROS (La "Mochila" del intent)
                intent.putExtra("RUT_ENVIADO", usuario.rut) // <--- AGREGA ESTA LÍNEA
                intent.putExtra("NOMBRE", "${usuario.nombre} ${usuario.apellido}")
                intent.putExtra("ROL", usuario.rol.toString()) // Convertimos el ENUM a texto

                startActivity(intent)
                finish() // Cerramos el Login para que no pueda volver atrás

            } else {
                // NO EXISTE
                Toast.makeText(this, "RUT o Clave incorrectos", Toast.LENGTH_SHORT).show()
            }
        }
    }
}