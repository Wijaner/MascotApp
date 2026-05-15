<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Mascota" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

                <!-- 
    Este es el panel de mascotas. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->

                <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); String
                    accionEditar=request.getParameter("accion"); Mascota mEditar=null; if
                    ("ver_editar".equals(accionEditar)) { String idStr=request.getParameter("id"); if (idStr !=null) {
                    int idEditar=Integer.parseInt(idStr); List<Mascota> l = (List<Mascota>)
                        request.getAttribute("mascotas");
                        if (l != null) { for (Mascota m : l) { if (m.getId() == idEditar) { mEditar = m; break; } } }
                        }
                        }
                        %>

                        <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver
                            al Inicio</a>
                        <h2 class="section-title">&#128054; Mis Mascotas</h2>

                        <div class="flex-split">
                            <div class="panel-left">
                                <div class="form-panel">
                                    <h3>
                                        <%= mEditar !=null ? "Editar Mascota" : "Registrar Nueva Mascota" %>
                                    </h3>
                                    <form action="${pageContext.request.contextPath}/panel/MascotaServlet" method="POST"
                                        enctype="multipart/form-data">
                                        <% if (mEditar !=null) { %>
                                            <input type="hidden" name="accion" value="editar">
                                            <input type="hidden" name="id" value="<%= mEditar.getId() %>">
                                            <% } else { %>
                                                <input type="hidden" name="accion" value="crear">
                                                <% } %>
                                                    <div class="form-group">
                                                        <label>Nombre</label>
                                                        <input type="text" name="nombre"
                                                            value="<%= mEditar != null ? mEditar.getNombre() : "" %>"
                                                            required>
                                                    </div>
                                                    <div class="form-row">
                                                        <div class="form-group">
                                                            <label>Especie</label>
                                                            <input type="text" name="especie"
                                                                value="<%= mEditar != null ? mEditar.getEspecie() : "" %>"
                                                                required placeholder="Ej. Perro, Gato">
                                                        </div>
                                                        <div class="form-group">
                                                            <label>Raza</label>
                                                            <input type="text" name="raza"
                                                                value="<%= mEditar != null && mEditar.getRaza() != null ? mEditar.getRaza() : "" %>">
                                                        </div>
                                                    </div>
                                                    <div class="form-group">
                                                        <label>Fecha de Nacimiento</label>
                                                        <input type="date" name="fecha_nacimiento"
                                                            value="<%= mEditar != null && mEditar.getFechaNacimiento() != null ? new java.sql.Date(mEditar.getFechaNacimiento().getTime()).toString() : "" %>"
                                                            required>
                                                    </div>
                                                    <div class="form-group">
                                                        <label>Foto</label>
                                                        <% if (mEditar !=null && mEditar.getFotoUrl() !=null) { %>
                                                            <img src="${pageContext.request.contextPath}/imagenes/<%= mEditar.getFotoUrl() %>"
                                                                class="table-img" style="margin-bottom: 8px;">
                                                            <small style="color: var(--color-text-light);">Subir nueva
                                                                imagen reemplazara la anterior</small>
                                                            <% } %>
                                                                <input type="file" name="foto" accept="image/*">
                                                    </div>
                                                    <button type="submit" class="btn btn-primary btn-block">
                                                        <%= mEditar !=null ? "Guardar Cambios" : "Registrar Mascota" %>
                                                    </button>
                                                    <% if (mEditar !=null) { %>
                                                        <a href="MascotaServlet?accion=listar"
                                                            class="btn btn-link btn-block"
                                                            style="margin-top: 10px; display: block; text-align: center;">Cancelar</a>
                                                        <% } %>
                                    </form>
                                </div>
                            </div>

                            <div class="panel-right">
                                <div class="table-container">
                                    <table class="data-table">
                                        <thead>
                                            <tr>
                                                <th>Foto</th>
                                                <th>Nombre</th>
                                                <th>Especie</th>
                                                <th>Raza</th>
                                                <th>Acciones</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <% List<Mascota> mascotas = (List<Mascota>)
                                                    request.getAttribute("mascotas");
                                                    if (mascotas != null && !mascotas.isEmpty()) {
                                                    for (Mascota m : mascotas) {
                                                    %>
                                                    <tr>
                                                        <td>
                                                            <% if (m.getFotoUrl() !=null) { %>
                                                                <img src="${pageContext.request.contextPath}/imagenes/<%= m.getFotoUrl() %>"
                                                                    class="table-img">
                                                                <% } else { %>
                                                                    <div class="table-img-placeholder">&#128054;</div>
                                                                    <% } %>
                                                        </td>
                                                        <td><strong>
                                                                <%= m.getNombre() %>
                                                            </strong></td>
                                                        <td>
                                                            <%= m.getEspecie() %>
                                                        </td>
                                                        <td>
                                                            <%= m.getRaza() !=null ? m.getRaza() : "-" %>
                                                        </td>
                                                        <td>
                                                            <a href="MascotaServlet?accion=ver_editar&id=<%= m.getId() %>"
                                                                class="btn btn-warning btn-sm">Editar</a>
                                                            <a href="MascotaServlet?accion=eliminar&id=<%= m.getId() %>"
                                                                class="btn btn-danger btn-sm"
                                                                onclick="return confirm('Seguro que deseas eliminar esta mascota?');">Eliminar</a>
                                                        </td>
                                                    </tr>
                                                    <% } } else { %>
                                                        <tr>
                                                            <td colspan="5" class="text-center"
                                                                style="padding: 30px; color: var(--color-text-light);">
                                                                No tienes mascotas registradas aun.</td>
                                                        </tr>
                                                        <% } %>
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>

                        <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />