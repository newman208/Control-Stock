<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.controlstock.model.Producto" %>
<%
    request.setAttribute("currentPage", "dashboard");
    request.setAttribute("pageTitle", "Dashboard");
    request.setAttribute("pageSubtitle", "Resumen general del sistema");
    List<Producto> productos = (List<Producto>) request.getAttribute("productos");
    Object totalProductos = request.getAttribute("totalProductos");
    Object totalClientes  = request.getAttribute("totalClientes");
    Object totalVentas    = request.getAttribute("totalVentas");
    Object totalIngresos  = request.getAttribute("totalIngresos");
%>
<%@ include file="/views/header.jsp" %>

<!-- ESTADÍSTICAS -->
<div class="stats-grid">
  <div class="stat-card">
    <div class="stat-icon si-green">📦</div>
    <div><div class="stat-value"><%= totalProductos != null ? totalProductos : 0 %></div>
    <div class="stat-label">Productos</div></div>
  </div>
  <div class="stat-card">
    <div class="stat-icon si-blue">🛒</div>
    <div><div class="stat-value"><%= totalVentas != null ? totalVentas : 0 %></div>
    <div class="stat-label">Ventas completadas</div></div>
  </div>
  <div class="stat-card">
    <div class="stat-icon si-orange">👥</div>
    <div><div class="stat-value"><%= totalClientes != null ? totalClientes : 0 %></div>
    <div class="stat-label">Clientes</div></div>
  </div>
  <div class="stat-card">
    <div class="stat-icon si-purple">💰</div>
    <div><div class="stat-value" style="font-size:17px;">$<%= totalIngresos != null ? String.format("%,.0f", totalIngresos) : "0" %></div>
    <div class="stat-label">Ingresos del mes</div></div>
  </div>
</div>

<!-- ALERTAS DE STOCK -->
<div class="card">
  <div class="card-header"><div class="card-title">⚠️ Alertas de Inventario</div></div>
  <div style="padding:14px;">
    <% if (productos != null) {
         boolean hayAlertas = false;
         for (Producto p : productos) {
           if (!"Activo".equals(p.getEstado())) {
             hayAlertas = true;
             String cls = "Sin stock".equals(p.getEstado()) ? "alert-danger" : "alert-warning";
             String ico = "Sin stock".equals(p.getEstado()) ? "🚨" : "⚠️";
    %>
      <div class="alert <%= cls %>"><%= ico %>
        <div><b><%= p.getNombre() %></b> — <%= p.getEstado() %> (<%= p.getStock() %> unidades)</div>
      </div>
    <% } } if (!hayAlertas) { %><p style="color:#94a3b8">✅ Todos los productos tienen stock suficiente.</p><% } } %>
  </div>
</div>

<%@ include file="/views/footer.jsp" %>
