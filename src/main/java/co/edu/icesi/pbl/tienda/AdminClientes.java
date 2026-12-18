package co.edu.icesi.pbl.tienda;

import java.sql.*;
import java.util.Scanner;

public class AdminClientes {

    static final String URL = "jdbc:postgresql://localhost:5432/tienda";

    static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, "pbl", "pbl");
    }

    static void crear(String documento, String nombre, String email) throws SQLException {
        PreparedStatement ps = conectar().prepareStatement(
                "INSERT INTO cliente (documento, nombre, email) VALUES (?, ?, ?)");
        ps.setString(1, documento);
        ps.setString(2, nombre);
        ps.setString(3, email);
        ps.executeUpdate();
    }

    static void buscar(String documento) throws SQLException {
        PreparedStatement ps = conectar().prepareStatement(
                "SELECT nombre, email FROM cliente WHERE documento = ?");
        ps.setString(1, documento);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) System.out.println(rs.getString("nombre") + " <" + rs.getString("email") + ">");
        else System.out.println("No existe el cliente " + documento);
    }

    static void listar() throws SQLException {
        ResultSet rs = conectar().createStatement()
                .executeQuery("SELECT * FROM cliente ORDER BY documento");
        while (rs.next()) {
            System.out.printf("%-6s %-12s %s%n", rs.getString("documento"),
                    rs.getString("nombre"), rs.getString("email"));
        }
    }

    static void cambiarEmail(String documento, String email) throws SQLException {
        PreparedStatement ps = conectar().prepareStatement(
                "UPDATE cliente SET email = ? WHERE documento = ?");
        ps.setString(1, email);
        ps.setString(2, documento);
        ps.executeUpdate();
    }

    static void eliminar(String documento) throws SQLException {
        PreparedStatement ps = conectar().prepareStatement(
                "DELETE FROM cliente WHERE documento = ?");
        ps.setString(1, documento);
        ps.executeUpdate();
    }

    // Carga de prueba: los 300 clientes de la inducción de primer semestre
    static void importar() throws SQLException {
        for (int i = 1; i <= 300; i++) {
            crear("N" + i, "Nuevo " + i, "nuevo" + i + "@correo.icesi.edu.co");
            System.out.print("\rImportados: " + i);
        }
        System.out.println();
    }

    public static void main(String[] args) throws SQLException {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.print("\n1. Crear  2. Buscar  3. Listar  4. Cambiar email  5. Eliminar  6. Importar 300  0. Salir > ");
            String op = in.nextLine().trim();
            if (op.equals("0")) break;
            switch (op) {
                case "1" -> crear(leer(in, "Documento"), leer(in, "Nombre"), leer(in, "Email"));
                case "2" -> buscar(leer(in, "Documento"));
                case "3" -> listar();
                case "4" -> cambiarEmail(leer(in, "Documento"), leer(in, "Email nuevo"));
                case "5" -> eliminar(leer(in, "Documento"));
                case "6" -> importar();
            }
        }
    }

    static String leer(Scanner in, String campo) {
        System.out.print(campo + ": ");
        return in.nextLine().trim();
    }
}
