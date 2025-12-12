package app.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Koneksi {

    private static final String URL  = "jdbc:mysql://localhost:3306/profidemy?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "virgiawan19";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getKoneksi() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}

