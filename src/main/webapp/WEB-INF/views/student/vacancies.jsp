<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Browse Vacancies - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/vacancies.css?v=1" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
            <h2>Welcome, <c:out value="${sessionScope.user.fullName}" /></h2>
      <p class="mr-sub">Browse internship vacancies below.</p>
      
      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>

      <c:choose>
        <c:when test="${resumeConfirmed}">
          <div class="vc-banner ready">
            <div class="grow"><b>Your resume is confirmed.</b> See the vacancies that match your skills best.</div>
            <a class="mr-btn" href="${pageContext.request.contextPath}/student/recommendations">View Recommended Vacancies</a>
          </div>
        </c:when>
        <c:otherwise>
          <div class="vc-banner locked">
            <div class="grow"><b>Want personalised recommendations?</b> Upload and confirm your resume to see the vacancies that match your skills.</div>
            <a class="mr-btn" href="${pageContext.request.contextPath}/student/resume">Go to My Resume</a>
          </div>
        </c:otherwise>
      </c:choose>

      <div class="mr-card">
        <form method="get" action="${pageContext.request.contextPath}/student/vacancies" class="vc-toolbar">
          <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Search job title, company or skill (for example: Java)" />
          <select name="location">
            <option value="">All locations</option>
            <c:forEach var="loc" items="${locations}">
              <option value="<c:out value='${loc}'/>" ${loc == location ? 'selected' : ''}><c:out value="${loc}" /></option>
            </c:forEach>
          </select>
          <button type="submit" class="mr-btn">Search</button>
          <c:if test="${filtered}">
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/student/vacancies">Clear</a>
          </c:if>
        </form>
      </div>

      <p class="mr-sub">
        <c:choose>
          <c:when test="${filtered}">${fn:length(vacancies)} of ${totalOpen} open vacancies match your search.</c:when>
          <c:otherwise>${totalOpen} open vacancies.</c:otherwise>
        </c:choose>
      </p>

      <c:choose>
        <c:when test="${empty vacancies}">
          <div class="mr-card" style="text-align:center">
            <h3>No vacancies found</h3>
            <p class="mr-sub">
              <c:choose>
                <c:when test="${filtered}">Try another keyword or choose All locations.</c:when>
                <c:otherwise>There are no open vacancies right now. Please check again later.</c:otherwise>
              </c:choose>
            </p>
          </div>
        </c:when>
        <c:otherwise>
          <div class="vc-grid">
            <c:forEach var="v" items="${vacancies}">
              <a class="vc-card" href="${pageContext.request.contextPath}/student/vacancies/view?id=${v.vacancyId}">
                <div class="vc-company">
                  <div class="vc-logo">${fn:toUpperCase(fn:substring(v.companyName, 0, 1))}</div>
                  <div class="vc-company-name"><c:out value="${v.companyName}" /></div>
                </div>
                <h3 class="vc-title"><c:out value="${v.jobTitle}" /></h3>
                <div class="vc-meta">
                  <c:if test="${not empty v.location}"><span>&#128205; <c:out value="${v.location}" /></span></c:if>
                  <c:if test="${not empty v.duration}"><span>&#9201; <c:out value="${v.duration}" /></span></c:if>
                  <c:if test="${not empty v.allowance}"><span>&#128176; <c:out value="${v.allowance}" /></span></c:if>
                </div>
                <p class="vc-desc"><c:out value="${v.jobDescription}" /></p>
                <c:if test="${not empty v.skillList}">
                  <div class="vc-tags">
                    <c:forEach var="s" items="${v.skillList}" end="4"><span class="mr-chip"><c:out value="${s}" /></span></c:forEach>
                    <c:if test="${fn:length(v.skillList) > 5}"><span class="mr-chip">+${fn:length(v.skillList) - 5}</span></c:if>
                  </div>
                </c:if>
                <div class="vc-foot">
                  <span class="vc-deadline">
                    <c:choose>
                      <c:when test="${not empty v.deadline}">Apply by ${v.deadline}</c:when>
                      <c:otherwise>No deadline</c:otherwise>
                    </c:choose>
                  </span>
                  <span class="vc-view">View details &rarr;</span>
                </div>
              </a>
            </c:forEach>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </body>
</html>