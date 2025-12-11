package luisaaran.sistema_experto.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

import luisaaran.sistema_experto.entidades.Categoria;
import luisaaran.sistema_experto.entidades.Enfermedad;
import luisaaran.sistema_experto.entidades.Diagnostico;
import luisaaran.sistema_experto.entidades.Paciente;
import luisaaran.sistema_experto.entidades.Sintoma;
import luisaaran.sistema_experto.utilidades.UtilidadesTexto;

/**
 * Acceso a datos para diagnósticos.
 * @author luisaAran
 */
public class DiagnosticoDAO {

    private final Connection conexion;

    public DiagnosticoDAO() {
        this.conexion = MySQL.getInstancia().getConexion();
    }

    public Diagnostico guardarDiagnostico(Paciente paciente, Diagnostico diagnostico) {
        if (paciente == null) {
            throw new IllegalArgumentException("El paciente es requerido");
        }
        if (diagnostico == null) {
            throw new IllegalArgumentException("El diagnóstico es requerido");
        }
        List<Enfermedad> enfermedades = diagnostico.getEnfermedadesDiagnostico();
        List<Sintoma> sintomas = diagnostico.getSintomasIngresados();
        if (enfermedades == null || enfermedades.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos una enfermedad para el diagnóstico");
        }
        if (sintomas == null || sintomas.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos un síntoma ingresado");
        }

        try {
            int pacienteId = asegurarPaciente(paciente);
            asegurarEnfermedades(enfermedades);
            asegurarSintomas(sintomas);

            int diagnosticoId = insertarDiagnostico(pacienteId);
            vincularEnfermedades(diagnosticoId, enfermedades);
            vincularSintomas(diagnosticoId, sintomas);
            diagnostico.setId(diagnosticoId);
            diagnostico.setEnfermedadesDiagnostico(enfermedades);
            diagnostico.setSintomasIngresados(sintomas);
            return diagnostico;
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar diagnóstico", e);
        }
    }

    public List<Diagnostico> obtenerDiagnosticosPorPaciente(String nombreIngresado, int edad) {
        String nombreNormalizado = UtilidadesTexto.normalizarParaBd(nombreIngresado);
        if (nombreNormalizado.isEmpty() || edad <= 0) {
            return new ArrayList<>();
        }

        List<Integer> ids = new ArrayList<>();
        String sqlIds = "SELECT d.id FROM diagnosticos d JOIN pacientes p ON p.id = d.paciente_id WHERE p.nombre = ? AND p.edad = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sqlIds)) {
            ps.setString(1, nombreNormalizado);
            ps.setInt(2, edad);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener diagnósticos", e);
        }

