package com.controlstock.servlet;

import com.controlstock.dao.ClienteDAO;
import com.controlstock.model.Cliente;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet para gestión de Clientes (CRUD completo).
 * GET  /clientes?accion=listar
 * GET  /clientes?accion=editar&id=N
 * GET  /clientes?accion=eliminar&id=N
 * POST /clientes?accion=guardar
 * POST /clientes?accion=actualizar
 */
public class ClienteServlet extends HttpServlet {

    private final ClienteDAO dao = new ClienteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!sesionValida(req, resp)) return;

        String accion = req.getParameter("accion");
        if (accion == null) accion = "listar";

        try {
            switch (accion) {
                case "listar":
                    req.setAttribute("clientes", dao.listar());
                    req.getRequestDispatcher("/views/clientes.jsp").forward(req, resp);
                    break;

                case "editar":
                    int id = Integer.parseInt(req.getParameter("id"));
                    req.setAttribute("cliente", dao.buscarPorId(id));
                    req.setAttribute("modo", "editar");
                    req.getRequestDispatcher("/views/clientes.jsp").forward(req, resp);
                    break;

                case "eliminar":
                    dao.eliminar(Integer.parseInt(req.getParameter("id")));
                    resp.sendRedirect(req.getContextPath() + "/clientes?accion=listar&msg=eliminado");
                    break;

                default:
                    resp.sendRedirect(req.getContextPath() + "/clientes?accion=listar");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Error: " + e.getMessage());
            req.getRequestDispatcher("/views/clientes.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (!sesionValida(req, resp)) return;
        req.setCharacterEncoding("UTF-8");

        String accion = req.getParameter("accion");

        try {
            Cliente c = new Cliente();
            c.setNombre(req.getParameter("nombre"));
            c.setDocumento(req.getParameter("documento"));
            c.setEmail(req.getParameter("email"));
            c.setTelefono(req.getParameter("telefono"));

            if ("guardar".equals(accion)) {
                dao.insertar(c);
                resp.sendRedirect(req.getContextPath() + "/clientes?accion=listar&msg=guardado");
            } else if ("actualizar".equals(accion)) {
                c.setId(Integer.parseInt(req.getParameter("id")));
                dao.actualizar(c);
                resp.sendRedirect(req.getContextPath() + "/clientes?accion=listar&msg=actualizado");
            }
        } catch (SQLException e) {
            req.setAttribute("error", "Error: " + e.getMessage());
            req.getRequestDispatcher("/views/clientes.jsp").forward(req, resp);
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
