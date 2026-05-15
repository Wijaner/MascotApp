<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Adopcion" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

                <!-- 
    Este es el panel de noticias. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->

                <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); %>

                    <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver al
                        Inicio</a>
                    <h2 class="section-title">&#128240; Noticias — Mascotas en Busca de Hogar</h2>
                    <p style="color: var(--color-text-light); margin-bottom: 24px; margin-top: -14px;">
                        Aqui puedes ver todas las mascotas que han sido publicadas para adopcion. Si deseas publicar una
                        mascota,
                        <a href="${pageContext.request.contextPath}/panel/AdopcionServlet?accion=listar"
                            style="color: var(--color-primary); font-weight: 600;">ve a la seccion de Adopcion</a>.
                    </p>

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
                                                    <h3>&#128151; <%= a.getNombreMascota() %> busca un hogar!</h3>
                                                    <p>
                                                        <strong>Especie:</strong>
                                                        <%= a.getEspecie() %> &bull;
                                                            <strong>Raza:</strong>
                                                            <%= a.getRaza() !=null ? a.getRaza() : "Mestizo" %> &bull;
                                                                <strong>Edad:</strong>
                                                                <%= a.getEdadAnios() %> anio(s)
                                                    </p>
                                                    <p style="margin-top: 10px;">
                                                        <%= a.getDescripcion() !=null ? a.getDescripcion()
                                                            : "Sin descripcion adicional." %>
                                                    </p>
                                                    <p
                                                        style="margin-top: 10px; font-weight: 600; color: var(--color-primary);">
                                                        &#128222; Contacto: <%= a.getContacto() !=null ? a.getContacto()
                                                            : "No disponible" %>
                                                    </p>
                                                </div>
                                                <div class="content-card-footer">
                                                    <span class="badge badge-<%= a.getEstado().toLowerCase() %>">
                                                        <%= a.getEstado() %>
                                                    </span>
                                                    <span>Publicado por: <%= a.getNombrePublicador() !=null ?
                                                            a.getNombrePublicador() : "Anonimo" %></span>
                                                </div>
                                </div>
                                <% } } else { %>
                                    <div class="card text-center" style="grid-column: 1 / -1; padding: 50px;">
                                        <div style="font-size: 3rem; margin-bottom: 15px;">&#128054;</div>
                                        <h3 style="color: var(--color-text); margin-bottom: 8px;">No hay noticias de
                                            adopcion aun</h3>
                                        <p style="color: var(--color-text-light);">Cuando alguien publique una mascota
                                            para adopcion, aparecera aqui como noticia para que todos la vean.</p>
                                        <a href="${pageContext.request.contextPath}/panel/AdopcionServlet?accion=listar"
                                            class="btn btn-primary" style="margin-top: 20px;">Ir a Publicar una
                                            Adopcion</a>
                                    </div>
                                    <% } %>
                    </div>

                    <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />