package util;

import modelo.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de catálogos que lee de la base de datos
 * manteniendo compatibilidad con el código existente.
 *
 * - Usa modelo.ConexionBD.getConnection()
 * - Devuelve arreglos con "Todos" como 1ª opción (consistente en todos los catálogos)
 * - Incluye métodos Nombre<->Id
 * - Provee refresh de caché
 */
public final class Catalogos {

    // ============================================================
    // CACHÉ EN MEMORIA (para compatibilidad y rendimiento)
    // ============================================================

    private static String[] tiposEmpresaCache = null;
    private static String[] areasInteresCache = null;
    private static String[] ubicacionesCache = null;
    private static String[] carrerasCache = null;

    // ============================================================
    // GETTERS PÚBLICOS (mantienen la firma de tu sistema)
    // ============================================================

    public static String[] getTIPOS_EMPRESA() {
        if (tiposEmpresaCache == null) tiposEmpresaCache = cargarCatDeBD(
                "SELECT nombre FROM tipo_empresa ORDER BY nombre", true, "Todos");
        return tiposEmpresaCache;
    }

    public static String[] getAREAS_INTERES() {
        if (areasInteresCache == null) areasInteresCache = cargarCatDeBD(
                "SELECT nombre FROM area_interes ORDER BY nombre", true, "Todos");
        return areasInteresCache;
    }

    public static String[] getUBICACIONES() {
        if (ubicacionesCache == null) ubicacionesCache = cargarCatDeBD(
                "SELECT nombre FROM ubicacion ORDER BY nombre", true, "Todos");
        return ubicacionesCache;
    }

    public static String[] getCARRERAS() {
        // Nota: Usamos "Todos" para ser consistente con los demás filtros/combos del sistema
        if (carrerasCache == null) carrerasCache = cargarCatDeBD(
                "SELECT nombre FROM carrera ORDER BY nombre", true, "Todos");
        return carrerasCache;
    }

    // ====== Arrays estáticos (compatibilidad total con código existente) ======
    public static final String[] TIPOS_EMPRESA = getTIPOS_EMPRESA();
    public static final String[] AREAS_INTERES = getAREAS_INTERES();
    public static final String[] UBICACIONES = getUBICACIONES();
    public static final String[] CARRERAS = getCARRERAS();

    // ============================================================
    // SOBRE-CARGAS ÚTILES (por si quieres SIN "Todos")
    // ============================================================

    public static String[] getTIPOS_EMPRESA(boolean incluirTodos) {
        return cargarCatDeBD("SELECT nombre FROM tipo_empresa ORDER BY nombre", incluirTodos, "Todos");
    }

    public static String[] getAREAS_INTERES(boolean incluirTodos) {
        return cargarCatDeBD("SELECT nombre FROM area_interes ORDER BY nombre", incluirTodos, "Todos");
    }

    public static String[] getUBICACIONES(boolean incluirTodos) {
        return cargarCatDeBD("SELECT nombre FROM ubicacion ORDER BY nombre", incluirTodos, "Todos");
    }

    public static String[] getCARRERAS(boolean incluirTodos) {
        return cargarCatDeBD("SELECT nombre FROM carrera ORDER BY nombre", incluirTodos, "Todos");
    }

    // ============================================================
    // MÉTODOS NOMBRE <-> ID (compatibles con tu implementación)
    // ============================================================

    public static int getTipoEmpresaId(String nombre) {
        if (nombre == null || nombre.equalsIgnoreCase("Todos")) return 0;
        return getIdByNombre("SELECT id FROM tipo_empresa WHERE nombre = ?", nombre);
    }

    public static int getAreaInteresId(String nombre) {
        if (nombre == null || nombre.equalsIgnoreCase("Todos")) return 0;
        return getIdByNombre("SELECT id FROM area_interes WHERE nombre = ?", nombre);
    }

    public static int getUbicacionId(String nombre) {
        if (nombre == null || nombre.equalsIgnoreCase("Todos")) return 0;
        return getIdByNombre("SELECT id FROM ubicacion WHERE nombre = ?", nombre);
    }

    public static int getCarreraId(String nombre) {
        if (nombre == null || nombre.equalsIgnoreCase("Todos")) return 0;
        return getIdByNombre("SELECT id FROM carrera WHERE nombre = ?", nombre);
    }

