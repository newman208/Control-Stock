package com.controlstock.servlet;

import com.controlstock.util.ConexionDB;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.*;

/**
 * Servlet de autenticación.
 * GET  → muestra login.jsp
 * POST → valida credenciales en MySQL y redirige al dashboard
 */
public class LoginServlet extends HttpServlet {

    // GET: mostrar formulario de login
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/login.jsp").forward(req, resp);
    }

    // POST: procesar credenciales
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // 1. Leer parámetros del formulario
        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        // 2. Validar en base de datos
        String sql = "SELECT id, nombre, rol FROM usuarios WHERE email = ? AND password = ?";

        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // 3. Crear sesión si las credenciales son correctas
                    HttpSession session = req.getSession();
                    session.setAttribute("usuarioId",     rs.getInt("id"));
                    session.setAttribute("usuarioNombre", rs.getString("nombre"));
                    session.setAttribute("usuarioRol",    rs.getString("rol"));
                    session.setMaxInactiveInterval(1800); // 30 minutos

                    resp.sendRedirect(req.getContextPath() + "/dashboard");
                } else {
                    // 4. Credenciales incorrectas -> volver al login con error
                    req.setAttribute("error", "Correo o contraseña incorrectos.");
                    req.getRequestDispatcher("/login.jsp").forward(req, resp);
                }
            }

        } catch (SQLException e) {
            req.setAttribute("error", "Error de conexión: " + e.getMessage());
            req.getRequestDispatcher("/login.jsp").forward(req, resp);
        }
    }
}
