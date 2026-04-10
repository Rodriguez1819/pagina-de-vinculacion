    package modelo;

    /** Sesión súper simple para guardar el id del usuario actual. */
    public final class Session {

        /** Único usuario para alumnos en BD. */
        public static final int USUARIO_ID_ALUMNOS = 1;

        private static int usuarioIdActual = USUARIO_ID_ALUMNOS;

        private Session() {}

        public static int getUsuarioIdActual() {
            return usuarioIdActual;
        }

        public static void setUsuarioIdActual(int id) {
            usuarioIdActual = id;
        }

        public static void clear() {
            usuarioIdActual = USUARIO_ID_ALUMNOS;
        }
    }
