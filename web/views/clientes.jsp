<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.controlstock.model.Cliente" %>
<%
    request.setAttribute("currentPage", "clientes");
    request.setAttribute("pageTitle", "Gestión de Clientes");
    request.setAttribute("pageSubtitle", "Clientes registrados en el sistema");
    List<Cliente> clientes = (List<Cliente>) request.getAttribute("clientes");
    Cliente editar = (Cliente) request.getAttribute("cliente");
    String msg = request.getParameter("msg");
%>
<%@ include file="/views/header.jsp" %>

<% if (msg != null) { %>
  <div class="alert-success">
    <% if ("guardado".equals(msg))    out.print("✅ Cliente guardado correctamente."); %>
    <% if ("actualizado".equals(msg)) out.print("✅ Cliente actualizado correctamente."); %>
    <% if ("eliminado".equals(msg))   out.print("⚠️ Cliente eliminado."); %>
  </div>
<% } %>

<!-- FORMULARIO -->
<div class="card" style="margin-bottom:20px;">
  <div class="card-header">
    <div class="card-title"><%= (editar != null) ? "✏️ Editar Cliente" : "➕ Nuevo Cliente" %></div>
  </div>
  <div style="padding:20px;">
    <form action="${pageContext.request.contextPath}/clientes" method="POST">
      <input type="hidden" name="accion" value="<%= (editar != null) ? "actualizar" : "guardar" %>">
      <% if (editar != null) { %><input type="hidden" name="id" value="<%= editar.getId() %>"><% } %>
      <div class="form-row">
        <div class="form-group">
          <label>Nombre completo *</label>
          <input type="text" name="nombre" value="<%= (editar != null) ? editar.getNombre() : "" %>" placeholder="Nombre del cliente" required>
        </div>
        <div class="form-group">
          <label>Documento *</label>
          <input type="text" name="documento" value="<%= (editar != null) ? editar.getDocumento() : "" %>" placeholder="Número de documento" required>
        </div>
        <div class="form-group">
          <label>Correo electrónico *</label>
          <input type="email" name="email" value="<%= (editar != null) ? editar.getEmail() : "" %>" placeholder="correo@ejemplo.com" required>
        </div>
        <div class="form-group">
          <label>Teléfono</label>
          <input type="text" name="telefono" value="<%= (editar != null) ? editar.getTelefono() : "" %>" placeholder="3XXXXXXXXX">
        </div>
      </div>
      <div style="display:flex;gap:10px;margin-top:10px;">
        <button type="submit" class="btn btn-success">💾 Guardar</button>
        <% if (editar != null) { %>
          <a href="${pageContext.request.contextPath}/clientes?accion=listar" class="btn btn-outline">✕ Cancelar</a>
        <% } %>
      </div>
    </form>
  </div>
</div>

<!-- TABLA -->
<div class="card">
  <div class="card-header"><div class="card-title">👥 Lista de Clientes</div></div>
  <table>
    <thead><tr><th>ID</th><th>Nombre</th><th>Documento</th><th>Email</th><th>Teléfono</th><th>Acciones</th></tr></thead>
    <tbody>
      <% if (clientes != null && !clientes.isEmpty()) {
           for (Cliente c : clientes) { %>
      <tr>
        <td><b>C-<%= String.format("%03d", c.getId()) %></b></td>
        <td><div style="display:flex;align-items:center;gap:8px;">
          <div class="avatar"><%= c.getNombre().charAt(0) %></div>
          <div><b><%= c.getNombre() %></b><br><small style="color:#64748b"><%= c.getEmail() %></small></div>
        </div></td>
        <td><%= c.getDocumento() %></td>
        <td><%= c.getEmail() %></td>
        <td><%= c.getTelefono() %></td>
        <td><div class="actions-cell">
          <a href="${pageContext.request.contextPath}/clientes?accion=editar&id=<%= c.getId() %>" class="btn btn-sm btn-info">✏️</a>
          <a href="${pageContext.request.contextPath}/clientes?accion=eliminar&id=<%= c.getId() %>"
             class="btn btn-sm btn-danger" onclick="return confirm('¿Eliminar este cliente?')">🗑️</a>
        </div></td>
      </tr>
      <% } } else { %>
      <tr><td colspan="6" style="text-align:center;padding:30px;color:#94a3b8;">No hay clientes registrados.</td></tr>
      <% } %>
    </tbody>
  </table>
</div>

<%@ include file="/views/footer.jsp" %>
