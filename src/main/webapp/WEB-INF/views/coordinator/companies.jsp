<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fn"
uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Companies - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/coordinator.css?v=2" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/coordinator/dashboard">&larr; Back to Dashboard</a>

      <div class="mr-title">
        <h2>Companies</h2>
        <a class="mr-btn" href="${pageContext.request.contextPath}/coordinator/companies?action=new">+ Add Company</a>
      </div>
      <p class="mr-sub">Companies that offer internship vacancies. A company can only be deleted when it has no vacancies.</p>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>
      <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}" /></div></c:if>

      <div class="mr-card">
        <form class="cr-toolbar" method="get" action="${pageContext.request.contextPath}/coordinator/companies">
          <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Search by company name or industry" />
          <button type="submit" class="mr-btn">Search</button>
          <c:if test="${not empty q}">
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/companies">Clear</a>
          </c:if>
        </form>

        <c:choose>
          <c:when test="${empty companies}">
            <div class="cr-empty">
              <div class="big">&#127970;</div>
              <c:choose>
                <c:when test="${not empty q}">No companies match "<c:out value='${q}'/>".</c:when>
                <c:otherwise>No companies yet. Click <b>+ Add Company</b> to add the first one.</c:otherwise>
              </c:choose>
            </div>
          </c:when>
          <c:otherwise>
            <p class="cr-count">${fn:length(companies)} company(ies)</p>
            <table class="cr-table">
              <thead>
                <tr><th>Company</th><th>Contact</th><th>Vacancies</th><th style="width:190px"></th></tr>
              </thead>
              <tbody>
                <c:forEach var="co" items="${companies}">
                  <tr>
                    <td>
                      <div class="cr-name"><c:out value="${co.companyName}" /></div>
                      <div class="cr-sub"><c:out value="${empty co.industry ? 'Industry not set' : co.industry}" /></div>
                      <c:if test="${not empty co.address}"><div class="cr-sub"><c:out value="${co.address}" /></div></c:if>
                    </td>
                    <td class="cr-sub">
                      <c:if test="${not empty co.contactNumber}"><div><c:out value="${co.contactNumber}" /></div></c:if>
                      <c:if test="${not empty co.email}"><div><c:out value="${co.email}" /></div></c:if>
                      <c:if test="${not empty co.website}">
                        <div><a href="<c:out value='${co.website}'/>" target="_blank" rel="noopener">Website</a></div>
                      </c:if>
                    </td>
                    <td><span class="cr-score ${co.vacancyCount > 0 ? 'good' : 'none'}">${co.vacancyCount}</span></td>
                    <td class="cr-actions">
                      <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/companies?action=edit&id=${co.companyId}">Edit</a>
                      <form method="post" action="${pageContext.request.contextPath}/coordinator/companies"
                            onsubmit="return confirm('Delete this company? This cannot be undone.');">
                        <input type="hidden" name="action" value="delete" />
                        <input type="hidden" name="id" value="${co.companyId}" />
                        <button type="submit" class="mr-btn danger"
                                ${co.vacancyCount > 0 ? 'disabled title="Delete its vacancies first"' : ''}>Delete</button>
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
