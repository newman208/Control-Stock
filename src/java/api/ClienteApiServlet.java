package com.controlstock.servlet;

import com.controlstock.dao.ClienteDAO;
import com.controlstock.model.Cliente;
import com.controlstock.util.JsonUtil;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.annotation.WebServlet;
import com.google.gson.Gson;
import java.io.BufferedReader;

/**
 * API REST - Clientes Expone los clientes registrados en formato JSON.
 *
 * GET /api/clientes -> lista todos los clientes GET /api/clientes?id=N ->
 * devuelve un único cliente
 */
@WebServlet("/api/clientes")
public class ClienteApiServlet extends HttpServlet {

    private final ClienteDAO dao = new ClienteDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String idParam = req.getParameter("id");

            if (idParam != null) {
                Cliente c = dao.buscarPorId(Integer.parseInt(idParam));
                if (c == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Cliente no encontrado\"}");
                } else {
                    out.print(aJson(c));
                }
            } else {
                List<Cliente> lista = dao.listar();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < lista.size(); i++) {
                    sb.append(aJson(lista.get(i)));
                    if (i < lista.size() - 1) {
                        sb.append(",");
                    }
                }
                sb.append("]");
                out.print(sb.toString());
            }

        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
        }
    }

    private String aJson(Cliente c) {
        return "{"
                + "\"id\":" + c.getId() + ","
                + "\"nombre\":\"" + JsonUtil.escapar(c.getNombre()) + "\","
                + "\"documento\":\"" + JsonUtil.escapar(c.getDocumento()) + "\","
                + "\"email\":\"" + JsonUtil.escapar(c.getEmail()) + "\","
                + "\"telefono\":\"" + JsonUtil.escapar(c.getTelefono()) + "\""
                + "}";
    }

private final Gson gson = new Gson();

/**
 * POST /api/clientes
 * Body JSON: {"nombre":"...", "documento":"...", "email":"...", "telefono":"..."}
 */
@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();

    try {
        StringBuilder sb = new StringBuilder();
        String linea;
        BufferedReader reader = req.getReader();
        while ((linea = reader.readLine()) != null) {
            sb.append(linea);

}

        Cliente nuevo = gson.fromJson(sb.toString(), Cliente.class  

);

        if (nuevo == null || nuevo.getNombre() == null || nuevo.getNombre().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"El campo nombre es obligatorio\"}");
            return;
        }

        dao.crear(nuevo); // <-- método que debes tener/crear en ClienteDAO
        resp.setStatus(HttpServletResponse.SC_CREATED);
        out.print(aJson(nuevo));

    } catch (SQLException e) {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
    }
}

/**
 * DELETE /api/clientes?id=N
 */
@Override
protected void doDelete(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {

    resp.setContentType("application/json;charset=UTF-8");
    PrintWriter out = resp.getWriter();

    try {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Debe indicar el parámetro id\"}");
            return;
        }

        int id = Integer.parseInt(idParam);
        Cliente existente = dao.buscarPorId(id);

        if (existente == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\":\"Cliente no encontrado\"}");
            return;
        }

        dao.eliminar(id); // <-- método que debes tener/crear en ClienteDAO
        out.print("{\"mensaje\":\"Cliente eliminado correctamente\"}");

    } catch (SQLException | NumberFormatException e) {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
    }
}
}