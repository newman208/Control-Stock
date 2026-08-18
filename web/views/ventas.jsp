<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, java.util.Map" %>
<%
    request.setAttribute("currentPage", "ventas");
    request.setAttribute("pageTitle", "Registro de Ventas");
    request.setAttribute("pageSubtitle", "Control de transacciones");
    List<Map<String,Object>> ventas   = (List<Map<String,Object>>) request.getAttribute("ventas");
    List<Map<String,Object>> clientes = (List<Map<String,Object>>) request.getAttribute("clientes");
    List<Map<String,Object>> prods    = (List<Map<String,Object>>) request.getAttribute("productosDisponibles");
    String msg = request.getParameter("msg");
%>
<%@ include file="/views/header.jsp" %>

<% if (msg != null && "guardado".equals(msg)) { %>
  <div class="alert-success">✅ Venta registrada correctamente.</div>
<% } %>

<!-- FORMULARIO NUEVA VENTA -->
<div class="card" style="margin-bottom:20px;">
  <div class="card-header"><div class="card-title">➕ Registrar Nueva Venta</div></div>
  <div style="padding:20px;">
    <form action="${pageContext.request.contextPath}/ventas" method="POST">
      <input type="hidden" name="accion" value="guardar">
      <div class="form-row">
        <div class="form-group">
          <label>Cliente *</label>
          <select name="idCliente" required>
            <option value="">Seleccionar cliente...</option>
            <% if (clientes != null) for (Map<String,Object> c : clientes) { %>
              <option value="<%= c.get("id") %>"><%= c.get("nombre") %></option>
            <% } %>
          </select>
        </div>
        <div class="form-group">
          <label>Producto *</label>
          <select name="idProducto" required>
            <option value="">Seleccionar producto...</option>
            <% if (prods != null) for (Map<String,Object> p : prods) { %>
              <option value="<%= p.get("id") %>"><%= p.get("nombre") %> ($<%= String.format("%,.0f", p.get("precio")) %>)</option>
            <% } %>
          </select>
        </div>
        <div class="form-group">
          <label>Cantidad *</label>
          <input type="number" name="cantidad" min="1" value="1" required>
        </div>
      </div>
      <button type="submit" class="btn btn-success" style="margin-top:10px;">💾 Registrar Venta</button>
    </form>
  </div>
</div>

<!-- TABLA VENTAS -->
<div class="card">
  <div class="card-header"><div class="card-title">🛒 Historial de Ventas</div></div>
  <table>
    <thead><tr><th>ID</th><th>Cliente</th><th>Producto</th><th>Cant.</th><th>Total</th><th>Fecha</th><th>Estado</th></tr></thead>
    <tbody>
      <% if (ventas != null && !ventas.isEmpty()) {
           for (Map<String,Object> v : ventas) {
             String est = (String) v.get("estado");
             String cls = "Completada".equals(est) ? "badge-success" : "Pendiente".equals(est) ? "badge-warning" : "badge-danger";
      %>
      <tr>
        <td><b>V-<%= String.format("%03d", v.get("id")) %></b></td>
        <td><%= v.get("cliente") %></td>
        <td><%= v.get("producto") %></td>
        <td><%= v.get("cantidad") %></td>
        <td><b>$<%= String.format("%,.0f", v.get("total")) %></b></td>
        <td><%= v.get("fecha") %></td>
        <td><span class="badge <%= cls %>"><%= est %></span></td>
      </tr>
      <% } } else { %>
      <tr><td colspan="7" style="text-align:center;padding:30px;color:#94a3b8;">No hay ventas registradas.</td></tr>
      <% } %>
    </tbody>
  </table>
</div>

<%@ include file="/views/footer.jsp" %>
