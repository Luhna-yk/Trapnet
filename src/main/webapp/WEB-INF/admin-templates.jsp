<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>TrapNet - Admin: Templates</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
  <%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  <%@ include file="/WEB-INF/admin-nav.jspf" %>
  <h1>Decoy templates</h1>
  <c:if test="${not empty flash}"><p class="flash"><c:out value="${flash}"/></p></c:if>

  <div class="box">
    <h3>Add template</h3>
    <form method="post" action="${pageContext.request.contextPath}/admin/templates">
      <input type="hidden" name="csrf" value="${sessionScope.csrf}">
      <input type="hidden" name="action" value="create">
      <input type="text" name="name" placeholder="Template name" maxlength="60" required>
      <textarea name="html" rows="4" placeholder="HTML shown on the decoy page" required></textarea>
      <button class="go" type="submit">Add template</button>
    </form>
  </div>

  <c:forEach var="t" items="${templates}">
    <div class="box">
      <form method="post" action="${pageContext.request.contextPath}/admin/templates">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="${t.id}">
        <input type="text" name="name" value="<c:out value='${t.name}'/>" maxlength="60" required>
        <textarea name="html" rows="4" required><c:out value="${t.htmlBody}"/></textarea>
        <button class="go" type="submit">Save</button>
      </form>
      <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/templates"
            onsubmit="return confirm('Delete this template?');">
        <input type="hidden" name="csrf" value="${sessionScope.csrf}">
        <input type="hidden" name="action" value="delete">
        <input type="hidden" name="id" value="${t.id}">
        <button class="del" type="submit">Delete</button>
      </form>
    </div>
  </c:forEach>
  </main>
</body>
</html>