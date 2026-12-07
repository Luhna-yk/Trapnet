<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>TrapNet - Admin: Users</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
  <%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  <%@ include file="/WEB-INF/admin-nav.jspf" %>
  <h1>User management</h1>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>

  <table>
    <tr><th>ID</th><th>Username</th><th>Email</th><th>Role</th><th>Failed</th><th>Locked until</th><th>Actions</th></tr>
    <c:forEach var="u" items="${users}">
      <tr>
        <td><c:out value="${u.id}"/></td>
        <td><c:out value="${u.username}"/></td>
        <td><c:out value="${u.email}"/></td>
        <td><c:out value="${u.role}"/></td>
        <td><c:out value="${u.failedAttempts}"/></td>
        <td><fmt:formatDate value="${u.lockedUntil}" pattern="dd MMM HH:mm"/></td>
        <td>
          <c:if test="${u.id != sessionScope.user.id}">
            <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users">
              <input type="hidden" name="csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="action" value="role">
              <input type="hidden" name="id" value="${u.id}">
              <input type="hidden" name="role" value="${u.role == 'ADMIN' ? 'USER' : 'ADMIN'}">
              <button class="warn" type="submit">Make ${u.role == 'ADMIN' ? 'USER' : 'ADMIN'}</button>
            </form>
            <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users"
                  onsubmit="return confirm('Delete this user and all their decoys?');">
              <input type="hidden" name="csrf" value="${sessionScope.csrf}">
              <input type="hidden" name="action" value="delete">
              <input type="hidden" name="id" value="${u.id}">
              <button class="del" type="submit">Delete</button>
            </form>
          </c:if>
          <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/users">
          <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="unlock">
            <input type="hidden" name="id" value="${u.id}">
            <button class="ok" type="submit">Unlock</button>
          </form>
        </td>
      </tr>
    </c:forEach>
  </table>

  <h2>Recent admin activity</h2>
  <table>
    <tr><th>Time</th><th>Admin</th><th>Action</th></tr>
    <c:forEach var="a" items="${audit}">
      <tr><td><c:out value="${a[0]}"/></td><td><c:out value="${a[1]}"/></td><td><c:out value="${a[2]}"/></td></tr>
    </c:forEach>
    <c:if test="${empty audit}"><tr><td colspan="3">Nothing yet.</td></tr></c:if>
  </table>
  </main>
</body>
</html>