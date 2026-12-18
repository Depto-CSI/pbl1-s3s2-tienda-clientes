package co.edu.icesi.pbl.tienda;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class Reportes {

    private final DataSource dataSource;

    public Reportes(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /** Nombres de los n productos con más unidades vendidas. */
    public List<String> masVendidos(int n) {
        try {
            Connection con = dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT p.nombre, SUM(pe.cantidad) AS unidades FROM pedido pe "
                  + "JOIN producto p ON p.id = pe.producto_id "
                  + "GROUP BY p.nombre ORDER BY unidades DESC LIMIT ?");
            ps.setInt(1, n);
            ResultSet rs = ps.executeQuery();
            List<String> nombres = new ArrayList<>();
            while (rs.next()) {
                nombres.add(rs.getString("nombre"));
            }
            rs.close();
            ps.close();
            return nombres;
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo calcular los más vendidos", e);
        }
    }

    /** Unidades que ha comprado un cliente. Falla si no tiene pedidos. */
    public int unidadesDe(String cliente) {
        try {
            Connection con = dataSource.getConnection();
            PreparedStatement ps = con.prepareStatement(
                    "SELECT COALESCE(SUM(cantidad), 0) FROM pedido WHERE cliente_documento = ?");
            ps.setString(1, cliente);
            ResultSet rs = ps.executeQuery();
            rs.next();
            int unidades = rs.getInt(1);
            if (unidades == 0) {
                throw new DataAccessException("El cliente " + cliente + " no tiene pedidos");
            }
            rs.close();
            ps.close();
            con.close();
            return unidades;
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo consultar al cliente " + cliente, e);
        }
    }

    /** Productos con stock menor que el umbral, con cuántos pedidos tiene cada uno. */
    public List<String> stockBajo(int umbral) {
        String sql = "SELECT id, nombre, stock FROM producto WHERE stock < ? ORDER BY stock";
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, umbral);
            try (ResultSet rs = ps.executeQuery()) {
                List<String> filas = new ArrayList<>();
                while (rs.next()) {
                    PreparedStatement pedidos = dataSource.getConnection().prepareStatement(
                            "SELECT count(*) FROM pedido WHERE producto_id = ?");
                    pedidos.setLong(1, rs.getLong("id"));
                    ResultSet conteo = pedidos.executeQuery();
                    conteo.next();
                    filas.add(rs.getString("nombre") + ": " + rs.getInt("stock")
                            + " en stock, " + conteo.getInt(1) + " pedidos");
                }
                return filas;
            }
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo consultar el stock bajo", e);
        }
    }

    /** Cuántos clientes hay registrados. */
    public int clientesRegistrados() {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT count(*) FROM cliente");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new DataAccessException("No se pudo contar los clientes", e);
        }
    }
}
