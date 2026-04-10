package modelo.dao;

import modelo.ConexionBD;
import modelo.Empresa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {

    /* ============================================================
       CONEXIÓN
       ============================================================ */
    private Connection getConnection() throws SQLException {
        return ConexionBD.getConnection();
    }

    public EmpresaDAO() {}

    /* ============================================================
       LISTAR CON FILTROS (por NOMBRE de catálogos)
       ============================================================ */
    public List<Empresa> listarConFiltros(String tipo, String area, String ubic, String carrera) throws SQLException {
        List<Empresa> lista = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("""
            SELECT e.id, e.nombre_empresa,
                   e.calle, e.numero, e.colonia, e.cp, e.ciudad,
                   e.telefono_principal, e.telefono_secundario, e.correo_electronico,
                   e.representante, e.estatus,
                   te.nombre AS tipo_empresa, ai.nombre AS area_interes, u.nombre AS ubicacion,
                   GROUP_CONCAT(DISTINCT c.nombre ORDER BY c.nombre SEPARATOR ', ') AS carreras
            FROM empresa e
            LEFT JOIN tipo_empresa te ON e.tipo_empresa_id = te.id
            LEFT JOIN area_interes ai ON e.area_interes_id = ai.id
            LEFT JOIN ubicacion u ON e.ubicacion_id = u.id
            LEFT JOIN empresa_carrera ec ON e.id = ec.empresa_id
            LEFT JOIN carrera c ON ec.carrera_id = c.id
            WHERE 1=1
        """);

        List<Object> params = new ArrayList<>();
        if (tipo != null && !"Todos".equalsIgnoreCase(tipo))   { sql.append(" AND te.nombre = ?"); params.add(tipo); }
        if (area != null && !"Todos".equalsIgnoreCase(area))   { sql.append(" AND ai.nombre = ?"); params.add(area); }
        if (ubic != null && !"Todos".equalsIgnoreCase(ubic))   { sql.append(" AND u.nombre  = ?"); params.add(ubic); }
        if (carrera != null && !"Todos".equalsIgnoreCase(carrera)) { sql.append(" AND c.nombre = ?"); params.add(carrera); }

        sql.append(" GROUP BY e.id ORDER BY e.id ASC");

        try (Connection cn = getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {

            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Empresa e = new Empresa();
                    e.setId(rs.getInt("id"));
                    e.setNombreEmpresa(rs.getString("nombre_empresa"));
                    e.setCalle(rs.getString("calle"));
                    e.setNumero(rs.getString("numero"));
                    e.setColonia(rs.getString("colonia"));
                    e.setCp(rs.getString("cp"));
                    e.setCiudad(rs.getString("ciudad"));
                    e.setTelefono1(rs.getString("telefono_principal"));
                    e.setTelefono2(rs.getString("telefono_secundario"));
                    e.setCorreoElectronico(rs.getString("correo_electronico"));
                    e.setRepresentante(rs.getString("representante"));
                    e.setEstatus(rs.getString("estatus"));
                    e.setTipoEmpresa(rs.getString("tipo_empresa"));
                    e.setAreaInteres(rs.getString("area_interes"));
                    e.setUbicacion(rs.getString("ubicacion"));

                    String carreras = rs.getString("carreras");
                    if (carreras != null && !carreras.isBlank()) {
                        String[] parts = carreras.split(",\\s*");
                        List<String> list = new ArrayList<>();
                        for (String p : parts) list.add(p);
                        e.setCarrerasAplicables(list);
                    }
                    lista.add(e);
                }
            }
        }
        return lista;
    }

    /* ============================================================
       OBTENER POR ID (con nombres de catálogos y carreras)
       ============================================================ */
    public Empresa obtenerPorId(int id) throws SQLException {
        String sql = """
            SELECT e.id, e.nombre_empresa,
                   e.calle, e.numero, e.colonia, e.cp, e.ciudad,
                   e.telefono_principal, e.telefono_secundario, e.correo_electronico,
                   e.representante, e.estatus,
                   te.nombre AS tipo_empresa, ai.nombre AS area_interes, u.nombre AS ubicacion,
                   GROUP_CONCAT(DISTINCT c.nombre ORDER BY c.nombre SEPARATOR ', ') AS carreras
            FROM empresa e
            LEFT JOIN tipo_empresa te ON e.tipo_empresa_id = te.id
            LEFT JOIN area_interes ai ON e.area_interes_id = ai.id
            LEFT JOIN ubicacion u ON e.ubicacion_id = u.id
            LEFT JOIN empresa_carrera ec ON e.id = ec.empresa_id
            LEFT JOIN carrera c ON ec.carrera_id = c.id
            WHERE e.id = ?
            GROUP BY e.id
        """;

        try (Connection cn = getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                Empresa e = new Empresa();
                e.setId(rs.getInt("id"));
                e.setNombreEmpresa(rs.getString("nombre_empresa"));
                e.setCalle(rs.getString("calle"));
                e.setNumero(rs.getString("numero"));
                e.setColonia(rs.getString("colonia"));
                e.setCp(rs.getString("cp"));
                e.setCiudad(rs.getString("ciudad"));
                e.setTelefono1(rs.getString("telefono_principal"));
                e.setTelefono2(rs.getString("telefono_secundario"));
                e.setCorreoElectronico(rs.getString("correo_electronico"));
                e.setRepresentante(rs.getString("representante"));
                e.setEstatus(rs.getString("estatus"));
                e.setTipoEmpresa(rs.getString("tipo_empresa"));
                e.setAreaInteres(rs.getString("area_interes"));
                e.setUbicacion(rs.getString("ubicacion"));

                String carreras = rs.getString("carreras");
                List<String> list = new ArrayList<>();
                if (carreras != null && !carreras.isBlank()) {
                    for (String p : carreras.split(",\\s*")) list.add(p);
                }
                e.setCarrerasAplicables(list);
                return e;
            }
        }
    }

    /* ============================================================
       ESTATUS / ELIMINACIÓN
       ============================================================ */
    public boolean updateEstatus(int idEmpresa, String nuevoEstatus) {
        String sql = "UPDATE empresa SET estatus = ? WHERE id = ?";
        try (Connection cn = getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstatus);
            ps.setInt(2, idEmpresa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Error actualizando estatus: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarSoloEmpresa(int idEmpresa) {
        String sql = "DELETE FROM empresa WHERE id = ?";
        try (Connection cn = getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idEmpresa);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ No se pudo eliminar empresa: " + e.getMessage());
            return false;
        }
    }

    /* ============================================================
       Cálculo del MENOR ID disponible (1,2,3.. con huecos)
       ============================================================ */
    private int getNextFreeEmpresaId(Connection conn) throws SQLException {
        // Devuelve el menor entero positivo que NO exista en empresa.id
        String sql = """
            SELECT COALESCE(
              (SELECT MIN(candidato) FROM (
                 SELECT 1 AS candidato
                 UNION ALL
                 SELECT e.id + 1 AS candidato FROM empresa e
               ) s
               LEFT JOIN empresa e2 ON e2.id = s.candidato
               WHERE e2.id IS NULL
              ),
              1
            ) AS next_id
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
            return 1;
        }
    }

    /* ============================================================
       INSERTAR por NOMBRES (reasigna id libre más pequeño)
       ============================================================ */
    public boolean insertar(Empresa emp) throws SQLException {
        // Nota: insertamos el id explícitamente
        String sqlEmpresa = """
            INSERT INTO empresa 
            (id, nombre_empresa, calle, numero, colonia, cp, ciudad, 
             telefono_principal, telefono_secundario, correo_electronico, 
             representante, estatus, 
             tipo_empresa_id, area_interes_id, ubicacion_id) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 
                (SELECT id FROM tipo_empresa   WHERE nombre = ?), 
                (SELECT id FROM area_interes   WHERE nombre = ?), 
                (SELECT id FROM ubicacion      WHERE nombre = ?))
        """;

        try (Connection conn = getConnection()) {
            if (conn == null) throw new SQLException("No se pudo obtener conexión");
            conn.setAutoCommit(false);

            int empresaId = getNextFreeEmpresaId(conn);

            try (PreparedStatement ps = conn.prepareStatement(sqlEmpresa)) {
                int i = 1;
                ps.setInt(i++, empresaId);
                ps.setString(i++, emp.getNombreEmpresa());
                ps.setString(i++, emp.getCalle());
                ps.setString(i++, emp.getNumero());
                ps.setString(i++, emp.getColonia());
                ps.setString(i++, emp.getCp());
                ps.setString(i++, emp.getCiudad());
                ps.setString(i++, emp.getTelefono1());
                ps.setString(i++, emp.getTelefono2());
                ps.setString(i++, emp.getCorreoElectronico());
                ps.setString(i++, emp.getRepresentante());
                ps.setString(i++, emp.getEstatus());
                ps.setString(i++, emp.getTipoEmpresa());
                ps.setString(i++, emp.getAreaInteres());
                ps.setString(i++, emp.getUbicacion());

                if (ps.executeUpdate() == 0) { conn.rollback(); throw new SQLException("No se pudo insertar la empresa"); }
            }

            if (emp.getCarrerasAplicables() != null && !emp.getCarrerasAplicables().isEmpty()) {
                String sqlCarr = "INSERT INTO empresa_carrera (empresa_id, carrera_id) " +
                                 "SELECT ?, id FROM carrera WHERE nombre = ?";
                try (PreparedStatement psCarr = conn.prepareStatement(sqlCarr)) {
                    for (String nombreCarrera : emp.getCarrerasAplicables()) {
                        if (nombreCarrera == null || nombreCarrera.isBlank()) continue;
                        psCarr.setInt(1, empresaId);
                        psCarr.setString(2, nombreCarrera.trim());
                        psCarr.addBatch();
                    }
                    psCarr.executeBatch();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        }
    }

    /* ============================================================
       INSERTAR por IDs de carrera (compat con “Validar sugerencias”)
       ============================================================ */
    public boolean insertarConCarreraIds(Empresa emp, List<Integer> carreraIds) throws SQLException {
        String sqlEmpresa = """
            INSERT INTO empresa 
            (id, nombre_empresa, calle, numero, colonia, cp, ciudad, 
             telefono_principal, telefono_secundario, correo_electronico, 
             representante, estatus, 
             tipo_empresa_id, area_interes_id, ubicacion_id) 
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 
                (SELECT id FROM tipo_empresa WHERE nombre = ?), 
                (SELECT id FROM area_interes WHERE nombre = ?), 
                (SELECT id FROM ubicacion    WHERE nombre = ?))
        """;

        try (Connection conn = getConnection()) {
            if (conn == null) throw new SQLException("No se pudo obtener conexión");
            conn.setAutoCommit(false);

            int empresaId = getNextFreeEmpresaId(conn);

            try (PreparedStatement ps = conn.prepareStatement(sqlEmpresa)) {
                int i = 1;
                ps.setInt(i++, empresaId);
                ps.setString(i++, emp.getNombreEmpresa());
                ps.setString(i++, emp.getCalle());
                ps.setString(i++, emp.getNumero());
                ps.setString(i++, emp.getColonia());
                ps.setString(i++, emp.getCp());
                ps.setString(i++, emp.getCiudad());
                ps.setString(i++, emp.getTelefono1());
                ps.setString(i++, emp.getTelefono2());
                ps.setString(i++, emp.getCorreoElectronico());
                ps.setString(i++, emp.getRepresentante());
                ps.setString(i++, emp.getEstatus());
                ps.setString(i++, emp.getTipoEmpresa());
                ps.setString(i++, emp.getAreaInteres());
                ps.setString(i++, emp.getUbicacion());

                if (ps.executeUpdate() == 0) { conn.rollback(); throw new SQLException("No se pudo insertar la empresa"); }
            }

            if (carreraIds != null && !carreraIds.isEmpty()) {
                String sqlCarr = "INSERT INTO empresa_carrera (empresa_id, carrera_id) VALUES (?, ?)";
                try (PreparedStatement psCarr = conn.prepareStatement(sqlCarr)) {
                    for (Integer idCarr : carreraIds) {
                        if (idCarr == null || idCarr <= 0) continue;
                        psCarr.setInt(1, empresaId);
                        psCarr.setInt(2, idCarr);
                        psCarr.addBatch();
                    }
                    psCarr.executeBatch();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        }
    }

    /* ============================================================
       ACTUALIZAR (edición por NOMBRES) + reescribir carreras
       ============================================================ */
    public boolean actualizar(Empresa emp) throws SQLException {
        String sqlUpdate = """
            UPDATE empresa SET
              nombre_empresa=?, calle=?, numero=?, colonia=?, cp=?, ciudad=?,
              telefono_principal=?, telefono_secundario=?, correo_electronico=?,
              representante=?, estatus=?,
              tipo_empresa_id=(SELECT id FROM tipo_empresa WHERE nombre=?),
              area_interes_id=(SELECT id FROM area_interes WHERE nombre=?),
              ubicacion_id=(SELECT id FROM ubicacion WHERE nombre=?)
            WHERE id=?
        """;

        try (Connection conn = getConnection()) {
            if (conn == null) throw new SQLException("No se pudo obtener conexión");
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sqlUpdate)) {
                ps.setString(1, emp.getNombreEmpresa());
                ps.setString(2, emp.getCalle());
                ps.setString(3, emp.getNumero());
                ps.setString(4, emp.getColonia());
                ps.setString(5, emp.getCp());
                ps.setString(6, emp.getCiudad());
                ps.setString(7, emp.getTelefono1());
                ps.setString(8, emp.getTelefono2());
                ps.setString(9, emp.getCorreoElectronico());
                ps.setString(10, emp.getRepresentante());
                ps.setString(11, emp.getEstatus());
                ps.setString(12, emp.getTipoEmpresa());
                ps.setString(13, emp.getAreaInteres());
                ps.setString(14, emp.getUbicacion());
                ps.setInt(15, emp.getId());
                ps.executeUpdate();
            }

            try (PreparedStatement del = conn.prepareStatement("DELETE FROM empresa_carrera WHERE empresa_id=?")) {
                del.setInt(1, emp.getId());
                del.executeUpdate();
            }
            if (emp.getCarrerasAplicables() != null && !emp.getCarrerasAplicables().isEmpty()) {
                String ins = "INSERT INTO empresa_carrera(empresa_id, carrera_id) " +
                             "SELECT ?, id FROM carrera WHERE nombre = ?";
                try (PreparedStatement ps = conn.prepareStatement(ins)) {
                    for (String nombre : emp.getCarrerasAplicables()) {
                        if (nombre == null || nombre.isBlank()) continue;
                        ps.setInt(1, emp.getId());
                        ps.setString(2, nombre.trim());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);
            return true;
        }
    }
}
