package cl.inacap.tresmontes.data

import android.util.Log
import cl.inacap.tresmontes.model.Usuario
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.tasks.await

object FirebaseRepo {

    // 1. Instancia de Firestore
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

    // Para el EMPLEADO (Escucha sus propios datos en vivo)
    fun escucharMisDatosEnTiempoReal(rut: String, alRecibirCambios: (Usuario) -> Unit) {
        db.collection("usuarios")
            .whereEqualTo("rut", rut)
            .addSnapshotListener { snapshots, error ->
                if (error != null) {
                    return@addSnapshotListener
                }

                if (snapshots != null && !snapshots.isEmpty) {
                    val usuario = snapshots.documents[0].toObject(Usuario::class.java)
                    if (usuario != null) {
                        alRecibirCambios(usuario)
                    }
                }
            }
    }

    // Para el GUARDIA (Busca por RUT)
    suspend fun obtenerUsuarioPorRut(rutBuscado: String): Usuario? {
        return try {
            val querySnapshot = usuariosRef
                .whereEqualTo("rut", rutBuscado)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                querySnapshot.documents[0].toObject<Usuario>()
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error buscar RUT: ${e.message}")
            null
        }
    }

    // Para el ADMIN (Foto estática - opcional si usas la de tiempo real)
    suspend fun obtenerTodosLosUsuarios(): List<Usuario> {
        return try {
            val snapshot = usuariosRef.get().await()
            snapshot.toObjects(Usuario::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    // --- FUNCIONES DE ESCRITURA ---

    // Para el GUARDIA (Marcar como entregado)
    suspend fun marcarComoEntregado(emailUsuario: String) {
        try {
            usuariosRef.document(emailUsuario)
                .update("entregado", true)
                .await()
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error al marcar entrega: ${e.message}")
        }
    }

    // Para Crear Usuarios
    suspend fun guardarUsuario(usuario: Usuario) {
        try {
            usuariosRef.document(usuario.email).set(usuario).await()
        } catch (e: Exception) {
            Log.e("FirebaseRepo", "Error guardar: ${e.message}")
        }
    }

    // VIGILAR RESUMEN NUMÉRICO (Para los gráficos del Admin)
    fun escucharResumenAdmin(alRecibirResumen: (Int, Int, Int) -> Unit) {
        db.collection("usuarios")
            .addSnapshotListener { snapshots, error ->
                if (error != null) return@addSnapshotListener

                if (snapshots != null) {
                    val totalUsuarios = snapshots.size()
                    val entregados = snapshots.documents.count { it.getBoolean("entregado") == true }
                    val pendientes = totalUsuarios - entregados
                    alRecibirResumen(totalUsuarios, entregados, pendientes)
                }
            }
    }

    // 🔴 ESTA ES LA FUNCIÓN QUE TE FALTABA PARA LA LISTA DEL ADMIN 🔴
    fun escucharUsuariosEnTiempoReal(alRecibirLista: (List<Usuario>) -> Unit) {
        db.collection("usuarios")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("FirebaseRepo", "Error escuchando lista: ${error.message}")
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    // Convierte el JSON de Firebase a una Lista de objetos Usuario de Kotlin
                    val lista = snapshot.toObjects(Usuario::class.java)
                    alRecibirLista(lista)
                }
            }
    }

} // FIN DEL OBJECT