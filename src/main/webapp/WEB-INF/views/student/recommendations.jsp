<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Recommended Vacancies - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/vacancies.css?v=2" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      
      <div class="vc-banner ready">
        <div class="grow">Matched against your resume: <b><c:out value="${resumeFileName}" /></b>.
          Update your resume to change your recommendations.</div>
        <a class="mr-btn ghost" href="${pageContext.request.contextPath}/student/resume">My Resume</a>
        <a class="mr-btn ghost" href="${pageContext.request.contextPath}/student/vacancies">Browse All Vacancies</a>
      </div>

      <c:choose>
        <c:when test="${empty recommendations}">
          <div class="mr-card" style="text-align:center">
            <h3>No matching vacancies yet</h3>
            <p class="mr-sub">None of the ${totalOpen} open vacancies match your resume right now. Try adding more
              skills to your resume, or browse all vacancies.</p>
          </div>
        </c:when>
        <c:otherwise>
          <p class="mr-sub">${fn:length(recommendations)} of ${totalOpen} open vacancies match your resume, best match first.</p>
          <div class="vc-grid">
            <c:forEach var="r" items="${recommendations}" varStatus="st">
              <c:set var="v" value="${r.vacancy}" />
              <a class="vc-card rc-card" href="${pageContext.request.contextPath}/student/vacancies/view?id=${v.vacancyId}">
                <div class="rc-top">
                  <span class="rc-rank">#${st.count}</span>
                  <span class="rc-badge ${r.levelClass}">${r.matchPercent}% &middot; ${r.matchLevel}</span>
                </div>
                                <div class="rc-bar"><span class="${r.levelClass}" data-w="${r.matchPercent}"></span></div>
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
                <c:if test="${not empty v.skillList}">
                  <div class="rc-label">Skills (<b>${fn:length(r.matchedSkills)}</b> of ${fn:length(v.skillList)} on your resume)</div>
                  <div class="vc-tags">
                    <c:forEach var="s" items="${v.skillList}">
                      <c:set var="hit" value="false" />
                      <c:forEach var="m" items="${r.matchedSkills}">
                        <c:if test="${fn:toLowerCase(m) == fn:toLowerCase(fn:trim(s))}"><c:set var="hit" value="true" /></c:if>
                      </c:forEach>
                      <span class="mr-chip ${hit ? 'rc-hit' : 'rc-miss'}">${hit ? '&#10003; ' : ''}<c:out value="${fn:trim(s)}" /></span>
                    </c:forEach>
                  </div>
                </c:if>
                <div class="vc-foot">
                  <span>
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
          <c:if test="${noMatchCount > 0}">
            <p class="mr-sub" style="margin-top:16px">${noMatchCount} other open vacancies have nothing in common with your
              resume, so they are not shown. You can still see them in
              <a href="${pageContext.request.contextPath}/student/vacancies">Browse All Vacancies</a>.</p>
          </c:if>
        </c:otherwise>
      </c:choose>
    </div>
        <script>
      document.querySelectorAll('.rc-bar span').forEach(function (s) { s.style.width = s.dataset.w + '%'; });
    </script>
  </body>
</html>