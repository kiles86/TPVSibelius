/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.tpvbar;

/**
 *
 * @author Andres
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PruebaConexion {
    public static void main(String[] args) {
        try {
            Connection conn = DatabaseConfig.connect();
            System.out.println("Conexión exitosa a la base de datos");
            conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
