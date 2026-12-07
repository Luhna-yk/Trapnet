<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>TrapNet - Register</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="auth ${cookie.theme.value == 'light' ? 'light' : ''}">
  <div class="card">
    <div class="brand">TrapNet</div>
    <h2>Create your account</h2>
    <p class="muted">Start catching attackers with decoy pages.</p>

    <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>
    <c:if test="${param.success == '1'}">
      <p class="ok">Registered successfully! <a href="${pageContext.request.contextPath}/login">Log in</a></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/register">
      <label for="username">Username</label>
      <input id="username" type="text" name="username" value="<c:out value='${username}'/>" required>
      <label for="email">Email</label>
      <input id="email" type="email" name="email" value="<c:out value='${email}'/>" required>
      <label for="password">Password</label>
      <input id="password" type="password" name="password" required>
      <button type="submit">Register</button>
    </form>
    <p class="foot">Already registered? <a href="${pageContext.request.contextPath}/login">Log in</a></p>
  </div>
</body>
</html>