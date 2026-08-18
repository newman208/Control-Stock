package com.controlstock.servlet;

import com.controlstock.dao.ProductoDAO;
import com.controlstock.dao.ClienteDAO;
import com.controlstock.util.ConexionDB;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet del Dashboard principal.
 * GET /dashboard → carga estadísticas y redirige a dashboard.jsp
 */
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioNombre") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

        try (Connection con = ConexionDB.obtenerConexion()) {

            // Total productos
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM productos");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) req.setAttribute("totalProductos", rs.getInt(1));
            }

            // Total clientes
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM clientes");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) req.setAttribute("totalClientes", rs.getInt(1));
            }

            // Ventas completadas
            try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM ventas WHERE estado='Completada'");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) req.setAttribute("totalVentas", rs.getInt(1));
            }

            // Ingresos del mes
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT COALESCE(SUM(total),0) FROM ventas WHERE estado='Completada' AND MONTH(fecha)=MONTH(NOW())");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) req.setAttribute("totalIngresos", rs.getDouble(1));
            }

            // Productos con bajo stock
            ProductoDAO pDao = new ProductoDAO();
            req.setAttribute("productos", pDao.listar());

        } catch (SQLException e) {
            req.setAttribute("error", "Error al cargar datos: " + e.getMessage());
        }

        req.getRequestDispatcher("/views/dashboard.jsp").forward(req, resp);
    }
}
