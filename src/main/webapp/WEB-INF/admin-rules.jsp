<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>TrapNet - Admin: Rules</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
  <%@ include file="/WEB-INF/admin-nav.jspf" %>
  <%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  <h1>Detection rules</h1>
  <c:if test="${not empty flash}"><p class="flash"><c:out value="${flash}"/></p></c:if>

  <form method="post" action="${pageContext.request.contextPath}/admin/rules">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="action" value="create">
    <input type="text" name="name" placeholder="Rule name" maxlength="50" required>
    <input type="text" name="pattern" placeholder="Regex e.g. (?i)etc/passwd" maxlength="255" required size="30">
    <select name="target"><c:forEach var="t" items="${targets}"><option><c:out value="${t}"/></option></c:forEach></select>
    <select name="attackType"><c:forEach var="t" items="${types}"><option><c:out value="${t}"/></option></c:forEach></select>
    <select name="severity"><c:forEach var="s" items="${severities}"><option><c:out value="${s}"/></option></c:forEach></select>
    <button class="go" type="submit">Add rule</button>
  </form>

  <table>
    <tr><th>Name</th><th>Pattern</th><th>Target</th><th>Type</th><th>Severity</th><th>Status</th><th></th></tr>
    <c:forEach var="r" items="${rules}">
      <tr>
        <td><c:out value="${r.name}"/></td>
        <td><c:out value="${r.pattern}"/></td>
        <td><c:out value="${r.target}"/></td>
        <td><c:out value="${r.attackType}"/></td>
        <td><c:out value="${r.severity}"/></td>
        <td class="${r.enabled ? 'on' : 'off'}">${r.enabled ? 'Enabled' : 'Disabled'}</td>
        <td>
          <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/rules">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="toggle">
            <input type="hidden" name="id" value="${r.id}">
            <button class="warn" type="submit">${r.enabled ? 'Disable' : 'Enable'}</button>
          </form>
          <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/rules"
                onsubmit="return confirm('Delete this rule?');">
            <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="delete">
            <input type="hidden" name="id" value="${r.id}">
            <button class="del" type="submit">Delete</button>
          </form>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty rules}"><tr><td colspan="7">No custom rules yet.</td></tr></c:if>
  </table>
  </main>
</body>
</html>