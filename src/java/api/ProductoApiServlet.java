package com.controlstock.api;

import com.controlstock.dao.ProductoDAO;
import com.controlstock.model.Producto;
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

@WebServlet("/api/productos")
public class ProductoApiServlet extends HttpServlet {

    private final ProductoDAO dao = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            String idParam = req.getParameter("id");

            if (idParam != null) {
                Producto p = dao.buscarPorId(Integer.parseInt(idParam));
                if (p == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print("{\"error\":\"Producto no encontrado\"}");
                } else {
                    out.print(aJson(p));
                }
            } else {
                List<Producto> lista = dao.listar();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < lista.size(); i++) {
                    sb.append(aJson(lista.get(i)));
                    if (i < lista.size() - 1) sb.append(",");
                }
                sb.append("]");
                out.print(sb.toString());
            }

        } catch (SQLException | NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
        }
    }

    private String aJson(Producto p) {
        return "{"
            + "\"id\":" + p.getId() + ","
            + "\"nombre\":\"" + JsonUtil.escapar(p.getNombre()) + "\","
            + "\"categoria\":\"" + JsonUtil.escapar(p.getCategoria()) + "\","
            + "\"stock\":" + p.getStock() + ","
            + "\"precio\":" + p.getPrecio() + ","
            + "\"estado\":\"" + JsonUtil.escapar(p.getEstado()) + "\""
            + "}";
    }
private final Gson gson = new Gson();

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

        Producto nuevo = gson.fromJson(sb.toString(), Producto.class);

        if (nuevo == null || nuevo.getNombre() == null || nuevo.getNombre().isEmpty()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"El campo nombre es obligatorio\"}");
            return;
        }

        dao.crear(nuevo);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        out.print(aJson(nuevo));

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

    try {
        String idParam = req.getParameter("id");
        if (idParam == null) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"error\":\"Debe indicar el parámetro id\"}");
            return;
        }

        int id = Integer.parseInt(idParam);
        Producto existente = dao.buscarPorId(id);

        if (existente == null) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"error\":\"Producto no encontrado\"}");
            return;
        }

        dao.eliminar(id);
        out.print("{\"mensaje\":\"Producto eliminado correctamente\"}");

    } catch (SQLException | NumberFormatException e) {
        resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        out.print("{\"error\":\"" + JsonUtil.escapar(e.getMessage()) + "\"}");
    }
}
}