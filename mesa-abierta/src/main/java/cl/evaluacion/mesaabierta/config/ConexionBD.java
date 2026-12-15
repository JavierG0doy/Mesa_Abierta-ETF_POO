package cl.evaluacion.mesaabierta.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static final String ARCHIVO_PROPIEDADES = "/database.properties";

    private ConexionBD () {
    }

    //Obtener conexion de BD
    public static Connection obtenerConexion () throws SQLException {
        Properties propiedades = cargarPropiedades ();
        String     url         = propiedades.getProperty ("db.url");
        String     usuario     = propiedades.getProperty ("db.user");
        String     password    = propiedades.getProperty ("db.password");

        return DriverManager.getConnection (url, usuario, password);
    }

    //Cerrar conexion de BD
    public static void cerrarConexion (Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close ();
            } catch (SQLException e) {
                // No se relanza para no ocultar errores previos
            }
        }
    }

    //Metodo para cargar propiedades de BD
    private static Properties cargarPropiedades () throws SQLException {
        Properties propiedades = new Properties ();

        try (InputStream entrada = ConexionBD.class.getResourceAsStream (ARCHIVO_PROPIEDADES)) {
            if (entrada == null) {
                throw new SQLException ("No se encontró el archivo " + ARCHIVO_PROPIEDADES);
            }
            propiedades.load (entrada);
            return propiedades;

        } catch (IOException e) {
            throw new SQLException ("No fue posible cargar " + ARCHIVO_PROPIEDADES, e);
        }
    }
}
