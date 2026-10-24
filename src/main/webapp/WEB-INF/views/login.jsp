<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%><%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!doctype html><html lang="es"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Iniciar sesión · Colegio</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css"></head><body><main class="login"><h1>Iniciar sesión</h1><p>Sistema Colegio · ISAM</p>
<c:if test="${not empty error}"><p class="error" role="alert"><c:out value="${error}"/></p></c:if>
<form action="${pageContext.request.contextPath}/login" method="post"><input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
<label>Usuario<input name="username" maxlength="50" autocomplete="username" value="<c:out value='${param.username}'/>" required></label>
<label>Contraseña<input type="password" name="password" maxlength="72" autocomplete="current-password" required></label><button type="submit">Ingresar</button></form></main></body></html>
