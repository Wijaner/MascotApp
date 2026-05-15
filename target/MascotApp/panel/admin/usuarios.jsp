<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <!-- Aqui es donde se muestra la tabla de usuarios, los datos se obtienen del servlet AdminServlet  -->
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Usuario" %>
            <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
            <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

            <!-- Se verifica que el usuario sea administrador, si no lo es, se redirige a la pagina de inicio -->
            <% Usuario adminUser=(Usuario) session.getAttribute("usuarioLogeado"); if
                (!"ADMINISTRADOR".equals(adminUser.getRol())) { response.sendRedirect(request.getContextPath()
                + "/panel/inicio.jsp" ); return; } %>

                <!-- si el usuario es administrador se muestra la tabla de usuarios -->
                <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver al
                    Inicio</a>
                <h2 class="section-title">&#128101; Administrar Usuarios</h2>

                <!-- Si hay un mensaje o error se muestra -->
                <% if (request.getParameter("mensaje") !=null) { %>
                    <div class="alert alert-success">
                        <%= request.getParameter("mensaje") %>
                    </div>
                    <% } %>
                        <% if (request.getParameter("error") !=null) { %>
                            <div class="alert alert-danger">
                                <%= request.getParameter("error") %>
                            </div>
                            <% } %>
                                <!-- Aqui se muestra la tabla de usuarios -->
                                <div class="table-container">
                                    <table class="data-table">
                                        <thead>
                                            <tr>
                                                <th>ID</th>
                                                <th>Foto</th>
                                                <th>Nombre Completo</th>
                                                <th>Usuario</th>
                                                <th>Correo</th>
                                                <th>Rol Actual</th>
                                                <th>Cambiar Rol</th>
                                                <th>Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <!-- Aqui se itera sobre la lista de usuarios y se muestra cada uno en una fila -->
                                            <% List<Usuario> usuarios = (List<Usuario>)
                                                    request.getAttribute("usuarios");
                                                    if (usuarios != null) {
                                                    for (Usuario u : usuarios) {
                                                    %>
                                                    <tr>
                                                        <td>
                                                            <%= u.getId() %>
                                                        </td>
                                                        <td>
                                                            <!-- Se muestra la foto del usuario si tiene una, si no, se muestra un circulo con un icono -->
                                                            <% if (u.getFotoUrl() !=null) { %>
                                                                <img src="${pageContext.request.contextPath}/imagenes/<%= u.getFotoUrl() %>"
                                                                    class="table-img" style="border-radius: 50%;">
                                                                <% } else { %>
                                                                    <div class="table-img-placeholder"
                                                                        style="border-radius: 50%;">&#128100;</div>
                                                                    <% } %>
                                                        </td>
                                                        <td><strong>
                                                                <%= u.getPrimerNombre() %>
                                                                    <%= u.getPrimerApellido() %>
                                                            </strong></td>
                                                        <td>
                                                            <%= u.getUsuario() %>
                                                        </td>
                                                        <td>
                                                            <%= u.getCorreo() %>
                                                        </td>
                                                        <!-- Aqui se muestra el rol del usuario -->
                                                        <td><span class="sidebar-role role-<%= u.getRol() %>">
                                                                <%= u.getRol() %>
                                                            </span></td>
                                                        <!-- Aqui se muestra el boton de cambiar rol -->
                                                        <td>
                                                            <% if (u.getId() !=adminUser.getId()) { %>
                                                                <form
                                                                    action="${pageContext.request.contextPath}/panel/AdminServlet"
                                                                    method="GET"
                                                                    style="display: flex; gap: 6px; align-items: center;">
                                                                    <input type="hidden" name="accion"
                                                                        value="cambiar_rol">
                                                                    <input type="hidden" name="id"
                                                                        value="<%= u.getId() %>">
                                                                    <!-- Aqui se muestra el select para cambiar el rol -->
                                                                    <select name="rol"
                                                                        style="padding: 6px 10px; border-radius: 8px; border: 2px solid #e0e0e0; font-family: 'Poppins', sans-serif; font-size: 0.8rem;">
                                                                        <option value="CLIENTE" <%="CLIENTE"
                                                                            .equals(u.getRol()) ? "selected" : "" %>
                                                                            >CLIENTE</option>
                                                                        <option value="VETERINARIO" <%="VETERINARIO"
                                                                            .equals(u.getRol()) ? "selected" : "" %>
                                                                            >VETERINARIO</option>
                                                                        <option value="ADMINISTRADOR" <%="ADMINISTRADOR"
                                                                            .equals(u.getRol()) ? "selected" : "" %>
                                                                            >ADMINISTRADOR</option>
                                                                    </select>
                                                                    <button type="submit"
                                                                        class="btn btn-primary btn-sm">Aplicar</button>
                                                                </form>
                                                                <% } else { %>
                                                                    <span
                                                                        style="color: var(--color-text-light); font-size: 0.8rem;">Tu
                                                                        cuenta</span>
                                                                    <% } %>
                                                        </td>
                                                        <td>
                                                            <!-- Aqui se muestra el boton de eliminar -->
                                                            <% if (u.getId() !=adminUser.getId()) { %>
                                                                <button onclick="confirmarEliminar(<%= u.getId() %>)"
                                                                    class="btn btn-danger btn-sm"
                                                                    title="Eliminar Usuario">&#128465;</button>
                                                                <% } %>
                                                        </td>
                                                    </tr>
                                                    <% } } %>
                                        </tbody>
                                    </table>
                                </div>
                                <script>
                                    // Se muestra una alerta de confirmacion para eliminar un usuario
                                    function confirmarEliminar(id) {
                                        if (confirm('¿Estás seguro de que deseas eliminar este usuario? Esta acción no se puede deshacer.')) {
                                            window.location.href = '${pageContext.request.contextPath}/panel/AdminServlet?accion=eliminar&id=' + id;
                                        }
                                    }
                                </script>
                                <!-- Pie de pagina -->
                                <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />