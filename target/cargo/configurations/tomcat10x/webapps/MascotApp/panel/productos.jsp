<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ page import="java.util.List" %>
        <%@ page import="com.mascotapp.modelo.Producto" %>
            <%@ page import="com.mascotapp.modelo.Usuario" %>
                <jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />
                <jsp:include page="/WEB-INF/fragmentos/sidebar.jsp" />

                <!-- 
    Este es el panel de productos. Como tiene el mismo formato de sidebar y encabezado que el resto de paginas,
    lo importamos por medio de los fragmentos de JSP.
    Lo que hace distinto a esta pagina de las demas es el contenido principal, que es el que se cambia segun el rol del usuario.
    Obtenemos el usuario logeado y el rol que tiene para saber que mostrarle a cada quien
    Si el usuario no esta logeado no puedes acceder a esta pagina
-->
                <% Usuario usuario=(Usuario) session.getAttribute("usuarioLogeado"); String rol=usuario.getRol();
                    boolean puedeEditar="ADMINISTRADOR" .equals(rol) || "VETERINARIO" .equals(rol); String
                    accionEditar=request.getParameter("accion"); Producto pEditar=null; if
                    ("ver_editar".equals(accionEditar) && puedeEditar) { String idStr=request.getParameter("id"); if
                    (idStr !=null) { int idEditar=Integer.parseInt(idStr); List<Producto> l = (List<Producto>)
                        request.getAttribute("productos");
                        if (l != null) { for (Producto p : l) { if (p.getId() == idEditar) { pEditar = p; break; } } }
                        }
                        }
                        %>

                        <a href="${pageContext.request.contextPath}/panel/inicio.jsp" class="back-link">&#8592; Volver
                            al Inicio</a>
                        <h2 class="section-title">&#128722; Catalogo de Productos</h2>

                        <!-- Botón para ver carrito -->
                        <div style="margin-bottom: 20px;">
                            <a href="${pageContext.request.contextPath}/panel/CarritoServlet?accion=ver"
                                class="btn btn-secondary">
                                &#128722; Ver Carrito
                            </a>
                        </div>

                        <div class="flex-split">
                            <% if (puedeEditar) { %>
                                <div class="panel-left">
                                    <div class="form-panel">
                                        <h3>
                                            <%= pEditar !=null ? "Editar Producto" : "Agregar Producto" %>
                                        </h3>
                                        <form action="${pageContext.request.contextPath}/panel/ProductoServlet"
                                            method="POST" enctype="multipart/form-data">
                                            <% if (pEditar !=null) { %>
                                                <input type="hidden" name="accion" value="editar">
                                                <input type="hidden" name="id" value="<%= pEditar.getId() %>">
                                                <% } else { %>
                                                    <input type="hidden" name="accion" value="crear">
                                                    <% } %>
                                                        <div class="form-group">
                                                            <label>Nombre</label>
                                                            <input type="text" name="nombre"
                                                                value="<%= pEditar != null ? pEditar.getNombre() : "" %>"
                                                                required>
                                                        </div>
                                                        <div class="form-group">
                                                            <label>Descripcion</label>
                                                            <textarea name="descripcion"
                                                                rows="3"><%= pEditar != null ? pEditar.getDescripcion() : "" %></textarea>
                                                        </div>
                                                        <div class="form-group">
                                                            <label>Categoria</label>
                                                            <input type="text" name="categoria"
                                                                value="<%= pEditar != null && pEditar.getCategoria() != null ? pEditar.getCategoria() : "" %>">
                                                        </div>
                                                        <div class="form-row">
                                                            <div class="form-group">
                                                                <label>Precio ($)</label>
                                                                <input type="number" step="0.01" name="precio"
                                                                    value="<%= pEditar != null ? pEditar.getPrecio() : "" %>"
                                                                    required>
                                                            </div>
                                                            <div class="form-group">
                                                                <label>Stock</label>
                                                                <input type="number" name="stock"
                                                                    value="<%= pEditar != null ? pEditar.getStock() : "" %>"
                                                                    required>
                                                            </div>
                                                        </div>
                                                        <div class="form-group">
                                                            <label>Foto</label>
                                                            <% if (pEditar !=null && pEditar.getFotoUrl() !=null) { %>
                                                                <img src="${pageContext.request.contextPath}/imagenes/<%= pEditar.getFotoUrl() %>"
                                                                    class="table-img" style="margin-bottom: 8px;">
                                                                <% } %>
                                                                    <input type="file" name="foto" accept="image/*">
                                                        </div>
                                                        <button type="submit" class="btn btn-primary btn-block">
                                                            <%= pEditar !=null ? "Guardar Cambios" : "Agregar Producto"
                                                                %>
                                                        </button>
                                                        <% if (pEditar !=null) { %>
                                                            <a href="ProductoServlet?accion=listar"
                                                                class="btn btn-link btn-block"
                                                                style="margin-top:10px;display:block;text-align:center;">Cancelar</a>
                                                            <% } %>
                                        </form>
                                    </div>
                                </div>
                                <% } %>

                                    <div class="<%= puedeEditar ? " panel-right" : "" %>" style="<%= !puedeEditar
                                            ? "width:100%" : "" %>">
                                            <div class="content-grid">
                                                <% List<Producto> productos = (List<Producto>)
                                                        request.getAttribute("productos");
                                                        if (productos != null && !productos.isEmpty()) {
                                                        for (Producto p : productos) {
                                                        %>
                                                        <div class="content-card animate-in">
                                                            <% if (p.getFotoUrl() !=null) { %>
                                                                <img src="${pageContext.request.contextPath}/imagenes/<%= p.getFotoUrl() %>"
                                                                    class="content-card-img">
                                                                <% } else { %>
                                                                    <div class="content-card-img-placeholder">&#128722;
                                                                    </div>
                                                                    <% } %>
                                                                        <div class="content-card-body">
                                                                            <h3>
                                                                                <%= p.getNombre() %>
                                                                            </h3>
                                                                            <p><strong>Categoria:</strong>
                                                                                <%= p.getCategoria() !=null ?
                                                                                    p.getCategoria() : "-" %>
                                                                            </p>
                                                                            <p style="margin-top: 8px;">
                                                                                <%= p.getDescripcion() !=null ?
                                                                                    p.getDescripcion() : "" %>
                                                                            </p>
                                                                            <p
                                                                                style="margin-top: 8px; color: var(--color-success); font-weight: bold;">
                                                                                Precio: $<%= String.format("%.2f",
                                                                                    p.getPrecio()) %>
                                                                            </p>
                                                                            <p style="margin-top: 8px;">
                                                                                <strong>Stock:</strong>
                                                                                <%= p.getStock() %> disponible(s)
                                                                            </p>
                                                                        </div>
                                                                        <div class="content-card-footer">
                                                                            <% if (puedeEditar) { %>
                                                                                <a href="ProductoServlet?accion=ver_editar&id=<%= p.getId() %>"
                                                                                    class="btn btn-warning btn-sm">Editar</a>
                                                                                <a href="ProductoServlet?accion=eliminar&id=<%= p.getId() %>"
                                                                                    class="btn btn-danger btn-sm"
                                                                                    onclick="return confirm('Seguro?');">Eliminar</a>
                                                                                <% } else { %>
                                                                                    <% if (p.getStock()> 0) { %>
                                                                                        <form
                                                                                            action="${pageContext.request.contextPath}/panel/CarritoServlet?accion=agregar"
                                                                                            method="GET"
                                                                                            style="display: inline;">
                                                                                            <input type="hidden"
                                                                                                name="accion"
                                                                                                value="agregar">
                                                                                            <input type="hidden"
                                                                                                name="id"
                                                                                                value="<%= p.getId() %>">
                                                                                            <input type="hidden"
                                                                                                name="cantidad"
                                                                                                value="1">
                                                                                            <button type="submit"
                                                                                                class="btn btn-success btn-sm">Agregar
                                                                                                al Carrito</button>
                                                                                        </form>
                                                                                        <% } else { %>
                                                                                            <span
                                                                                                class="badge badge-danger">Agotado</span>
                                                                                            <% } %>
                                                                                                <% } %>
                                                                        </div>
                                                        </div>
                                                        <% } } else { %>
                                                            <div
                                                                style="grid-column: 1/-1; text-align: center; padding: 30px; color: var(--color-text-light);">
                                                                No hay productos disponibles.
                                                            </div>
                                                            <% } %>
                                            </div>
                                    </div>
                        </div>

                        <jsp:include page="/WEB-INF/fragmentos/pie_pagina.jsp" />