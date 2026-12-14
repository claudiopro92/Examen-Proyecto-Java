package org.example.examenproyectojava.conexionBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    // Completa estos datos con los de tu Oracle Cloud (solo aquí, en ninguna otra clase).
    private static final String ORACLE_CLOUD_ALIAS = "gamezone_high";          // El nombre que aparece dentro de tu archivo tnsnames.ora (ej. _high o _medium)
    private static final String WALLET_RUTA = "C:/wallet/Wallet_GameZone";     // Carpeta donde descomprimiste el ZIP del Wallet (usa siempre / en vez de \)
    private static final String ORACLE_CLOUD_USUARIO = "ADMIN";                // Usuario de tu base de datos (por defecto ADMIN o el usuario que creaste)
    private static final String ORACLE_CLOUD_CLAVE = "TuPasswordSegura123!";   // Contraseña de ese usuario

    public static Connection getConnection() throws SQLException {
        String url = "jdbc:oracle:thin:@" + ORACLE_CLOUD_ALIAS + "?TNS_ADMIN=" + WALLET_RUTA;
        return DriverManager.getConnection(url, ORACLE_CLOUD_USUARIO, ORACLE_CLOUD_CLAVE);
    }
}