    public static String getTipoEmpresaNombre(int id) {
        return getNombreById("SELECT nombre FROM tipo_empresa WHERE id = ?", id);
    }

    public static String getAreaInteresNombre(int id) {
        return getNombreById("SELECT nombre FROM area_interes WHERE id = ?", id);
    }

    public static String getUbicacionNombre(int id) {
        return getNombreById("SELECT nombre FROM ubicacion WHERE id = ?", id);
    }

    public static String getCarreraNombre(int id) {
        return getNombreById("SELECT nombre FROM carrera WHERE id = ?", id);
    }

    // ============================================================
    // REFRESH DE CACHÉ (cuando edites catálogos o carreras)
    // ============================================================

    public static void refreshCache() {
        tiposEmpresaCache = null;
        areasInteresCache = null;
        ubicacionesCache = null;
        carrerasCache = null;
        // Cargar de inmediato para evitar primer “lag”
        getTIPOS_EMPRESA();
        getAREAS_INTERES();
        getUBICACIONES();
        getCARRERAS();
    }

    // ============================================================
    // HELPERS PRIVADOS
    // ============================================================

    /**
     * Carga un catálogo de una consulta simple de una columna (nombre),
     * con opción de incluir un primer elemento como "Todos".
     */
    private static String[] cargarCatDeBD(String sql, boolean incluirTodos, String etiquetaTodos) {
        List<String> datos = new ArrayList<>();
        if (incluirTodos && etiquetaTodos != null && !etiquetaTodos.isBlank()) {
            datos.add(etiquetaTodos);
        }

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                String v = rs.getString(1);
                if (v != null && !v.isBlank()) datos.add(v);
            }

        } catch (SQLException e) {
            System.err.println("[Catalogos] Error al cargar: " + e.getMessage());

            // Fallbacks suaves por catálogo (solo si falla la conexión/consulta)
            if (sql.contains("FROM tipo_empresa")) {
                return new String[]{"Todos", "Tecnológica", "Comercial", "Industrial", "Servicios", "Financiera"};
            }
            if (sql.contains("FROM area_interes")) {
                return new String[]{"Todos", "Desarrollo de Software", "Administración", "Contabilidad", "Mercadotecnia",
                        "Recursos Humanos", "Logística"};
            }
            if (sql.contains("FROM ubicacion")) {
                return new String[]{"Todos", "Aguascalientes", "Baja California", "Guerrero", "Ciudad de México", "Estado de México"};
            }
            if (sql.contains("FROM carrera")) {
                return new String[]{"Todos",
                        "Ingeniería en Tecnologías de la Información e Innovación Digital",
                        "Licenciatura en Negocios y Mercadotecnia",
                        "Licenciatura en Contaduría",
                        "Licenciatura en Administración"};
            }
        }
        return datos.toArray(new String[0]);
    }

    private static int getIdByNombre(String sql, String nombre) {
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nombre);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[Catalogos] Error getIdByNombre: " + e.getMessage());
        }
        return 0;
    }

    private static String getNombreById(String sql, int id) {
        if (id <= 0) return "";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getString(1);
            }
        } catch (SQLException e) {
            System.err.println("[Catalogos] Error getNombreById: " + e.getMessage());
        }
        return "";
    }

    // ============================================================
    // MÉTODO DE VERIFICACIÓN (robusto ante catálogos vacíos)
    // ============================================================

    public static void verificarSincronizacion() {
        System.out.println("=== VERIFICACIÓN DE CATÁLOGOS ===");
        String[] tipos = getTIPOS_EMPRESA();
        String[] areas = getAREAS_INTERES();
        String[] ubis  = getUBICACIONES();
        String[] carrs = getCARRERAS();

        System.out.println("Tipos de Empresa: " + tipos.length + " elementos");
        System.out.println("Áreas de Interés: " + areas.length + " elementos");
        System.out.println("Ubicaciones: " + ubis.length + " elementos");
        System.out.println("Carreras: " + carrs.length + " elementos");

        System.out.println("\nPrimeros elementos (si existen):");
        if (tipos.length > 1) System.out.println("Primer tipo: " + tipos[1]);
        if (areas.length > 1) System.out.println("Primera área: " + areas[1]);
        if (ubis.length  > 1) System.out.println("Primera ubicación: " + ubis[1]);
        if (carrs.length > 1) System.out.println("Primera carrera: " + carrs[1]);
    }

    private Catalogos() {} // no instanciable
}
