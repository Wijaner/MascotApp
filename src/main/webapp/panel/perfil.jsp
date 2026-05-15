<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="com.mascotapp.modelo.Usuario" %>
        <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
        <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

        <!-- 
    Este es el panel de perfil. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->

        <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); %>

            <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver al Inicio</a>
            <h2 class="section-title">&#9881; Mi Perfil</h2>

            <% if (request.getParameter("mensaje") !=null) { %>
                <div class="alert alert-success">
                    <%= request.getParameter("mensaje") %>
                </div>
                <% } %>

                    <div class="flex-split">
                        <div class="panel-left">
                            <div class="card text-center" style="padding: 30px;">
                                <% if (usuario.getFotoUrl() !=null) { %>
                                    <img src="${pageContext.request.contextPath}/imagenes/<%= usuario.getFotoUrl() %>"
                                        style="width: 120px; height: 120px; border-radius: 50%; object-fit: cover; border: 4px solid var(--color-primary); margin-bottom: 15px;">
                                    <% } else { %>
                                        <div
                                            style="width: 120px; height: 120px; border-radius: 50%; background: linear-gradient(135deg, var(--color-primary), var(--color-secondary)); display: flex; align-items: center; justify-content: center; margin: 0 auto 15px; font-size: 3rem; color: white; font-weight: 700;">
                                            <%= usuario.getPrimerNombre().substring(0,1).toUpperCase() %>
                                        </div>
                                        <% } %>
                                            <h3>
                                                <%= usuario.getPrimerNombre() %>
                                                    <%= usuario.getPrimerApellido() %>
                                            </h3>
                                            <span class="sidebar-role role-<%= usuario.getRol() %>"
                                                style="margin-top: 8px;">
                                                <%= usuario.getRol() %>
                                            </span>
                                            <p
                                                style="margin-top: 12px; color: var(--color-text-light); font-size: 0.85rem;">
                                                <strong>Usuario:</strong>
                                                <%= usuario.getUsuario() %><br>
                                                    <strong>Correo:</strong>
                                                    <%= usuario.getCorreo() %><br>
                                                        <strong>Documento:</strong>
                                                        <%= usuario.getTipoDocumento() %> - <%=
                                                                usuario.getNumeroDocumento() %>
                                            </p>
                            </div>
                        </div>

                        <div class="panel-right">
                            <div class="form-panel">
                                <h3>Editar Informacion</h3>
                                <form action="${pageContext.request.contextPath}/panel/PerfilServlet" method="POST"
                                    enctype="multipart/form-data">
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label>Primer Nombre</label>
                                            <input type="text" name="primer_nombre"
                                                value="<%= usuario.getPrimerNombre() %>" required>
                                        </div>
                                        <div class="form-group">
                                            <label>Segundo Nombre</label>
                                            <input type="text" name="segundo_nombre"
                                                value="<%= usuario.getSegundoNombre() != null ? usuario.getSegundoNombre() : "" %>">
                                        </div>
                                    </div>
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label>Primer Apellido</label>
                                            <input type="text" name="primer_apellido"
                                                value="<%= usuario.getPrimerApellido() %>" required>
                                        </div>
                                        <div class="form-group">
                                            <label>Segundo Apellido</label>
                                            <input type="text" name="segundo_apellido"
                                                value="<%= usuario.getSegundoApellido() != null ? usuario.getSegundoApellido() : "" %>">
                                        </div>
                                    </div>
                                    <div class="form-row">
                                        <div class="form-group">
                                            <label>Correo Electronico</label>
                                            <input type="email" name="correo" value="<%= usuario.getCorreo() %>"
                                                required>
                                        </div>
                                        <div class="form-group">
                                            <label>Genero</label>
                                            <select name="genero" required>
                                                <option value="Masculino" <%="Masculino" .equals(usuario.getGenero())
                                                    ? "selected" : "" %>>Masculino</option>
                                                <option value="Femenino" <%="Femenino" .equals(usuario.getGenero())
                                                    ? "selected" : "" %>>Femenino</option>
                                                <option value="Otro" <%="Otro" .equals(usuario.getGenero()) ? "selected"
                                                    : "" %>>Otro</option>
                                            </select>
                                        </div>
                                    </div>
                                    <div class="form-group">
                                        <label>Fecha de Nacimiento</label>
                                        <input type="date" name="fecha_nacimiento"
                                            value="<%= usuario.getFechaNacimiento() != null ? new java.sql.Date(usuario.getFechaNacimiento().getTime()).toString() : "" %>">
                                    </div>
                                    <div class="form-group">
                                        <label>Nueva Contrasena (dejar vacio para mantener la actual)</label>
                                        <input type="password" name="nueva_contrasena"
                                            placeholder="Ingresa nueva contrasena...">
                                    </div>
                                    <div class="form-group">
                                        <label>Cambiar Foto de Perfil</label>
                                        <input type="file" name="foto" accept="image/*">
                                    </div>
                                    <button type="submit" class="btn btn-primary btn-block">Guardar Cambios</button>
                                </form>
                            </div>
                        </div>
                    </div>

                    <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />