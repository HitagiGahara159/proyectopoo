package finanzasestudiantes;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private Connection conexion = null;
    private static ConexionBD instancia = null;

    private ConexionBD() {
        // Las credenciales ya no estan en el codigo: se leen de variables de entorno.
        // Si DB_URL no existe, el sistema trabaja solo en memoria.
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String clave = System.getenv("DB_PASSWORD");

        if (url == null || url.isBlank()) {
            System.out.println("DB_URL no configurada: el sistema trabaja solo en memoria.");
            return;
        }

        try {
            conexion = DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException ex) {
            System.out.println("Error de conexión a la BD: " + ex.getMessage());
        }
    }

    public static ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    public Connection getConexion() {
        return conexion;
    }
}
