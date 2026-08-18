package com.controlstock.dao;

import com.controlstock.model.Producto;
import com.controlstock.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para la tabla productos.
 * Implementa CRUD completo usando JDBC.
 */
public class ProductoDAO {

    // ── SELECT - Listar todos ──────────────────────────────────────────────
    public List<Producto> listar() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, categoria, stock, precio, estado FROM productos ORDER BY id";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── SELECT - Buscar por ID ─────────────────────────────────────────────
    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, categoria, stock, precio, estado FROM productos WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // ── INSERT - Crear producto ────────────────────────────────────────────
    public boolean insertar(Producto p) throws SQLException {
        String estado = calcularEstado(p.getStock());
        String sql = "INSERT INTO productos (nombre, categoria, stock, precio, estado) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setInt(3, p.getStock());
            ps.setDouble(4, p.getPrecio());
            ps.setString(5, estado);
            return ps.executeUpdate() > 0;
        }
    }

    // ── UPDATE - Actualizar producto ───────────────────────────────────────
    public boolean actualizar(Producto p) throws SQLException {
        String estado = calcularEstado(p.getStock());
        String sql = "UPDATE productos SET nombre=?, categoria=?, stock=?, precio=?, estado=? WHERE id=?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getCategoria());
            ps.setInt(3, p.getStock());
            ps.setDouble(4, p.getPrecio());
            ps.setString(5, estado);
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── DELETE - Eliminar producto ─────────────────────────────────────────
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id"),
            rs.getString("nombre"),
            rs.getString("categoria"),
            rs.getInt("stock"),
            rs.getDouble("precio"),
            rs.getString("estado")
        );
    }

    private String calcularEstado(int stock) {
        if (stock == 0)  return "Sin stock";
        if (stock <= 5)  return "Bajo stock";
        return "Activo";
    }
public void crear(Producto p) throws SQLException {
    String sql = "INSERT INTO productos (nombre, categoria, stock, precio, estado) VALUES (?, ?, ?, ?, ?)";
    try (Connection con = ConexionDB.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, p.getNombre());
        ps.setString(2, p.getCategoria());
        ps.setInt(3, p.getStock());
        ps.setDouble(4, p.getPrecio());
        ps.setString(5, p.getEstado());
        ps.executeUpdate();
    }
}
}
