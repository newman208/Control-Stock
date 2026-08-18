package com.controlstock.api;

import com.controlstock.util.ConexionDB;
import com.controlstock.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import jakarta.servlet.annotation.WebServlet;
import com.google.gson.Gson;
import java.io.BufferedReader;


/**
 * API REST - Ventas
 * Expone el historial de ventas (con nombre de cliente y producto) en formato JSON.
 *
 * GET /api/ventas -> lista todas las ventas
 */
@WebServlet("/api/ventas")
public class VentaApiServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        String sql = "SELECT v.id, c.nombre AS cliente, p.nombre AS producto, " +
                     "v.cantidad, v.total, v.estado, v.fecha " +
                     "FROM ventas v " +
                     "JOIN clientes c ON v.id_cliente = c.id " +
                     "JOIN productos p ON v.id_producto = p.id " +
                     "ORDER BY v.fecha DESC";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            StringBuilder sb = new StringBuilder("[");
            boolean primero = true;
            while (rs.next()) {
                if (!primero) sb.append(",");
                primero = false;
                sb.append("{")
                  .append("\"id\":").append(rs.getInt("id")).append(",")
                  .append("\"cliente\":\"").append(JsonUtil.escapar(rs.getString("cliente"))).append("\",")
                  .append("\"producto\":\"").append(JsonUtil.escapar(rs.getString("producto"))).append("\",")
                  .append("\"cantidad\":").append(rs.getInt("cantidad")).append(",")
                  .append("\"total\":").append(rs.getDouble("total")).append(",")
                  .append("\"estado\":\"").append(JsonUtil.escapar(rs.getString("estado"))).append("\",")
                  .append("\"fecha\":\"").append(rs.getTimestamp("fecha")).append("\"")
                  .append("}");
            }
            sb.append("]");
            out.print(sb.toString());

        } catch (SQLException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
        }
    }
private final Gson gson = new Gson();

private static class VentaRequest {
    int id_cliente;
    int id_producto;
    int cantidad;
    double total;
    String estado;
}

@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();

    StringBuilder sb = new StringBuilder();
    String linea;
    BufferedReader reader = req.getReader();
    while ((linea = reader.readLine()) != null) {
        sb.append(linea);
    }

    VentaRequest v;
    try {
        v = gson.fromJson(sb.toString(), VentaRequest.class);
    } catch (Exception e) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        out.print("{\"error\":\"JSON inválido\"}");
        return;
    }

    if (v == null || v.id_cliente <= 0 || v.id_producto <= 0 || v.cantidad <= 0) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        out.print("{\"error\":\"id_cliente, id_producto y cantidad son obligatorios y deben ser mayores a 0\"}");
        return;
    }

    String sql = "INSERT INTO ventas (id_cliente, id_producto, cantidad, total, estado, fecha) " +
                 "VALUES (?, ?, ?, ?, ?, NOW())";

    try (Connection con = ConexionDB.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

        ps.setInt(1, v.id_cliente);
        ps.setInt(2, v.id_producto);
        ps.setInt(3, v.cantidad);
        ps.setDouble(4, v.total);
        ps.setString(5, v.estado != null ? v.estado : "Pendiente");
        ps.executeUpdate();

        int nuevoId = -1;
        try (ResultSet rs = ps.getGeneratedKeys()) {
            if (rs.next()) nuevoId = rs.getInt(1);
        }

        resp.setStatus(HttpServletResponse.SC_CREATED);
        out.print("{\"id\":" + nuevoId + ",\"mensaje\":\"Venta registrada correctamente\"}");

    } catch (SQLException e) {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
    }
}

@Override
protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();

    String idParam = req.getParameter("id");
    if (idParam == null) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        out.print("{\"error\":\"Debe indicar el parámetro id\"}");
        return;
    }

    String sql = "DELETE FROM ventas WHERE id = ?";

    try (Connection con = ConexionDB.obtenerConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        int id = Integer.parseInt(idParam);
        ps.setInt(1, id);
        int filas = ps.executeUpdate();

        if (filas == 0) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\":\"Venta no encontrada\"}");
        } else {
            out.print("{\"mensaje\":\"Venta eliminada correctamente\"}");
        }

    } catch (SQLException | NumberFormatException e) {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
    }
}
}
