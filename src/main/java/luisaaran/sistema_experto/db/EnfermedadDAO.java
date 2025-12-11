package luisaaran.sistema_experto.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import luisaaran.sistema_experto.entidades.Enfermedad;
import luisaaran.sistema_experto.entidades.Categoria;
import luisaaran.sistema_experto.entidades.Recomendacion;
import luisaaran.sistema_experto.entidades.Sintoma;
import luisaaran.sistema_experto.utilidades.UtilidadesTexto;

/**
 * Acceso a datos para enfermedades.
 * @author luisaAran
 */
public class EnfermedadDAO {
    private Connection conexion;
    public EnfermedadDAO(){
        this.conexion = MySQL.getInstancia().getConexion();
    }

    public int crearEnfermedad(String nombre, String categoria, List<String> sintomas, List<String> recomendaciones) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la enfermedad es obligatorio");
        }
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoría es obligatoria");
        }
        try {
            String nombreNorm = UtilidadesTexto.normalizarParaBd(nombre);
            Integer existente = buscarIdPorNombre("enfermedades", nombreNorm);
            if (existente != null) {
                throw new IllegalArgumentException("Ya existe una enfermedad con ese nombre");
            }

            int categoriaId = asegurarCategoria(categoria);
            int enfermedadId = insertarEnfermedad(nombreNorm, categoriaId);

            Set<Integer> sintomasIds = asegurarSintomas(sintomas);
            Set<Integer> recsIds = asegurarRecomendaciones(recomendaciones);

            vincularSintomas(enfermedadId, sintomasIds);
            vincularRecomendaciones(enfermedadId, recsIds);

            return enfermedadId;
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear enfermedad", e);
        }
    }
    public List<Enfermedad> obtenerEnfermedades(){
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT enfermedades.id, enfermedades.nombre, ");
        sql.append("categorias.id, categorias.nombre, ");
        sql.append("sintomas.id, sintomas.nombre, ");
        sql.append("recomendaciones.id, recomendaciones.descripcion ");
        sql.append("FROM enfermedades ");
        sql.append("LEFT JOIN categorias ON enfermedades.categoria_id = categorias.id ");
        sql.append("LEFT JOIN enfermedad_sintoma ON enfermedad_sintoma.enfermedad_id = enfermedades.id ");
        sql.append("LEFT JOIN sintomas ON sintomas.id = enfermedad_sintoma.sintoma_id ");
        sql.append("LEFT JOIN enfermedad_recomendacion ON enfermedad_recomendacion.enfermedad_id = enfermedades.id ");
        sql.append("LEFT JOIN recomendaciones ON recomendaciones.id = enfermedad_recomendacion.recomendacion_id ");
        sql.append("ORDER BY enfermedades.id");
        List<Enfermedad> enfermedades = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int idEnfermedad = rs.getInt(1);
                Enfermedad enfermedad = buscarEnfermedadPorId(enfermedades, idEnfermedad);
                if (enfermedad == null) {
                    enfermedad = new Enfermedad();
                    enfermedad.setId(idEnfermedad);
                    enfermedad.setNombre(rs.getString(2));

                    Categoria categoria = new Categoria();
                    categoria.setId(rs.getInt(3));
                    categoria.setNombre(rs.getString(4));
                    enfermedad.setCategoria(categoria);

                    enfermedad.setSintoma(new ArrayList<>());
                    enfermedad.setRecomendaciones(new ArrayList<>());
                    enfermedades.add(enfermedad);
                }
                rs.getInt(5);
                if (!rs.wasNull()) {
                    String sintomaNombre = rs.getString(6);
                    agregarSintomaSiFalta(enfermedad, sintomaNombre);
                }
                int recomendacionId = rs.getInt(7);
                if (!rs.wasNull()) {
                    String recomendacionDescripcion = rs.getString(8);
                    agregarRecomendacionSiFalta(enfermedad, recomendacionId, recomendacionDescripcion);
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al obtener enfermedades", ex);
        }
        return enfermedades;
    }

    public List<Sintoma> obtenerSintomas(){
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT id, nombre ");
        sql.append("FROM sintomas ");
        sql.append("ORDER BY nombre");

        List<Sintoma> sintomas = new ArrayList<>();

        try (PreparedStatement ps = conexion.prepareStatement(sql.toString());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Sintoma sintoma = new Sintoma();
                sintoma.setId(rs.getInt(1));
                sintoma.setNombre(rs.getString(2));
                sintomas.add(sintoma);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al obtener sintomas", ex);
        }

        return sintomas;
    }

    public Enfermedad obtenerEnfermedadPorId(int enfermedadId) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT e.id, e.nombre, c.id, c.nombre, s.id, s.nombre, r.id, r.descripcion ");
        sql.append("FROM enfermedades e ");
        sql.append("LEFT JOIN categorias c ON e.categoria_id = c.id ");
        sql.append("LEFT JOIN enfermedad_sintoma es ON es.enfermedad_id = e.id ");
        sql.append("LEFT JOIN sintomas s ON s.id = es.sintoma_id ");
        sql.append("LEFT JOIN enfermedad_recomendacion er ON er.enfermedad_id = e.id ");
        sql.append("LEFT JOIN recomendaciones r ON r.id = er.recomendacion_id ");
        sql.append("WHERE e.id = ?");

        Enfermedad enfermedad = null;
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            ps.setInt(1, enfermedadId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (enfermedad == null) {
                        enfermedad = new Enfermedad();
                        enfermedad.setId(rs.getInt(1));
                        enfermedad.setNombre(rs.getString(2));

                        Categoria categoria = new Categoria();
                        categoria.setId(rs.getInt(3));
                        categoria.setNombre(rs.getString(4));
                        enfermedad.setCategoria(categoria);

                        enfermedad.setSintoma(new ArrayList<>());
                        enfermedad.setRecomendaciones(new ArrayList<>());
                    }

                    int sintomaId = rs.getInt(5);
                    if (!rs.wasNull()) {
                        Sintoma sintoma = new Sintoma();
                        sintoma.setId(sintomaId);
                        sintoma.setNombre(rs.getString(6));
                        enfermedad.getSintoma().add(sintoma);
                    }

                    int recId = rs.getInt(7);
                    if (!rs.wasNull()) {
                        Recomendacion rec = new Recomendacion();
                        rec.setId(recId);
                        rec.setDescripcion(rs.getString(8));
                        enfermedad.getRecomendaciones().add(rec);
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Error al obtener enfermedad", ex);
        }
        return enfermedad;
    }

    private int asegurarCategoria(String categoria) throws SQLException {
        String nombreCat = UtilidadesTexto.normalizarParaBd(categoria);
        Integer existente = buscarIdPorNombre("categorias", nombreCat);
        if (existente != null) {
            return existente;
        }
        String sql = "INSERT INTO categorias (nombre) VALUES (?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreCat);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear la categoría");
    }

    private int insertarEnfermedad(String nombreNorm, int categoriaId) throws SQLException {
        String sql = "INSERT INTO enfermedades (nombre, categoria_id) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreNorm);
            ps.setInt(2, categoriaId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear la enfermedad");
    }

    private Set<Integer> asegurarSintomas(List<String> sintomas) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        if (sintomas == null) return ids;
        for (String s : sintomas) {
            if (s == null || s.trim().isEmpty()) continue;
            String norm = UtilidadesTexto.normalizarParaBd(s);
            Integer id = buscarIdPorNombre("sintomas", norm);
            if (id == null) {
                id = insertarSimple("sintomas", "nombre", norm);
            }
            ids.add(id);
        }
        return ids;
    }

    private Set<Integer> asegurarRecomendaciones(List<String> recs) throws SQLException {
        Set<Integer> ids = new HashSet<>();
        if (recs == null) return ids;
        for (String r : recs) {
            if (r == null || r.trim().isEmpty()) continue;
            String norm = UtilidadesTexto.normalizarParaBd(r);
            Integer id = buscarIdPorDescripcion(norm);
            if (id == null) {
                id = insertarSimple("recomendaciones", "descripcion", norm);
            }
            ids.add(id);
        }
        return ids;
    }

    private void vincularSintomas(int enfermedadId, Set<Integer> sintomasIds) throws SQLException {
        if (sintomasIds.isEmpty()) return;
        String sql = "INSERT INTO enfermedad_sintoma (enfermedad_id, sintoma_id) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (Integer id : sintomasIds) {
                if (existeRelacion("enfermedad_sintoma", "enfermedad_id", enfermedadId, "sintoma_id", id)) {
                    continue;
                }
                ps.setInt(1, enfermedadId);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
    }

    private void vincularRecomendaciones(int enfermedadId, Set<Integer> recsIds) throws SQLException {
        if (recsIds.isEmpty()) return;
        String sql = "INSERT INTO enfermedad_recomendacion (enfermedad_id, recomendacion_id) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (Integer id : recsIds) {
                if (existeRelacion("enfermedad_recomendacion", "enfermedad_id", enfermedadId, "recomendacion_id", id)) {
                    continue;
                }
                ps.setInt(1, enfermedadId);
                ps.setInt(2, id);
                ps.executeUpdate();
            }
        }
    }

    private boolean existeRelacion(String tabla, String campo1, int val1, String campo2, int val2) throws SQLException {
        String sql = "SELECT 1 FROM " + tabla + " WHERE " + campo1 + " = ? AND " + campo2 + " = ? LIMIT 1";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, val1);
            ps.setInt(2, val2);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Integer buscarIdPorNombre(String tabla, String nombreNorm) throws SQLException {
        String sql = "SELECT id FROM " + tabla + " WHERE nombre = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombreNorm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    private Integer buscarIdPorDescripcion(String descNorm) throws SQLException {
        String sql = "SELECT id FROM recomendaciones WHERE descripcion = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, descNorm);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return null;
    }

    private int insertarSimple(String tabla, String campo, String valor) throws SQLException {
        String sql = "INSERT INTO " + tabla + " (" + campo + ") VALUES (?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, valor);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("No se pudo insertar en " + tabla);
    }

    private Enfermedad buscarEnfermedadPorId(List<Enfermedad> lista, int id) {
        for (Enfermedad enfermedad : lista) {
            if (enfermedad.getId() == id) {
                return enfermedad;
            }
        }
        return null;
    }

    private void agregarSintomaSiFalta(Enfermedad enf, String nombre) {
        List<Sintoma> lista = enf.getSintoma();
        for (Sintoma s : lista) {
            if (s != null && s.getNombre() != null && s.getNombre().equals(nombre)) {
                return;
            }
        }
        Sintoma sintoma = new Sintoma();
        sintoma.setNombre(nombre);
        lista.add(sintoma);
    }

    private void agregarRecomendacionSiFalta(Enfermedad enf, int id, String desc) {
        List<Recomendacion> lista = enf.getRecomendaciones();
        for (Recomendacion r : lista) {
            if (r != null && r.getDescripcion() != null && r.getDescripcion().equals(desc)) {
                return;
            }
        }
        Recomendacion rec = new Recomendacion();
        rec.setId(id);
        rec.setDescripcion(desc);
        lista.add(rec);
    }
}
