<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>TrapNet - My Decoys</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
  <%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  
  <h1>My Decoys</h1>
  <c:if test="${not empty error}"><p class="off"><c:out value="${error}"/></p></c:if>

  <form method="post" action="${pageContext.request.contextPath}/app/decoys">
  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="action" value="create">
    <input type="text" name="label" placeholder="Label (e.g. Fake admin on blog)" maxlength="80" required>
    <select name="templateId">
      <c:forEach var="t" items="${templates}">
        <option value="${t.id}"><c:out value="${t.name}"/></option>
      </c:forEach>
    </select>
    <button class="go" type="submit">Create decoy</button>
  </form>

  <table>
    <tr><th>Label</th><th>Template</th><th>Link</th><th>Status</th><th>Actions</th></tr>
    <c:forEach var="d" items="${decoys}">
      <tr>
        <td><c:out value="${d.label}"/></td>
        <td><c:out value="${d.templateName}"/></td>
        <td><c:out value="${baseUrl}/d/${d.slug}"/></td>
        <td class="${d.active ? 'on' : 'off'}">${d.active ? 'Active' : 'Disabled'}</td>
        <td>
          <form class="inline" method="post" action="${pageContext.request.contextPath}/app/decoys">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="toggle">
            <input type="hidden" name="id" value="${d.id}">
            <button class="warn" type="submit">${d.active ? 'Disable' : 'Enable'}</button>
          </form>
          <form class="inline" method="post" action="${pageContext.request.contextPath}/app/decoys"
                onsubmit="return confirm('Delete this decoy and its logs?');">
           <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${d.id}">
            <button class="del" type="submit">Delete</button>
          </form>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty decoys}"><tr><td colspan="5">No decoys yet. Create one above.</td></tr></c:if>
  </table>
  </main>
</body>
</html>