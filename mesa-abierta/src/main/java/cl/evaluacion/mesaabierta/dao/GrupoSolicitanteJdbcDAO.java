package cl.evaluacion.mesaabierta.dao;

import cl.evaluacion.mesaabierta.config.ConexionBD;
import cl.evaluacion.mesaabierta.model.GrupoSolicitante;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class GrupoSolicitanteJdbcDAO implements GrupoSolicitanteDAO {

    @Override
    public List<GrupoSolicitante> obtenerTodos () {
        List<GrupoSolicitante> lista = new ArrayList<> ();
        String                 sql   = "SELECT id, codigo, nombre FROM grupo_solicitante ORDER BY nombre";

        try (Connection conexion = ConexionBD.obtenerConexion ();
             PreparedStatement ps = conexion.prepareStatement (sql);
             ResultSet rs = ps.executeQuery ()) {

            while (rs.next ()) {
                lista.add (new GrupoSolicitante (
                        rs.getInt ("id"),
                        rs.getString ("codigo"),
                        rs.getString ("nombre")));
            }
        } catch (SQLException e)
        {
            throw new PersistenciaException ("Error al cargar grupos solicitantes: " + e.getMessage (), e);
        }
        return lista;
    }

    @Override
    public GrupoSolicitante insertar (GrupoSolicitante grupo) {
        String sql = "INSERT INTO grupo_solicitante (codigo, nombre) VALUES (?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion ();
             PreparedStatement ps = conexion.prepareStatement (sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString (1, grupo.getCodigo ());
            ps.setString (2, grupo.getNombre ());

            int filas = ps.executeUpdate ();
            if (filas != 1) {
                throw new SQLException ("No se pudo registrar el grupo solicitante.");
            }

            try (ResultSet keys = ps.getGeneratedKeys ()) {
                if (!keys.next ()) {
                    throw new SQLException ("La BD no entregó el identificador del grupo.");
                }
                grupo.setId (keys.getInt (1));
            }
            return grupo;

        } catch (SQLException e)
        {
            throw new PersistenciaException ("No se pudo registrar el grupo (verifique que el código no esté repetido): " + e.getMessage (), e);
        }
    }
}