        List<Diagnostico> diagnosticos = new ArrayList<>();
        for (Integer id : ids) {
            Diagnostico d = new Diagnostico();
            d.setId(id);
            d.setSintomasIngresados(obtenerSintomasDeDiagnostico(id));
            d.setEnfermedadesDiagnostico(obtenerEnfermedadesDeDiagnostico(id));
            diagnosticos.add(d);
        }
        return diagnosticos;
    }

    public List<EstadisticaItem> obtenerSintomasFrecuentes(int limite) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT s.nombre, COUNT(*) AS cnt ");
        sql.append("FROM diagnostico_sintoma ds ");
        sql.append("JOIN sintomas s ON s.id = ds.sintoma_id ");
        sql.append("GROUP BY s.id, s.nombre ");
        sql.append("ORDER BY cnt DESC ");
        if (limite > 0) {
            sql.append("LIMIT ?");
        }

        List<EstadisticaItem> items = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            if (limite > 0) {
                ps.setInt(1, limite);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EstadisticaItem item = new EstadisticaItem();
                    item.setNombre(rs.getString(1));
                    item.setConteo(rs.getInt(2));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener síntomas frecuentes", e);
        }
        return items;
    }

    public List<EstadisticaItem> obtenerEnfermedadesFrecuentes(int limite) {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT e.nombre, COUNT(*) AS cnt ");
        sql.append("FROM diagnostico_enfermedad de ");
        sql.append("JOIN enfermedades e ON e.id = de.enfermedad_id ");
        sql.append("GROUP BY e.id, e.nombre ");
        sql.append("ORDER BY cnt DESC ");
        if (limite > 0) {
            sql.append("LIMIT ?");
        }

        List<EstadisticaItem> items = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            if (limite > 0) {
                ps.setInt(1, limite);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    EstadisticaItem item = new EstadisticaItem();
                    item.setNombre(rs.getString(1));
                    item.setConteo(rs.getInt(2));
                    items.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener enfermedades frecuentes", e);
        }
        return items;
    }

    private int asegurarPaciente(Paciente paciente) throws SQLException {
        String nombreNormalizado = UtilidadesTexto.normalizarParaBd(paciente.getNombre());
        int edad = paciente.getEdad();

        Integer existente = buscarIdPaciente(nombreNormalizado, edad);
        if (existente != null) {
            paciente.setId(existente);
            paciente.setNombre(nombreNormalizado);
            return existente;
        }

        String sql = "INSERT INTO pacientes (nombre, edad) VALUES (?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombreNormalizado);
            ps.setInt(2, edad);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    paciente.setId(id);
                    paciente.setNombre(nombreNormalizado);
                    return id;
                }
            }
        }
        throw new SQLException("No se pudo crear el paciente");
    }

    private Integer buscarIdPaciente(String nombreNormalizado, int edad) throws SQLException {
        String sql = "SELECT id FROM pacientes WHERE nombre = ? AND edad = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombreNormalizado);
            ps.setInt(2, edad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return null;
    }

    private void asegurarEnfermedades(List<Enfermedad> enfermedades) throws SQLException {
        for (Enfermedad e : enfermedades) {
            if (e == null) continue;
            if (e.getId() == 0) {
                Integer id = buscarIdPorNombre("enfermedades", e.getNombre());
                if (id != null) {
                    e.setId(id);
                } else {
                    throw new SQLException("No se encontró la enfermedad en base de datos: " + e.getNombre());
                }
            }
            Categoria cat = e.getCategoria();
            if (cat != null && cat.getId() == 0) {
                Integer idCat = buscarIdPorNombre("categorias", cat.getNombre());
                if (idCat != null) {
                    cat.setId(idCat);
                } else {
                    throw new SQLException("No se encontró la categoría en base de datos: " + cat.getNombre());
                }
            }
        }
    }

    private void asegurarSintomas(List<Sintoma> sintomas) throws SQLException {
        for (Sintoma s : sintomas) {
            if (s == null) continue;
            if (s.getId() == 0) {
                Integer id = buscarIdPorNombre("sintomas", s.getNombre());
                if (id != null) {
                    s.setId(id);
                } else {
                    throw new SQLException("No se encontró el síntoma en base de datos: " + s.getNombre());
                }
            }
        }
    }

    private Integer buscarIdPorNombre(String tabla, String nombre) throws SQLException {
        String normalizado = UtilidadesTexto.normalizarParaBd(nombre);
        String sql = "SELECT id FROM " + tabla + " WHERE nombre = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, normalizado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return null;
    }

    private int insertarDiagnostico(int pacienteId) throws SQLException {
        String sql = "INSERT INTO diagnosticos (paciente_id) VALUES (?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pacienteId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo crear el diagnóstico");
    }

    private void vincularEnfermedades(int diagnosticoId, List<Enfermedad> enfermedades) throws SQLException {
        String sql = "INSERT INTO diagnostico_enfermedad (diagnostico_id, enfermedad_id) VALUES (?, ?)";
        Set<Integer> usados = new HashSet<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (Enfermedad e : enfermedades) {
                if (e == null || e.getId() == 0) {
                    continue;
                }
                if (usados.contains(e.getId())) {
                    continue;
                }
                usados.add(e.getId());
                if (existeRelacion("diagnostico_enfermedad", "diagnostico_id", diagnosticoId, "enfermedad_id", e.getId())) {
                    continue;
                }
                ps.setInt(1, diagnosticoId);
                ps.setInt(2, e.getId());
                ps.executeUpdate();
            }
        }
    }

    private void vincularSintomas(int diagnosticoId, List<Sintoma> sintomas) throws SQLException {
        String sql = "INSERT INTO diagnostico_sintoma (diagnostico_id, sintoma_id) VALUES (?, ?)";
        Set<Integer> usados = new HashSet<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            for (Sintoma s : sintomas) {
                if (s == null || s.getId() == 0) {
                    continue;
                }
                if (usados.contains(s.getId())) {
                    continue;
                }
                usados.add(s.getId());
                if (existeRelacion("diagnostico_sintoma", "diagnostico_id", diagnosticoId, "sintoma_id", s.getId())) {
                    continue;
                }
                ps.setInt(1, diagnosticoId);
                ps.setInt(2, s.getId());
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

    private List<Sintoma> obtenerSintomasDeDiagnostico(int diagnosticoId) throws RuntimeException {
        String sql = "SELECT s.id, s.nombre FROM diagnostico_sintoma ds JOIN sintomas s ON s.id = ds.sintoma_id WHERE ds.diagnostico_id = ?";
        List<Sintoma> lista = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, diagnosticoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Sintoma s = new Sintoma();
                    s.setId(rs.getInt(1));
                    s.setNombre(rs.getString(2));
                    lista.add(s);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener síntomas del diagnóstico", e);
        }
        return lista;
    }

    private List<Enfermedad> obtenerEnfermedadesDeDiagnostico(int diagnosticoId) throws RuntimeException {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT e.id, e.nombre, c.id, c.nombre ");
        sql.append("FROM diagnostico_enfermedad de ");
        sql.append("JOIN enfermedades e ON e.id = de.enfermedad_id ");
        sql.append("LEFT JOIN categorias c ON c.id = e.categoria_id ");
        sql.append("WHERE de.diagnostico_id = ?");

        List<Enfermedad> lista = new ArrayList<>();
        try (PreparedStatement ps = conexion.prepareStatement(sql.toString())) {
            ps.setInt(1, diagnosticoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Enfermedad e = new Enfermedad();
                    e.setId(rs.getInt(1));
                    e.setNombre(rs.getString(2));
                    int catId = rs.getInt(3);
                    if (!rs.wasNull()) {
                        Categoria cat = new Categoria();
                        cat.setId(catId);
                        cat.setNombre(rs.getString(4));
                        e.setCategoria(cat);
                    }
                    lista.add(e);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener enfermedades del diagnóstico", e);
        }
        return lista;
    }

    // Removed local normalizar; use TextUtils.normalizeForDb

    public static class EstadisticaItem {
        private String nombre;
        private int conteo;

        public String getNombre() { return nombre; }
        public void setNombre(String nombre) { this.nombre = nombre; }
        public int getConteo() { return conteo; }
        public void setConteo(int conteo) { this.conteo = conteo; }
    }
}
