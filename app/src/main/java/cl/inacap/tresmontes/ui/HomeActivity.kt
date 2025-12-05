package cl.inacap.tresmontes.ui
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import cl.inacap.tresmontes.databinding.ActivityHomeBinding

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    private var rutLogueado: String? = null // Variable para guardar el RUT

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        rutLogueado = intent.getStringExtra("RUT_ENVIADO") // Lo guardamos al entrar

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. RECIBIMOS LOS DATOS DEL LOGIN (Intents - 20% nota)
        val nombreUsuario = intent.getStringExtra("NOMBRE") ?: "Usuario"
        val rolUsuario = intent.getStringExtra("ROL") ?: ""

        // 2. Mostramos la info en la tarjeta
        binding.tvBienvenida.text = "Hola, $nombreUsuario"
        binding.tvRol.text = "Rol asignado: $rolUsuario"

        // 3. LOGICA DINÁMICA: Mostramos botones según el rol
        when (rolUsuario) {
            "ADMIN" -> {
                binding.btnAdminNomina.visibility = View.VISIBLE
            }
            "GUARDIA" -> {
                binding.btnGuardiaScan.visibility = View.VISIBLE
            }
            "EMPLEADO" -> {
                binding.btnEmpleadoVer.visibility = View.VISIBLE
            }
        }

        // 4. Botón Salir
        binding.btnEmpleadoVer.setOnClickListener {
            val intent = Intent(this, EmpleadoActivity::class.java)
            intent.putExtra("RUT_USUARIO", rutLogueado) // Se lo pasamos a la siguiente pantalla
            startActivity(intent)
        }
        // En HomeActivity.kt -> onCreate

        binding.btnGuardiaScan.setOnClickListener {
            val intent = Intent(this, GuardiaActivity::class.java)
            startActivity(intent)
        }

        // En HomeActivity.kt
        binding.btnAdminNomina.setOnClickListener {
            val intent = Intent(this, AdminActivity::class.java)
            startActivity(intent)
        }

        binding.btnSalir.setOnClickListener {
            // Creamos un intento para ir AL LOGIN
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)

            // Y ahora sí cerramos el Home
            finish()
        }
    }
}