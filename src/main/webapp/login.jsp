<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>TrapNet - Login</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth ${cookie.theme.value == 'light' ? 'light' : ''}">
  <div class="card">
    <div class="brand">TrapNet</div>
    <h2>Welcome back</h2>
    <p class="muted">Log in to manage your decoys.</p>

    <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
    <c:if test="${param.expired == '1'}"><p class="err">Please log in first.</p></c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
      <label for="username">Username</label>
      <input id="username" type="text" name="username" value="<c:out value='${username}'/>" required>
      <label for="password">Password</label>
      <input id="password" type="password" name="password" required>
      <button type="submit">Log in</button>
    </form>
    <p class="foot">No account? <a href="${pageContext.request.contextPath}/register">Register</a></p>
  </div>
</body>
</html>