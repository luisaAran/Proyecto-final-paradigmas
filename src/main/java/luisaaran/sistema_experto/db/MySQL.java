package luisaaran.sistema_experto.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Administrador sencillo de conexión MySQL.
 * @author luisaAran
 */
public class MySQL {
    private static MySQL instancia;
    private Connection conexion;
    private final String URL = "jdbc:mysql://localhost:3306/sistema_experto";
    private final String USER = "root";
    private final String PASSWORD = "Lolxdesuncapo112$";
    private MySQL(){
        try{
            this.conexion = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conectado con la Base de datos!");
        }catch(SQLException e){
            throw new RuntimeException("Error al conectar con la base de datos", e);
        }
    }
    public static MySQL getInstancia(){
        
        if(instancia == null){
            instancia = new MySQL();
        }
        return instancia;
    }
    public Connection getConexion(){
        return this.conexion;
    }
}
