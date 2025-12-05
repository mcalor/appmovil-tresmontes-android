package cl.inacap.tresmontes.model

// Esto es una "Data Class": Sirve solo para guardar datos, no lógica.
// Es como una fila de tu Excel.
data class Usuario(
    val rut: String,           // Usaremos el RUT como ID único
    val clave: String,
    val nombre: String,
    val apellido: String,
    val rol: Rol,              // Usamos un ENUM para evitar errores de escritura
    val cargo: String,         // "Operario", "Supervisor", etc.
    val contrato: TipoContrato, // "Indefinido" o "Plazo Fijo"
    var entregado: Boolean = false // Nuevo campo: false = Pendiente, true = Entregado
)

// Enum: Define una lista cerrada de opciones.
// Así evitas escribir "admi" en vez de "Admin".
enum class Rol {
    ADMIN,
    EMPLEADO,
    GUARDIA
}

enum class TipoContrato {
    INDEFINIDO,
    PLAZO_FIJO,
    EXTERNO
}