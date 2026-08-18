package com.controlstock.dao;

import com.controlstock.model.Venta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.controlstock.util.ConexionDB;

public class VentaDAO {

    public List<Venta> listar() throws Exception {

        List<Venta> lista = new ArrayList<>();

        String sql = """
            SELECT
                v.id,
                c.nombre AS cliente,
                p.nombre AS producto,
                v.cantidad,
                v.total,
                v.fecha,
                v.estado
            FROM ventas v
            INNER JOIN clientes c
                ON v.id_cliente = c.id
            INNER JOIN productos p
                ON v.id_producto = p.id
            ORDER BY v.id DESC
            """;

        Connection cn = ConexionDB.obtenerConexion();

        PreparedStatement ps = cn.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Venta venta = new Venta();

            venta.setId(rs.getInt("id"));
            venta.setCliente(rs.getString("cliente"));
            venta.setProducto(rs.getString("producto"));
            venta.setCantidad(rs.getInt("cantidad"));
            venta.setTotal(rs.getDouble("total"));
            venta.setFecha(rs.getTimestamp("fecha"));
            venta.setEstado(rs.getString("estado"));

            lista.add(venta);
        }

        rs.close();
        ps.close();
        cn.close();

        return lista;
    }

}