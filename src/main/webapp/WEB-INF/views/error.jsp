<%@page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true"%><%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<!doctype html><html lang="es"><head><meta charset="UTF-8"><title>Operación no completada</title><link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/styles.css"></head><body><main><h1>Operación no completada</h1>
<p>Código: <c:out value="${requestScope['javax.servlet.error.status_code']}"/></p><c:choose>
<c:when test="${requestScope['javax.servlet.error.status_code']==409}"><p>El registro está duplicado o tiene datos relacionados. No se ha eliminado información. Revise matrículas y cursos asociados.</p></c:when>
<c:when test="${requestScope['javax.servlet.error.status_code']==403}"><p>Permiso insuficiente o formulario vencido. Vuelva a abrir el formulario.</p></c:when>
<c:when test="${requestScope['javax.servlet.error.status_code']==429}"><p>Demasiados intentos. Espere cinco minutos antes de volver a intentar.</p></c:when>
<c:otherwise><p>Revise la solicitud. Si el problema persiste, comunique la referencia al administrador.</p></c:otherwise></c:choose>
<p>Referencia: <c:out value="${errorRef}"/></p><a href="${pageContext.request.contextPath}/">Volver al inicio</a></main></body></html>
