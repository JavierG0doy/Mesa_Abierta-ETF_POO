package cl.evaluacion.mesaabierta.dao;

import cl.evaluacion.mesaabierta.config.ConexionBD;
import cl.evaluacion.mesaabierta.model.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ActividadMesaJdbcDAO implements ActividadMesaDAO {

    @Override
    public List<ActividadMesa> obtenerTodos () {
        List<ActividadMesa> actividades = new ArrayList<> ();
        String sql = """
                SELECT a.codigo,
                       ta.nombre AS tipo,
                       ea.nombre AS estado,
                       g.id AS grupo_id,
                       g.codigo AS grupo_codigo,
                       g.nombre AS grupo_nombre,
                       a.descripcion,
                       a.fecha_registro,
                       a.participantes,
                       a.duracion_horas,
                       to_t.rondas,
                       to_t.formato,
                       tl.nivel,
                       tl.materiales
                  FROM actividad_mesa a
                  INNER JOIN tipo_actividad ta ON a.id_tipo = ta.id_tipo
                  INNER JOIN estado_actividad ea ON a.id_estado = ea.id_estado
                  INNER JOIN grupo_solicitante g ON a.id_grupo = g.id
                  LEFT JOIN torneo to_t ON a.codigo = to_t.codigo_actividad
                  LEFT JOIN taller tl ON a.codigo = tl.codigo_actividad
                 ORDER BY a.codigo
                """;

        try (Connection conexion = ConexionBD.obtenerConexion ();
             PreparedStatement ps = conexion.prepareStatement (sql);
             ResultSet rs = ps.executeQuery ()) {

            while (rs.next ()) {
                actividades.add (mapearActividad (rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException ("Error al leer actividades desde MySQL: " + e.getMessage (), e);
        }
        return actividades;
    }

    private ActividadMesa mapearActividad (ResultSet rs) throws SQLException {
        String          codigo = rs.getString ("codigo");
        String          tipo   = rs.getString ("tipo");
        EstadoActividad estado = EstadoActividad.desdeEtiqueta (rs.getString ("estado"));
        GrupoSolicitante grupo = new GrupoSolicitante (rs.getInt ("grupo_id"), rs.getString ("grupo_codigo"), rs.getString ("grupo_nombre"));
        String    descripcion   = rs.getString ("descripcion");
        LocalDate fecha         = rs.getDate ("fecha_registro").toLocalDate ();
        int       participantes = rs.getInt ("participantes");
        int       duracion      = rs.getInt ("duracion_horas");

        if ("Torneo".equals (tipo)) {
            return new Torneo (codigo, descripcion, fecha, participantes, duracion, estado, grupo, rs.getInt ("rondas"), rs.getString ("formato"));

        } else if ("Taller".equals (tipo)) {
            return new Taller (codigo, descripcion, fecha, participantes, duracion, estado, grupo, rs.getString ("nivel"), rs.getString ("materiales"));

        } else {
            throw new SQLException ("Tipo de actividad desconocido: " + tipo);
        }
    }

    @Override
    public void insertar (ActividadMesa actividad) {
        String sqlBase = """
                INSERT INTO actividad_mesa( 
                codigo, 
                id_tipo, 
                id_estado, 
                id_grupo, 
                descripcion, 
                fecha_registro, 
                participantes, 
                duracion_horas)
                
                VALUES (?,
                    (SELECT id_tipo FROM tipo_actividad WHERE nombre = ?),
                    (SELECT id_estado FROM estado_actividad WHERE nombre = ?),
                    ?, ?, ?, ?, ?
                )
                """;

        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion ();
            conexion.setAutoCommit (false);

            try (PreparedStatement ps = conexion.prepareStatement (sqlBase)) {
                ps.setString (1, actividad.getCodigo ());
                ps.setString (2, actividad.getTipo ());
                ps.setString (3, actividad.getEstado ().getEtiqueta ());
                ps.setInt (4, actividad.getGrupo ().getId ());
                ps.setString (5, actividad.getDescripcion ());
                ps.setDate (6, Date.valueOf (actividad.getFechaRegistro ()));
                ps.setInt (7, actividad.getParticipantes ());
                ps.setInt (8, actividad.getDuracionHoras ());

                int filas = ps.executeUpdate ();
                if (filas != 1) {
                    throw new SQLException ("No se pudo insertar la actividad.");
                }
            }

            insertarDetalle (conexion, actividad);
            conexion.commit ();

        } catch (SQLException e) {
            revertir (conexion);
            throw new PersistenciaException ("No se pudo registrar la actividad: " + e.getMessage (), e);

        } finally {
            ConexionBD.cerrarConexion (conexion);
        }
    }

    private void insertarDetalle (Connection conexion, ActividadMesa actividad) throws SQLException {
        if (actividad instanceof Torneo torneo)
        {
            String sql = "INSERT INTO torneo (codigo_actividad, rondas, formato) VALUES (?, ?, ?)";

            try (PreparedStatement ps = conexion.prepareStatement (sql)) {
                ps.setString (1, torneo.getCodigo ());
                ps.setInt (2, torneo.getRondas ());
                ps.setString (3, torneo.getFormato ());

                int filas = ps.executeUpdate ();

                if (filas != 1) {
                    throw new SQLException ("No se pudieron insertar los datos del torneo.");
                }
            }
        } else if (actividad instanceof Taller taller)
        {
            String sql = "INSERT INTO taller (codigo_actividad, nivel, materiales) VALUES (?, ?, ?)";

            try (PreparedStatement ps = conexion.prepareStatement (sql)) {
                ps.setString (1, taller.getCodigo ());
                ps.setString (2, taller.getNivel ());
                ps.setString (3, taller.getMateriales ());

                int filas = ps.executeUpdate ();

                if (filas != 1) {
                    throw new SQLException ("No se pudieron insertar los datos del taller.");
                }
            }
        } else {
            throw new SQLException ("Tipo de actividad no soportado.");
        }
    }

    @Override
    public void actualizar (ActividadMesa actividad) {
        String sqlBase = """
                UPDATE actividad_mesa
                   SET id_estado = (SELECT id_estado FROM estado_actividad WHERE nombre = ?),
                       id_grupo = ?,
                       descripcion = ?,
                       fecha_registro = ?,
                       participantes = ?,
                       duracion_horas = ?
                 WHERE codigo = ?
                """;

        Connection conexion = null;
        try {
            conexion = ConexionBD.obtenerConexion ();
            conexion.setAutoCommit (false);

            try (PreparedStatement ps = conexion.prepareStatement (sqlBase)) {
                ps.setString (1, actividad.getEstado ().getEtiqueta ());
                ps.setInt (2, actividad.getGrupo ().getId ());
                ps.setString (3, actividad.getDescripcion ());
                ps.setDate (4, Date.valueOf (actividad.getFechaRegistro ()));
                ps.setInt (5, actividad.getParticipantes ());
                ps.setInt (6, actividad.getDuracionHoras ());
                ps.setString (7, actividad.getCodigo ());

                int filas = ps.executeUpdate ();
                if (filas != 1) {
                    throw new SQLException ("No existe la actividad con código " + actividad.getCodigo ());
                }
            }

            actualizarDetalle (conexion, actividad);
            conexion.commit ();

        } catch (SQLException e) {
            revertir (conexion);

            throw new PersistenciaException ("No se pudo actualizar la actividad: " + e.getMessage (), e);
        }
        finally {
            ConexionBD.cerrarConexion (conexion);
        }
    }

    private void actualizarDetalle (Connection conexion, ActividadMesa actividad) throws SQLException {
        if (actividad instanceof Torneo torneo)
        {
            String sql = "UPDATE torneo SET rondas = ?, formato = ? WHERE codigo_actividad = ?";

            try (PreparedStatement ps = conexion.prepareStatement (sql)) {
                ps.setInt (1, torneo.getRondas ());
                ps.setString (2, torneo.getFormato ());
                ps.setString (3, torneo.getCodigo ());

                int filas = ps.executeUpdate ();
                if (filas != 1)
                {
                    throw new SQLException ("No se pudieron actualizar los datos del torneo.");
                }
            }
        } else if (actividad instanceof Taller taller)
        {
            String sql = "UPDATE taller SET nivel = ?, materiales = ? WHERE codigo_actividad = ?";

            try (PreparedStatement ps = conexion.prepareStatement (sql)) {
                ps.setString (1, taller.getNivel ());
                ps.setString (2, taller.getMateriales ());
                ps.setString (3, taller.getCodigo ());

                int filas = ps.executeUpdate ();
                if (filas != 1)
                {
                    throw new SQLException ("No se pudieron actualizar los datos del taller.");
                }
            }
        } else {
            throw new SQLException ("Tipo de actividad no soportado.");
        }
    }

    @Override
    public void eliminar (String codigo) {
        String sql = "DELETE FROM actividad_mesa WHERE codigo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion (); PreparedStatement ps = conexion.prepareStatement (sql)) {

            ps.setString (1, codigo);
            int filas = ps.executeUpdate ();

            if (filas != 1) {
                throw new SQLException ("No existe la actividad con código " + codigo);
            }
        } catch (SQLException e) {
            throw new PersistenciaException ("No se pudo eliminar la actividad: " + e.getMessage (), e);
        }
    }

    private void revertir (Connection conexion) {
        if (conexion != null) {
            try {
                conexion.rollback ();
            } catch (SQLException e) {
                // Se ignora para conservar la excepción original
            }
        }
    }
}
