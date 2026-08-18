<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Incluir este archivo en todas las vistas: <%@ include file="/views/header.jsp" %> --%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>ControlStock</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/estilos.css">
</head>
<body>
<div class="layout">

  <!-- SIDEBAR -->
  <aside class="sidebar">
    <div class="sidebar-header">
      <div class="sidebar-brand">
        <div class="brand-icon">📦</div>
        <div>
          <div class="brand-name">ControlStock</div>
          <div class="brand-sub">Inventarios</div>
        </div>
      </div>
    </div>
    <nav class="sidebar-nav">
      <div class="nav-label">Principal</div>
      <a class="nav-item ${currentPage=='dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/dashboard">
        <span class="nav-icon">📊</span> Dashboard
      </a>
      <div class="nav-label">Gestión</div>
      <a class="nav-item ${currentPage=='productos' ? 'active' : ''}" href="${pageContext.request.contextPath}/productos?accion=listar">
        <span class="nav-icon">📦</span> Productos
      </a>
      <a class="nav-item ${currentPage=='ventas' ? 'active' : ''}" href="${pageContext.request.contextPath}/ventas">
        <span class="nav-icon">🛒</span> Ventas
      </a>
      <a class="nav-item ${currentPage=='clientes' ? 'active' : ''}" href="${pageContext.request.contextPath}/clientes?accion=listar">
        <span class="nav-icon">👥</span> Clientes
      </a>
    </nav>
    <div class="sidebar-footer">
      <div class="user-info">
        <div class="user-avatar">
          <%= ((String)session.getAttribute("usuarioNombre")).charAt(0) %>
        </div>
        <div>
          <div class="user-name"><%= session.getAttribute("usuarioNombre") %></div>
          <div class="user-role"><%= session.getAttribute("usuarioRol") %></div>
        </div>
        <a href="${pageContext.request.contextPath}/login?logout=1" class="logout-btn" title="Cerrar sesión">⏻</a>
      </div>
    </div>
  </aside>

  <!-- CONTENIDO -->
  <div class="main-content">
    <div class="topbar">
      <div>
        <div class="topbar-title">${pageTitle}</div>
        <div class="topbar-sub">${pageSubtitle}</div>
      </div>
      <span class="topbar-badge">
        <%= new java.text.SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", new java.util.Locale("es","CO")).format(new java.util.Date()) %>
      </span>
    </div>
    <div class="content-area">
