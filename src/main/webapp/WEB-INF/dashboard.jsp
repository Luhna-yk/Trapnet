<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <meta http-equiv="refresh" content="15">
  <title>TrapNet - Dashboard</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.min.js"></script>
</head>
<body class="${cookie.theme.value == 'light' ? 'light' : ''}">
<%@ include file="/WEB-INF/header.jspf" %>
<main class="container">
  <h1>Dashboard</h1>
  <p class="muted">Live view of everything your decoys have caught. Refreshes every 15 seconds.</p>
  <c:if test="${not empty error}"><p class="err"><c:out value="${error}"/></p></c:if>

  <div class="cards">
    <div class="card"><div>Total hits</div><div class="big"><c:out value="${totalHits}"/></div></div>
    <c:forEach var="e" items="${byType}">
      <div class="card"><div><c:out value="${e.key}"/></div><div class="big"><c:out value="${e.value}"/></div></div>
    </c:forEach>
  </div>

  <div class="charts">
    <div class="chartbox"><h3>Attacks by type</h3><canvas id="typeChart"></canvas></div>
    <div class="chartbox"><h3>Hits per day (last 7 days)</h3><canvas id="dayChart"></canvas></div>
    <div class="chartbox">
      <h3>Top attacker IPs</h3>
      <table>
        <tr><th>IP</th><th>Hits</th></tr>
        <c:forEach var="r" items="${topIps}">
          <tr><td><c:out value="${r[0]}"/></td><td><c:out value="${r[1]}"/></td></tr>
        </c:forEach>
        <c:if test="${empty topIps}"><tr><td colspan="2" class="empty">No hits yet.</td></tr></c:if>
      </table>
    </div>
  </div>

  <h2>Latest hits</h2>
  <div class="filters">
    <span class="muted">Filter:</span>
    <a class="${empty selectedType ? 'active' : ''}" href="${pageContext.request.contextPath}/app/dashboard">All</a>
    <c:forEach var="t" items="${types}">
      <a class="${selectedType == t ? 'active' : ''}"
         href="${pageContext.request.contextPath}/app/dashboard?type=${t}"><c:out value="${t}"/></a>
    </c:forEach>
  </div>
  <table>
    <tr><th>Time</th><th>Decoy</th><th>IP</th><th>Method</th><th>Payload</th><th>Type</th><th>Severity</th></tr>
    <c:forEach var="h" items="${recent}">
      <tr>
        <td><fmt:formatDate value="${h.hitTime}" pattern="dd MMM HH:mm:ss"/></td>
        <td><c:out value="${h.decoyLabel}"/></td>
        <td><c:out value="${h.ip}"/></td>
        <td><c:out value="${h.method}"/></td>
        <td class="payload"><c:out value="${h.payload}"/></td>
        <td><c:out value="${h.attackType}"/></td>
        <td><span class="badge ${h.severity}"><c:out value="${h.severity}"/></span></td>
      </tr>
    </c:forEach>
    <c:if test="${empty recent}"><tr><td colspan="7" class="empty">No hits to show.</td></tr></c:if>
  </table>
</main>

<script>
  Chart.defaults.color = '#93a1b8';
  Chart.defaults.borderColor = 'rgba(148,163,184,.2)';
  new Chart(document.getElementById('typeChart'), {
    type: 'doughnut',
    data: {
      labels: [<c:forEach var="e" items="${byType}" varStatus="s">'<c:out value="${e.key}"/>'<c:if test="${!s.last}">,</c:if></c:forEach>],
      datasets: [{ data: [<c:forEach var="e" items="${byType}" varStatus="s"><c:out value="${e.value}"/><c:if test="${!s.last}">,</c:if></c:forEach>],
                   backgroundColor: ['#ef4444','#f59e0b','#38bdf8','#a78bfa','#64748b'], borderWidth: 0 }]
    },
    options: { plugins: { legend: { position: 'bottom' } } }
  });
  new Chart(document.getElementById('dayChart'), {
    type: 'bar',
    data: {
      labels: [<c:forEach var="e" items="${perDay}" varStatus="s">'<c:out value="${e.key}"/>'<c:if test="${!s.last}">,</c:if></c:forEach>],
      datasets: [{ label: 'Hits', backgroundColor: '#3b82f6', borderRadius: 6,
                   data: [<c:forEach var="e" items="${perDay}" varStatus="s"><c:out value="${e.value}"/><c:if test="${!s.last}">,</c:if></c:forEach>] }]
    },
    options: { plugins: { legend: { display: false } } }
  });
</script>
</body>
</html>