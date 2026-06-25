package com.mycompany.sistempenggajian;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {
    private static Connection koneksi;

    public static Connection getConnection() {
        try {
            if (koneksi == null || koneksi.isClosed() || !koneksi.isValid(2)) {
                String url = "jdbc:mysql://localhost:3306/penggajian"
                           + "?useSSL=false&allowPublicKeyRetrieval=true"
                           + "&autoReconnect=true&serverTimezone=Asia/Jakarta";
                String user = "root";
                String password = "";
                Class.forName("com.mysql.cj.jdbc.Driver");
                koneksi = DriverManager.getConnection(url, user, password);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Koneksi Database Gagal: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Driver MySQL tidak ditemukan!");
        }
        return koneksi;
    }
}