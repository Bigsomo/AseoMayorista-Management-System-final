package cl.duoc.aseomayoristamanagementsystem.model;

/** Mantiene los datos del usuario autenticado durante la sesión de escritorio. */
public final class Sesion {

    private static Usuario usuario;

    private Sesion() {
        // Clase de estado global; no debe instanciarse.
    }

    public static void iniciar(Usuario usuarioAutenticado) {
        usuario = usuarioAutenticado;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static void cerrar() {
        usuario = null;
    }

    /** Comprueba si el usuario actual posee al menos uno de los roles indicados. */
    public static boolean tieneRol(String... rolesPermitidos) {
        if (usuario == null || rolesPermitidos == null) {
            return false;
        }

        for (String rol : rolesPermitidos) {
            if (rol != null && rol.equals(usuario.getRol())) {
                return true;
            }
        }
        return false;
    }
}
