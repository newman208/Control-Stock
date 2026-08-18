<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.controlstock.model.Producto" %>
<%
    request.setAttribute("currentPage", "productos");
    request.setAttribute("pageTitle", "Gestión de Productos");
    request.setAttribute("pageSubtitle", "Administra tu inventario");
    List<Producto> productos = (List<Producto>) request.getAttribute("productos");
    Producto editar = (Producto) request.getAttribute("producto");
    String modo = (String) request.getAttribute("modo");
    String msg  = request.getParameter("msg");
%>
<%@ include file="/views/header.jsp" %>

<!-- MENSAJE DE ÉXITO -->
<% if (msg != null) { %>
  <div class="alert-success">
    <% if ("guardado".equals(msg))    out.print("✅ Producto guardado correctamente."); %>
    <% if ("actualizado".equals(msg)) out.print("✅ Producto actualizado correctamente."); %>
    <% if ("eliminado".equals(msg))   out.print("⚠️ Producto eliminado."); %>
  </div>
<% } %>

<!-- FORMULARIO: NUEVO O EDITAR PRODUCTO -->
<div class="card" style="margin-bottom:20px;">
  <div class="card-header">
    <div class="card-title"><%= (editar != null) ? "✏️ Editar Producto" : "➕ Nuevo Producto" %></div>
  </div>
  <div style="padding:20px;">

    <%-- POST al Servlet de Productos --%>
    <form action="${pageContext.request.contextPath}/productos" method="POST">
      <input type="hidden" name="accion" value="<%= (editar != null) ? "actualizar" : "guardar" %>">
      <% if (editar != null) { %>
        <input type="hidden" name="id" value="<%= editar.getId() %>">
      <% } %>

      <div class="form-row">
        <div class="form-group">
          <label>Nombre *</label>
          <input type="text" name="nombre" value="<%= (editar != null) ? editar.getNombre() : "" %>" placeholder="Nombre del producto" required>
        </div>
        <div class="form-group">
          <label>Categoría *</label>
          <select name="categoria" required>
            <option value="">Seleccionar...</option>
            <% String[] cats = {"Electrónica","Periféricos","Audio","Redes","Accesorios"};
               for (String cat : cats) {
                 String sel = (editar != null && cat.equals(editar.getCategoria())) ? "selected" : "";
            %>
              <option value="<%= cat %>" <%= sel %>><%= cat %></option>
            <% } %>
          </select>
        </div>
        <div class="form-group">
          <label>Stock *</label>
          <input type="number" name="stock" value="<%= (editar != null) ? editar.getStock() : "0" %>" min="0" required>
        </div>
        <div class="form-group">
          <label>Precio (COP) *</label>
          <input type="number" name="precio" value="<%= (editar != null) ? (int)editar.getPrecio() : "0" %>" min="0" required>
        </div>
      </div>

      <div style="display:flex;gap:10px;margin-top:10px;">
        <button type="submit" class="btn btn-success">💾 Guardar</button>
        <% if (editar != null) { %>
          <a href="${pageContext.request.contextPath}/productos?accion=listar" class="btn btn-outline">✕ Cancelar</a>
        <% } %>
      </div>
    </form>
  </div>
</div>

<!-- TABLA DE PRODUCTOS -->
<div class="card">
  <div class="card-header">
    <div class="card-title">📦 Lista de Productos</div>
  </div>
  <table>
    <thead>
      <tr><th>#</th><th>Nombre</th><th>Categoría</th><th>Stock</th><th>Precio</th><th>Estado</th><th>Acciones</th></tr>
    </thead>
    <tbody>
      <% if (productos != null && !productos.isEmpty()) {
           for (Producto p : productos) {
             String badgeClass = p.getEstado().equals("Activo") ? "badge-success" :
                                 p.getEstado().equals("Bajo stock") ? "badge-warning" : "badge-danger";
      %>
      <tr>
        <td><b>#<%= p.getId() %></b></td>
        <td><%= p.getNombre() %></td>
        <td><span class="badge badge-gray"><%= p.getCategoria() %></span></td>
        <td><%= p.getStock() %></td>
        <td><b>$<%= String.format("%,.0f", p.getPrecio()) %></b></td>
        <td><span class="badge <%= badgeClass %>"><%= p.getEstado() %></span></td>
        <td>
          <div class="actions-cell">
            <%-- GET para editar --%>
            <a href="${pageContext.request.contextPath}/productos?accion=editar&id=<%= p.getId() %>" class="btn btn-sm btn-info">✏️</a>
            <%-- GET para eliminar --%>
            <a href="${pageContext.request.contextPath}/productos?accion=eliminar&id=<%= p.getId() %>"
               class="btn btn-sm btn-danger"
               onclick="return confirm('¿Eliminar este producto?')">🗑️</a>
          </div>
        </td>
      </tr>
      <% } } else { %>
      <tr><td colspan="7" style="text-align:center;padding:30px;color:#94a3b8;">No hay productos registrados.</td></tr>
      <% } %>
    </tbody>
  </table>
</div>

<%@ include file="/views/footer.jsp" %>
