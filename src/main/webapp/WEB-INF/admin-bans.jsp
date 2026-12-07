<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>TrapNet - Admin: Banned IPs</title>
  <meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
  <%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  <%@ include file="/WEB-INF/admin-nav.jspf" %>
  <h1>Banned IPs</h1>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>

  <form method="post" action="${pageContext.request.contextPath}/admin/bans">
    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
    <input type="hidden" name="action" value="add">
    <input type="text" name="ip" placeholder="IP address" required>
    <input type="text" name="reason" placeholder="Reason" maxlength="100">
    <button class="go" type="submit">Ban IP</button>
  </form>

  <table>
    <tr><th>IP</th><th>Reason</th><th>Banned at</th><th></th></tr>
    <c:forEach var="b" items="${bans}">
      <tr>
        <td><c:out value="${b[0]}"/></td>
        <td><c:out value="${b[1]}"/></td>
        <td><c:out value="${b[2]}"/></td>
        <td>
         
          <form class="inline" method="post" action="${pageContext.request.contextPath}/admin/bans">
         <input type="hidden" name="csrf" value="${sessionScope.csrf}">
            <input type="hidden" name="action" value="remove">
            <input type="hidden" name="ip" value="<c:out value='${b[0]}'/>">
            <button class="del" type="submit">Unban</button>
          </form>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty bans}"><tr><td colspan="4">No banned IPs.</td></tr></c:if>
  </table>
  </main>
</body>
</html>