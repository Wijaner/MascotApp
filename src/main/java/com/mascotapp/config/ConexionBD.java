package com.mascotapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Esta es la clase que se encarga de conectar nuestro programa con la base de datos que esta en MySQL.
 */
public class ConexionBD {
    // Aqui ponemos la ruta de nuestra base de datos que se llama mascotapp y las credenciales para que se pueda acceder a ella.
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/mascotapp?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "Wil1990*"; 

    /**
     * Este metodo es el que todos los DAO llaman para poder conectarse a la base de datos.
     * Use la clase Class.forName para cargar el driver de MySQL que bajamos con Maven.
     */
    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("No se encontro el driver de MySQL. Revisa el pom.xml");
        }
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
