<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="com.mascotapp.modelo.Usuario" %>

        <!-- 

    Este es el panel de inicio. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado, se redirige al login

-->
        <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); if (usuario==null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp" ); return; } String rol=usuario.getRol();
            boolean esAdmin="ADMINISTRADOR" .equals(rol); boolean esVet="VETERINARIO" .equals(rol); %>
            <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
            <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

            <div class="page-header animate-in">
                <h1>Bienvenido, <%= usuario.getPrimerNombre() %>! &#128075;</h1>
                <p>Panel de control de MascotApp &mdash; Tu asistente para el cuidado de mascotas</p>
            </div>

            <div class="dashboard-grid">
                <!-- Si el usuario no esta logeado no puedes acceder a esta pagina -->
                <a href="${pageContext.request.contextPath}/panel/MascotaServlet?accion=listar"
                    class="dash-card animate-in">
                    <div class="dash-card-icon icon-mascotas">&#128054;</div>
                    <div class="dash-card-info">
                        <h3>Mis Mascotas</h3>
                        <p>Registra y gestiona tus mascotas</p>
                    </div>
                </a>

                <a href="${pageContext.request.contextPath}/panel/ProductoServlet?accion=listar"
                    class="dash-card animate-in">
                    <div class="dash-card-icon icon-productos">&#128722;</div>
                    <div class="dash-card-info">
                        <h3>Productos</h3>
                        <p>Catalogo de alimentos y accesorios</p>
                    </div>
                </a>

                <a href="${pageContext.request.contextPath}/panel/AdopcionServlet?accion=listar"
                    class="dash-card animate-in">
                    <div class="dash-card-icon icon-adopcion">&#128151;</div>
                    <div class="dash-card-info">
                        <h3>Adopcion</h3>
                        <p>Publica o adopta una mascota</p>
                    </div>
                </a>

                <a href="${pageContext.request.contextPath}/panel/NoticiaServlet?accion=listar"
                    class="dash-card animate-in">
                    <div class="dash-card-icon icon-noticias">&#128240;</div>
                    <div class="dash-card-info">
                        <h3>Noticias</h3>
                        <p>Ultimas novedades sobre adopcion</p>
                    </div>
                </a>

                <% if (esVet) { %>
                    <a href="${pageContext.request.contextPath}/panel/VentaServlet?accion=listar"
                        class="dash-card animate-in">
                        <div class="dash-card-icon icon-ventas"
                            style="background: linear-gradient(135deg, #FF9800, #F57C00);">&#128181;</div>
                        <div class="dash-card-info">
                            <h3>Mis Ventas</h3>
                            <p>Control de productos vendidos</p>
                        </div>
                    </a>
                    <% } else { %>
                        <a href="${pageContext.request.contextPath}/panel/PagoServlet?accion=listar"
                            class="dash-card animate-in">
                            <div class="dash-card-icon icon-pagos">&#128179;</div>
                            <div class="dash-card-info">
                                <h3>Mis Compras</h3>
                                <p>Historial de pagos y pedidos</p>
                            </div>
                        </a>
                        <% } %>

                            <a href="${pageContext.request.contextPath}/panel/PerfilServlet"
                                class="dash-card animate-in">
                                <div class="dash-card-icon icon-perfil">&#9881;</div>
                                <div class="dash-card-info">
                                    <h3>Mi Perfil</h3>
                                    <p>Edita tu informacion personal</p>
                                </div>
                            </a>

                            <% if (esAdmin) { %>
                                <a href="${pageContext.request.contextPath}/panel/AdminServlet?accion=listar"
                                    class="dash-card animate-in">
                                    <div class="dash-card-icon icon-admin">&#128101;</div>
                                    <div class="dash-card-info">
                                        <h3>Administrar Usuarios</h3>
                                        <p>Gestiona roles y usuarios del sistema</p>
                                    </div>
                                </a>
                                <% } %>
            </div>

            <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />