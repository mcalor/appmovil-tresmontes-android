package cl.inacap.tresmontes.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import cl.inacap.tresmontes.R
import cl.inacap.tresmontes.data.FirebaseRepo
import cl.inacap.tresmontes.databinding.ActivityLoginBinding
import cl.inacap.tresmontes.model.Usuario
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //sembrarDatosDePrueba()

        // Inicializamos Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Configuración Google
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // --- BOTÓN 1: LOGIN CON RUT (Clásico) ---
        binding.btnIngresarRut.setOnClickListener {
            val rut = binding.etRut.text.toString()
            val clave = binding.etClave.text.toString()

            if (rut.isNotEmpty() && clave.isNotEmpty()) {
                loginConRutYClave(rut, clave)
            } else {
                Toast.makeText(this, "Ingresa RUT y Contraseña", Toast.LENGTH_SHORT).show()
            }
        }

        // --- BOTÓN 2: LOGIN CON GOOGLE (Moderno) ---
        binding.btnIngresarGoogle.setOnClickListener {
            iniciarSesionGoogle()
        }

        // (Opcional) Si quieres volver a sembrar datos, descomenta esto:
        // sembrarDatosDePrueba()
    }

    // ==========================================
    // LÓGICA CAMINO A: RUT Y CLAVE
    // ==========================================
    private fun loginConRutYClave(rut: String, clave: String) {
        lifecycleScope.launch {
            binding.btnIngresarRut.isEnabled = false
            binding.btnIngresarRut.text = "BUSCANDO..."

            // 1. Buscamos en Firestore por el campo "rut"
            val usuario = FirebaseRepo.obtenerUsuarioPorRut(rut)

            if (usuario != null) {
                // 2. Verificamos la contraseña
                if (usuario.clave == clave) {
                    navegarAlHome(usuario)
                } else {
                    Toast.makeText(this@LoginActivity, "Clave incorrecta", Toast.LENGTH_SHORT)
                        .show()
                    resetearBotones()
                }
            } else {
                Toast.makeText(this@LoginActivity, "RUT no encontrado", Toast.LENGTH_SHORT).show()
                resetearBotones()
            }
        }
    }

    // ==========================================
    // LÓGICA CAMINO B: GOOGLE
    // ==========================================
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { firebaseAuthWithGoogle(it) }
        } catch (e: ApiException) {
            Toast.makeText(this, "Cancelado o Error Google", Toast.LENGTH_SHORT).show()
        }
    }

    private fun iniciarSesionGoogle() {
        val intent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(intent)
    }

    private fun firebaseAuthWithGoogle(idToken: String) {
        binding.btnIngresarGoogle.isEnabled = false
        binding.btnIngresarGoogle.text = "VERIFICANDO..."

        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential).addOnCompleteListener(this) { task ->
            if (task.isSuccessful) {
                val email = auth.currentUser?.email ?: ""
                validarSiEsEmpleadoPorEmail(email)
            } else {
                Toast.makeText(this, "Fallo Firebase Auth", Toast.LENGTH_SHORT).show()
                resetearBotones()
            }
        }
    }

    private fun validarSiEsEmpleadoPorEmail(email: String) {
        lifecycleScope.launch {
            // Buscamos si el email existe en la colección usuarios
            val usuario = FirebaseRepo.obtenerUsuarioPorEmail(email)

            if (usuario != null) {
                navegarAlHome(usuario)
            } else {
                auth.signOut() // Lo echamos si no está en nómina
                Toast.makeText(
                    this@LoginActivity,
                    "Acceso Denegado: No estás en la nómina",
                    Toast.LENGTH_LONG
                ).show()
                resetearBotones()
            }
        }
    }

    // ==========================================
    // UTILIDADES COMUNES
    // ==========================================
    private fun navegarAlHome(usuario: Usuario) {
        Toast.makeText(this, "Bienvenido ${usuario.nombre}", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, HomeActivity::class.java).apply {
            putExtra("RUT_ENVIADO", usuario.rut)
            putExtra("NOMBRE", "${usuario.nombre} ${usuario.apellido}")
            putExtra("ROL", usuario.rol)
            putExtra("RUT_USUARIO", usuario.rut)
        }
        startActivity(intent)
        finish()
    }

    private fun resetearBotones() {
        binding.btnIngresarRut.isEnabled = true
        binding.btnIngresarRut.text = "INGRESAR CON RUT"
        binding.btnIngresarGoogle.isEnabled = true
        binding.btnIngresarGoogle.text = "INGRESAR CON GOOGLE"
    }

    private fun sembrarDatosDePrueba() {
        lifecycleScope.launch {
            val admin = Usuario(
                email = "adm.tresmontes1@gmail.com",
                rut = "1111",
                clave = "123",
                nombre = "Big",
                apellido = "Boss",
                rol = "ADMIN",
                contrato = "INDEFINIDO"
            )
            FirebaseRepo.guardarUsuario(admin)
            FirebaseRepo.guardarUsuario(
                Usuario(
                    email = "calderon.unab@gmail.com",
                    rut = "2222",
                    clave = "123",
                    nombre = "Miguel",
                    apellido = "Guardia",
                    rol = "GUARDIA",
                    contrato = "EXTERNO"
                )
            )
            FirebaseRepo.guardarUsuario(
                Usuario(
                    email = "elxmiguetikfinity@gmail.com",
                    rut = "3333",
                    clave = "123",
                    nombre = "Miguel Andres",
                    apellido = "Calderon Lorca",
                    rol = "EMPLEADO",
                    contrato = "INDEFINIDO",
                    entregado = false
                )
            )
        }
    }
}

