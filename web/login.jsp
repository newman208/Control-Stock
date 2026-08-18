<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>ControlStock - Iniciar Sesión</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="login-page">
  <div class="login-card">
    <div class="login-logo">
      <div class="logo-icon">📦</div>
      <h1>ControlStock</h1>
      <p>Sistema de Gestión de Inventarios</p>
    </div>

    <%-- Mostrar error si existe --%>
    <% if (request.getAttribute("error") != null) { %>
      <div class="alert-error"><%= request.getAttribute("error") %></div>
    <% } %>

    <%-- FORMULARIO → POST al Servlet de Login --%>
    <form action="${pageContext.request.contextPath}/login" method="POST">
      <div class="form-group">
        <label for="email">Correo electrónico</label>
        <input type="email" id="email" name="email" placeholder="admin@controlstock.com" required>
      </div>
      <div class="form-group">
        <label for="password">Contraseña</label>
        <input type="password" id="password" name="password" placeholder="••••••" required>
      </div>
      <button type="submit" class="btn btn-primary btn-block">🔐 Iniciar Sesión</button>
    </form>

    <p class="hint">Demo: admin@controlstock.com / 123456</p>
  </div>
</div>
</body>
</html>
