package cl.inacap.tresmontes.data
import cl.inacap.tresmontes.model.Rol
import cl.inacap.tresmontes.model.TipoContrato
import cl.inacap.tresmontes.model.Usuario

// "object" significa SINGLETON.
// Solo existe UNA instancia de esto en toda la app.
// Si agregas algo aquí, se queda guardado mientras la app esté abierta.
object Repositorio {

    // Esta es tu lista de usuarios (Tu "Base de Datos")
     val listaUsuarios = mutableListOf(
        // 1. El Admin (Tú)
        Usuario("1111", "admin123", "Jefe", "Admin", Rol.ADMIN, "Gerente RRHH", TipoContrato.INDEFINIDO),

        // 2. El Guardia
        Usuario("2222", "guardia123", "Pedro", "El Guardia", Rol.GUARDIA, "Seguridad", TipoContrato.EXTERNO),

        // Empleado 1 (Aún no cobra)
        Usuario("3333", "emp1", "Juan", "Pérez", Rol.EMPLEADO, "Operario", TipoContrato.PLAZO_FIJO, false),

        // Empleado 2 (Ya cobró)
        Usuario("4444", "emp2", "Maria", "González", Rol.EMPLEADO, "Supervisora", TipoContrato.INDEFINIDO, true)
    )

    // Función para simular el Login
    // Retorna el Usuario si lo encuentra, o null si se equivoca
    fun login(rut: String, clave: String): Usuario? {
        // Busca en la lista alguien que tenga ese RUT y esa CLAVE
        return listaUsuarios.find { it.rut == rut && it.clave == clave }
    }

    // Función para saber si un RUT existe (útil para el guardia)
    fun buscarPorRut(rut: String): Usuario? {
        return listaUsuarios.find { it.rut == rut }
    }
}