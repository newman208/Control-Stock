package com.controlstock.servlet;

import com.controlstock.util.ConexionDB;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

/**
 * Servlet para gestión de Ventas.
 * GET  /ventas?accion=listar
 * POST /ventas?accion=guardar
 */
public class VentaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!sesionValida(req, resp)) return;

        try (Connection con = ConexionDB.obtenerConexion()) {
            String sql = "SELECT v.id, c.nombre AS cliente, p.nombre AS producto, " +
                         "v.cantidad, v.total, v.estado, v.fecha " +
                         "FROM ventas v " +
                         "JOIN clientes c ON v.id_cliente = c.id " +
                         "JOIN productos p ON v.id_producto = p.id " +
                         "ORDER BY v.fecha DESC";

            List<Map<String,Object>> ventas = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> fila = new LinkedHashMap<>();
                    fila.put("id",       rs.getInt("id"));
                    fila.put("cliente",  rs.getString("cliente"));
                    fila.put("producto", rs.getString("producto"));
                    fila.put("cantidad", rs.getInt("cantidad"));
                    fila.put("total",    rs.getDouble("total"));
                    fila.put("estado",   rs.getString("estado"));
                    fila.put("fecha",    rs.getTimestamp("fecha"));
                    ventas.add(fila);
                }
            }
            req.setAttribute("ventas", ventas);

            // Cargar clientes y productos para el formulario
            List<Map<String,Object>> clientes = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement("SELECT id, nombre FROM clientes ORDER BY nombre");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> c = new HashMap<>();
                    c.put("id", rs.getInt("id"));
                    c.put("nombre", rs.getString("nombre"));
                    clientes.add(c);
                }
            }
            req.setAttribute("clientes", clientes);

            List<Map<String,Object>> productos = new ArrayList<>();
            try (PreparedStatement ps = con.prepareStatement("SELECT id, nombre, precio FROM productos WHERE stock > 0 ORDER BY nombre");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> p = new HashMap<>();
                    p.put("id", rs.getInt("id"));
                    p.put("nombre", rs.getString("nombre"));
                    p.put("precio", rs.getDouble("precio"));
                    productos.add(p);
                }
            }
            req.setAttribute("productosDisponibles", productos);

        } catch (SQLException e) {
            req.setAttribute("error", "Error: " + e.getMessage());
        }

        req.getRequestDispatcher("/views/ventas.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!sesionValida(req, resp)) return;
        req.setCharacterEncoding("UTF-8");

        try {
            int idCliente  = Integer.parseInt(req.getParameter("idCliente"));
            int idProducto = Integer.parseInt(req.getParameter("idProducto"));
            int cantidad   = Integer.parseInt(req.getParameter("cantidad"));

            try (Connection con = ConexionDB.obtenerConexion()) {
                // Obtener precio del producto
                double precio = 0;
                try (PreparedStatement ps = con.prepareStatement("SELECT precio FROM productos WHERE id=?")) {
                    ps.setInt(1, idProducto);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) precio = rs.getDouble("precio");
                    }
                }
                double total = precio * cantidad;

                // Insertar venta
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO ventas (id_cliente, id_producto, cantidad, total, estado) VALUES (?,?,?,?,'Completada')")) {
                    ps.setInt(1, idCliente);
                    ps.setInt(2, idProducto);
                    ps.setInt(3, cantidad);
                    ps.setDouble(4, total);
                    ps.executeUpdate();
                }

                // Actualizar stock del producto
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE productos SET stock = stock - ? WHERE id = ?")) {
                    ps.setInt(1, cantidad);
                    ps.setInt(2, idProducto);
                    ps.executeUpdate();
                }
            }

            resp.sendRedirect(req.getContextPath() + "/ventas?accion=listar&msg=guardado");

        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Error al registrar venta: " + e.getMessage());
            req.getRequestDispatcher("/views/ventas.jsp").forward(req, resp);
        }
    }

    private boolean sesionValida(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioNombre") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
