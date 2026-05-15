<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<jsp:include page="/WEB-INF/fragmentos/encabezado.jsp" />

<div class="login-page">
    <div class="login-card animate-in">
        <div class="logo-text">MASCOTAPP</div>
        <p class="logo-subtitle">Tu mejor amigo merece lo mejor</p>

        <% if (request.getParameter("mensaje") != null) { %>
            <div class="alert alert-success"><%= request.getParameter("mensaje") %></div>
        <% } %>
        <% if (request.getParameter("error") != null) { %>
            <div class="alert alert-error"><%= request.getParameter("error") %></div>
        <% } %>

        <form action="${pageContext.request.contextPath}/LoginServlet" method="POST">
            <div class="form-group">
                <label>Usuario</label>
                <input type="text" name="usuario" placeholder="Ingresa tu usuario" required>
            </div>
            <div class="form-group">
                <label>Contrasena</label>
                <input type="password" name="contrasena" placeholder="Ingresa tu contrasena" required>
            </div>
            <button type="submit" class="btn btn-primary">Iniciar Sesion</button>
        </form>

        <a href="${pageContext.request.contextPath}/registro.jsp" class="login-link">No tienes cuenta? Registrate aqui</a>
    </div>
</div>

</body>
</html>
