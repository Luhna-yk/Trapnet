<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>TrapNet - Error</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body class="center ${cookie.theme.value == 'light' ? 'light' : ''}">
  <div class="errcode"><c:out value="${pageContext.errorData.statusCode}"/></div>
  <h2>Something went wrong</h2>
  <p class="muted">The page does not exist, or you are not allowed to see it.</p>
  <p><a href="${pageContext.request.contextPath}/login">Back to login</a></p>
</body>
</html>