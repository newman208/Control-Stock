package com.controlstock.servlet;

import com.controlstock.dao.ProductoDAO;
import com.controlstock.model.Producto;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet para gestión de Productos (CRUD completo).
 *
 * GET  /productos?accion=listar          → lista productos
 * GET  /productos?accion=editar&id=N    → carga producto para editar
 * GET  /productos?accion=eliminar&id=N  → elimina producto
 * POST /productos?accion=guardar        → inserta nuevo producto
 * POST /productos?accion=actualizar     → actualiza producto existente
 */
public class ProductoServlet extends HttpServlet {

    private final ProductoDAO dao = new ProductoDAO();

    // ── GET ──────────────────────────────────────────────────────────────
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Verificar sesión activa
        if (!sesionValida(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        try {
            switch (accion) {

                case "listar":
                    List<Producto> lista = dao.listar();
                    req.setAttribute("productos", lista);
                    req.getRequestDispatcher("/views/productos.jsp").forward(req, resp);
                    break;

                case "editar":
                    int idEditar = Integer.parseInt(req.getParameter("id"));
                    Producto p = dao.buscarPorId(idEditar);
                    req.setAttribute("producto", p);
                    req.setAttribute("modo", "editar");
                    req.getRequestDispatcher("/views/productos.jsp").forward(req, resp);
                    break;

                case "eliminar":
                    int idEliminar = Integer.parseInt(req.getParameter("id"));
                    dao.eliminar(idEliminar);
                    resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&msg=eliminado");
                    break;

                default:
                    resp.sendRedirect(req.getContextPath() + "/productos?accion=listar");
            }

        } catch (SQLException e) {
            req.setAttribute("error", "Error de base de datos: " + e.getMessage());
            req.getRequestDispatcher("/views/productos.jsp").forward(req, resp);
        }
    }

    // ── POST ─────────────────────────────────────────────────────────────
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!sesionValida(req, resp)) return;

        req.setCharacterEncoding("UTF-8");
        String accion = req.getParameter("accion");

        try {
            Producto p = new Producto();
            p.setNombre(req.getParameter("nombre"));
            p.setCategoria(req.getParameter("categoria"));
            p.setStock(Integer.parseInt(req.getParameter("stock")));
            p.setPrecio(Double.parseDouble(req.getParameter("precio")));

            if ("guardar".equals(accion)) {
                dao.insertar(p);
                resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&msg=guardado");

            } else if ("actualizar".equals(accion)) {
                p.setId(Integer.parseInt(req.getParameter("id")));
                dao.actualizar(p);
                resp.sendRedirect(req.getContextPath() + "/productos?accion=listar&msg=actualizado");
            }

        } catch (SQLException | NumberFormatException e) {
            req.setAttribute("error", "Error al procesar: " + e.getMessage());
            req.getRequestDispatcher("/views/productos.jsp").forward(req, resp);
        }
    }

    // ── Helper: validar sesión ────────────────────────────────────────────
    private boolean sesionValida(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("usuarioNombre") == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
