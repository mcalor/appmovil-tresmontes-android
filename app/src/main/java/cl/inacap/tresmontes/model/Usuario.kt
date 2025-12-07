package cl.inacap.tresmontes.model

// Data class preparada para Firestore
// Todos los campos tienen valores por defecto (= "") para que Firestore no crashee al leer
data class Usuario(
    var email: String = "", // Usaremos el Email como ID del documento (Key)
    val rut: String = "",
    val nombre: String = "",
    val apellido: String = "",
    val clave: String = "", // (Opcional si usas Google Auth, pero déjala por si acaso)

    // Guardamos los enums como String para facilitar la lectura en la base de datos
    val rol: String = "EMPLEADO",
    val cargo: String = "",
    val contrato: String = "INDEFINIDO", // "INDEFINIDO", "PLAZO_FIJO", "EXTERNO"

    var entregado: Boolean = false
)

// Mantenemos los Enums para usarlos en la lógica de la App,
// pero en la BD guardaremos el String.
enum class Rol { ADMIN, EMPLEADO, GUARDIA }
enum class TipoContrato { INDEFINIDO, PLAZO_FIJO, EXTERNO }