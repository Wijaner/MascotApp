<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="com.mascotapp.modelo.Usuario" %>
        <% 
    if (session.getAttribute("usuarioLogeado") == null) { 
        response.sendRedirect(request.getContextPath() + "/login.jsp"); 
        return; 
    } 
    Usuario sidebarUsuario = (Usuario) session.getAttribute("usuarioLogeado"); 
    String sidebarRol = (sidebarUsuario != null) ? sidebarUsuario.getRol() : "CLIENTE"; 
    
    // Aqui detectamos que rol tiene el usuario para saber que mostrarle a cada quien
    boolean esAdmin = "ADMINISTRADOR".equals(sidebarRol); 
    boolean esVet = "VETERINARIO".equals(sidebarRol); 
%>
            <nav class="sidebar">
                <div class="sidebar-header">
                    <div class="sidebar-logo">MASCOTAPP</div>
                    <% if (sidebarUsuario !=null && sidebarUsuario.getFotoUrl() !=null) { %>
                        <img src="${pageContext.request.contextPath}/imagenes/<%= sidebarUsuario.getFotoUrl() %>"
                            class="sidebar-avatar" alt="Avatar">
                        <% } else { %>
                            <div class="sidebar-avatar-placeholder">
                                <%= sidebarUsuario !=null ?
                                    sidebarUsuario.getPrimerNombre().substring(0,1).toUpperCase() : "?" %>
                            </div>
                            <% } %>
                                <div class="sidebar-username">
                                    <%= sidebarUsuario !=null ? sidebarUsuario.getPrimerNombre() + " " +
                                        sidebarUsuario.getPrimerApellido() : "" %>
                                </div>
                                <span class="sidebar-role role-<%= sidebarRol %>">
                                    <%= sidebarRol %>
                                </span>
                </div>

                <div class="sidebar-nav">
                    <a href="${pageContext.request.contextPath}/panel/inicio.jsp"><span
                            class="nav-icon">&#127968;</span>
                        Inicio</a>
                    <a href="${pageContext.request.contextPath}/panel/MascotaServlet?accion=listar"><span
                            class="nav-icon">&#128054;</span> Mis Mascotas</a>
                    <a href="${pageContext.request.contextPath}/panel/ProductoServlet?accion=listar"><span
                            class="nav-icon">&#128722;</span> Productos</a>
                    <a href="${pageContext.request.contextPath}/panel/AdopcionServlet?accion=listar"><span
                            class="nav-icon">&#128151;</span> Adopcion</a>
                    <a href="${pageContext.request.contextPath}/panel/NoticiaServlet?accion=listar"><span
                            class="nav-icon">&#128240;</span> Noticias</a>

                    <div class="nav-separator"></div>

                    <% if (esVet) { %>
                        <a href="${pageContext.request.contextPath}/panel/VentaServlet?accion=listar"><span
                                class="nav-icon">&#128181;</span> Mis Ventas</a>
                        <% } else { %>
                            <a href="${pageContext.request.contextPath}/panel/PagoServlet?accion=listar"><span
                                    class="nav-icon">&#128179;</span> Mis Compras</a>
                            <% } %>
                                <a href="${pageContext.request.contextPath}/panel/PerfilServlet"><span
                                        class="nav-icon">&#9881;</span> Mi Perfil</a>

                                <% if (esAdmin) { %>
                                    <div class="nav-separator"></div>
                                    <a href="${pageContext.request.contextPath}/panel/AdminServlet?accion=listar"><span
                                            class="nav-icon">&#128101;</span> Usuarios (Admin)</a>
                                    <% } %>
                </div>

                <div class="sidebar-footer">
                    <a href="${pageContext.request.contextPath}/login.jsp" class="btn-logout">Cerrar Sesion</a>
                </div>
            </nav>
            <div class="main-content">