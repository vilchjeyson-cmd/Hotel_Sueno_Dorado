package ConexionBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion_BD {

    private Connection cn = null;

    public Connection conectar() {
        try {
            // El puerto por defecto de PostgreSQL siempre es 5432
            String url = "jdbc:postgresql://localhost:5432/BD_SUEÑO DORADO";
            String usuario = "postgres"; // Usuario por defecto
            String clave = "101517"; // <--- Pon tu clave aquí

            // Cargamos el driver de PostgreSQL en memoria
            Class.forName("org.postgresql.Driver");

            cn = DriverManager.getConnection(url, usuario, clave);
            System.out.println("¡Conexión exitosa a PostgreSQL");
        } catch (ClassNotFoundException e) {
            System.out.println("Error: ¿Olvidaste agregar el Driver JDBC a Libraries? " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Error de conexión (Revisa clave o nombre de BD): " + e.getMessage());
        }
        return cn;
    }

    public void desconectar(Connection conexionActiva) {
        try {
            if (conexionActiva != null && !conexionActiva.isClosed()) {
                conexionActiva.close();
                System.out.println("Conexión cerrada correctamente.");
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}
