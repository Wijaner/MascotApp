<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Adopcion" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

                

                <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); boolean puedePublicar="CLIENTE"
                    .equals(usuario.getRol()) || "ADMINISTRADOR" .equals(usuario.getRol()) || "VETERINARIO"
                    .equals(usuario.getRol()); %>

                    <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver al
                        Inicio</a>
                    <h2 class="section-title">&#128151; Mascotas en Adopcion</h2>


                    <% if (puedePublicar) { %>
                        <div class="form-panel mb-20" style="max-width: 700px;">
                            <h3>Publicar Mascota en Adopcion</h3>
                            <form action="${pageContext.request.contextPath}/panel/AdopcionServlet" method="POST"
                                enctype="multipart/form-data">
                                <input type="hidden" name="accion" value="crear">
                                <div class="form-row">
                                    <div class="form-group">
                                        <label>Nombre de la Mascota</label>
                                        <input type="text" name="nombre_mascota" required>
                                    </div>
                                    <div class="form-group">
                                        <label>Especie</label>
                                        <input type="text" name="especie" required placeholder="Ej. Perro, Gato">
                                    </div>
                                </div>
                                <div class="form-row">
                                    <div class="form-group">
                                        <label>Raza</label>
                                        <input type="text" name="raza">
                                    </div>
                                    <div class="form-group">
                                        <label>Edad (anios)</label>
                                        <input type="number" name="edad_anios" min="0">
                                    </div>
                                </div>
                                <div class="form-group">
                                    <label>Descripcion</label>
                                    <textarea name="descripcion" rows="3"
                                        placeholder="Describe la personalidad, cuidados especiales, etc."></textarea>
                                </div>
                                <div class="form-row">
                                    <div class="form-group">
                                        <label>Contacto (Telefono o Email)</label>
                                        <input type="text" name="contacto" required>
                                    </div>
                                    <div class="form-group">
                                        <label>Foto</label>
                                        <input type="file" name="foto" accept="image/*">
                                    </div>
                                </div>
                                <button type="submit" class="btn btn-primary">Publicar para Adopcion</button>
                            </form>
                        </div>
                        <% } %>

                            <div class="content-grid">
                                <% List<Adopcion> adopciones = (List<Adopcion>) request.getAttribute("adopciones");
                                        if (adopciones != null && !adopciones.isEmpty()) {
                                        for (Adopcion a : adopciones) {
                                        %>

                                        <div class="content-card animate-in">
                                            <% if (a.getFotoUrl() !=null) { %>
                                                <img src="${pageContext.request.contextPath}/imagenes/<%= a.getFotoUrl() %>"
                                                    class="content-card-img">
                                                <% } else { %>
                                                    <div class="content-card-img-placeholder">&#128054;</div>
                                                    <% } %>
                                                        <div class="content-card-body">
                                                            <h3>
                                                                <%= a.getNombreMascota() %>
                                                            </h3>
                                                            <p><strong>Especie:</strong>
                                                                <%= a.getEspecie() %> | <strong>Raza:</strong>
                                                                    <%= a.getRaza() !=null ? a.getRaza() : "Mestizo" %>
                                                                        | <strong>Edad:</strong>
                                                                        <%= a.getEdadAnios() %> anio(s)
                                                            </p>
                                                            <p style="margin-top: 8px;">
                                                                <%= a.getDescripcion() !=null ? a.getDescripcion() : ""
                                                                    %>
                                                            </p>
                                                            <p style="margin-top: 8px;"><strong>Contacto:</strong>
                                                                <%= a.getContacto() !=null ? a.getContacto() : "-" %>
                                                            </p>
                                                        </div>
                                                        <div class="content-card-footer">
                                                            <span
                                                                class="badge badge-<%= a.getEstado().toLowerCase() %>">
                                                                <%= a.getEstado() %>
                                                            </span>
                                                            <span>Publicado por: <%= a.getNombrePublicador() !=null ?
                                                                    a.getNombrePublicador() : "Anonimo" %></span>
                                                        </div>
                                                        <% if (a.getIdUsuario()==usuario.getId() || "ADMINISTRADOR"
                                                            .equals(usuario.getRol())) { %>
                                                            <div style="padding: 10px 20px 15px; text-align: right;">
                                                                <a href="AdopcionServlet?accion=eliminar&id=<%= a.getId() %>"
                                                                    class="btn btn-danger btn-sm"
                                                                    onclick="return confirm('Seguro que deseas eliminar?');">Eliminar</a>
                                                            </div>
                                                            <% } %>
                                        </div>
                                        <% } } else { %>
                                            <div class="card text-center" style="grid-column: 1 / -1; padding: 40px;">
                                                <p style="color: var(--color-text-light); font-size: 1.1rem;">No hay
                                                    mascotas publicadas para adopcion en este momento.</p>
                                            </div>
                                            <% } %>
                            </div>

                            <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />