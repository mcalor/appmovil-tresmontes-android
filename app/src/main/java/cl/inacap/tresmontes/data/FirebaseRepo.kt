package cl.inacap.tresmontes.data

import android.util.Log
import cl.inacap.tresmontes.model.Usuario
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

object FirebaseRepo {

    // 1. Instancia de Firestore (No Realtime Database)
    private val db = FirebaseFirestore.getInstance()
    private val usuariosRef = db.collection("usuarios") // Colección principal

    // --- FUNCIONES DE LECTURA ---

    // Para el LOGIN (Busca por Email que es el ID del documento)
    suspend fun obtenerUsuarioPorEmail(email: String): Usuario? {
        return try {
            val doc = usuariosRef.document(email).get().await()
            if (doc.exists()) {
                doc.toObject<Usuario>()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error login: ${e.message}")
            null
        }
    }

    // Para el GUARDIA (Busca por RUT)
    // Como el RUT no es el ID del documento, tenemos que usar "whereEqualTo"
    suspend fun obtenerUsuarioPorRut(rutBuscado: String): Usuario? {
        return try {
            val querySnapshot = usuariosRef
                .whereEqualTo("rut", rutBuscado)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                // Retorna el primer documento que coincida con el RUT
                querySnapshot.documents[0].toObject<Usuario>()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error buscar RUT: ${e.message}")
            null
        }
    }

    // Para el ADMIN (Traer toda la lista)
    suspend fun obtenerTodosLosUsuarios(): List<Usuario> {
        return try {
            val snapshot = usuariosRef.get().await()
            snapshot.toObjects(Usuario::class.java) // Convierte todo a una lista de Kotlin
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- FUNCIONES DE ESCRITURA ---

    // Para el GUARDIA (Marcar como entregado)
    // Necesitamos el EMAIL para saber qué documento actualizar
    suspend fun marcarComoEntregado(emailUsuario: String) {
        try {
            usuariosRef.document(emailUsuario)
                .update("entregado", true)
                .await()
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error al marcar entrega: ${e.message}")
        }
    }

    // Para Crear Usuarios (Seed o Mantenedor)
    suspend fun guardarUsuario(usuario: Usuario) {
        try {
            // .set() crea o sobrescribe usando el email como ID
            usuariosRef.document(usuario.email).set(usuario).await()
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error guardar: ${e.message}")
        }
    }
}