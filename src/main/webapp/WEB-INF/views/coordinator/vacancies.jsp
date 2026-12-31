<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fmt"
uri="http://java.sun.com/jsp/jstl/fmt" %> <%@ taglib prefix="fn"
uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Internship Vacancies - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/coordinator.css?v=3" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/coordinator/dashboard">&larr; Back to Dashboard</a>

      <div class="mr-title">
        <h2>Internship Vacancies</h2>
        <c:if test="${not empty companies}">
          <a class="mr-btn" href="${pageContext.request.contextPath}/coordinator/vacancies?action=new">+ Add Vacancy</a>
        </c:if>
      </div>
      <p class="mr-sub">Students see open vacancies until their deadline. Students apply through the external
        application link, then record the application in the system.</p>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>
      <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}" /></div></c:if>

      <c:if test="${empty companies}">
        <div class="alert alert-error">Add a company first in
          <a href="${pageContext.request.contextPath}/coordinator/companies">Companies</a> before adding vacancies.</div>
      </c:if>

      <div class="mr-card">
        <form class="cr-toolbar" method="get" action="${pageContext.request.contextPath}/coordinator/vacancies">
          <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Search by job title, company, location or skill" />
          <select name="companyId">
            <option value="0">All companies</option>
            <c:forEach var="co" items="${companies}">
              <option value="${co.companyId}" ${co.companyId == companyId ? 'selected' : ''}><c:out value="${co.companyName}" /></option>
            </c:forEach>
          </select>
          <select name="status">
            <option value="" ${empty status ? 'selected' : ''}>All statuses</option>
            <option value="OPEN" ${status == 'OPEN' ? 'selected' : ''}>Open</option>
            <option value="CLOSED" ${status == 'CLOSED' ? 'selected' : ''}>Closed</option>
          </select>
          <button type="submit" class="mr-btn">Search</button>
          <c:if test="${not empty q or companyId > 0 or not empty status}">
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/vacancies">Clear</a>
          </c:if>
        </form>

        <c:choose>
          <c:when test="${empty vacancies}">
            <div class="cr-empty">
              <div class="big">&#128188;</div>
              <c:choose>
                <c:when test="${not empty q or companyId > 0 or not empty status}">No vacancies match your search.</c:when>
                <c:otherwise>No vacancies yet. Click <b>+ Add Vacancy</b> to add the first one.</c:otherwise>
              </c:choose>
            </div>
          </c:when>
          <c:otherwise>
            <p class="cr-count">${fn:length(vacancies)} vacancy(ies)</p>
            <table class="cr-table">
              <thead>
                <tr><th>Position</th><th>Location &amp; duration</th><th>Deadline</th><th>Status</th><th style="width:190px"></th></tr>
              </thead>
              <tbody>
                <c:forEach var="v" items="${vacancies}">
                  <tr>
                    <td>
                      <div class="cr-name"><c:out value="${v.jobTitle}" /></div>
                      <div class="cr-sub"><c:out value="${v.companyName}" /></div>
                      <c:if test="${not empty v.skillList}">
                        <div class="cr-tags">
                          <c:forEach var="s" items="${v.skillList}" end="3"><span class="mr-chip grey"><c:out value="${s}" /></span></c:forEach>
                          <c:if test="${fn:length(v.skillList) > 4}"><span class="cr-sub">+${fn:length(v.skillList) - 4}</span></c:if>
                        </div>
                      </c:if>
                    </td>
                    <td class="cr-sub">
                      <div><c:out value="${empty v.location ? '-' : v.location}" /></div>
                      <div><c:out value="${v.duration}" /></div>
                      <c:if test="${not empty v.allowance}"><div>Allowance: <c:out value="${v.allowance}" /></div></c:if>
                    </td>
                    <td class="cr-sub">
                      <c:choose>
                        <c:when test="${empty v.deadline}">No deadline</c:when>
                        <c:otherwise><fmt:formatDate value="${v.deadline}" pattern="d MMM yyyy" /></c:otherwise>
                      </c:choose>
                    </td>
                    <td>
                      <c:choose>
                        <c:when test="${v.status == 'CLOSED'}"><span class="cr-score none">Closed</span></c:when>
                        <c:when test="${v.expired}"><span class="cr-score fair">Expired</span></c:when>
                        <c:otherwise><span class="cr-score excellent">Open</span></c:otherwise>
                      </c:choose>
                    </td>
                    <td class="cr-actions">
                      <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/vacancies?action=edit&id=${v.vacancyId}">Edit</a>
                      <form method="post" action="${pageContext.request.contextPath}/coordinator/vacancies"
                            onsubmit="return confirm('Delete this vacancy? This cannot be undone.');">
                        <input type="hidden" name="action" value="delete" />
                        <input type="hidden" name="id" value="${v.vacancyId}" />
                        <button type="submit" class="mr-btn danger">Delete</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
  </body>
</html>
