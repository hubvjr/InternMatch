<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fmt"
uri="http://java.sun.com/jsp/jstl/fmt" %> <%@ taglib prefix="fn"
uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Student Resumes - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/coordinator.css?v=1" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/coordinator/dashboard">&larr; Back to Dashboard</a>

      <div class="mr-title">
        <h2>Student Resumes</h2>
        <span class="cr-readonly">&#128065; Read-only</span>
      </div>
      <p class="mr-sub">Students who have confirmed their resume. Open a resume to see its quality score,
        strengths, suggestions and the skills found.</p>

      <div class="mr-card">
        <form class="cr-toolbar" method="get" action="${pageContext.request.contextPath}/coordinator/resumes">
          <input type="text" name="q" value="<c:out value='${q}'/>" placeholder="Search by name, matric number or skill" />
          <select name="sort">
            <option value="score" ${sort == 'score' ? 'selected' : ''}>Highest score first</option>
            <option value="name"  ${sort == 'name'  ? 'selected' : ''}>Name (A to Z)</option>
            <option value="date"  ${sort == 'date'  ? 'selected' : ''}>Recently confirmed</option>
          </select>
          <button type="submit" class="mr-btn">Search</button>
          <c:if test="${not empty q}">
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/resumes">Clear</a>
          </c:if>
        </form>

        <c:choose>
          <c:when test="${empty students}">
            <div class="cr-empty">
              <div class="big">&#128203;</div>
              <c:choose>
                <c:when test="${not empty q}">No confirmed resumes match "<c:out value='${q}'/>".</c:when>
                <c:otherwise>No student has confirmed a resume yet.</c:otherwise>
              </c:choose>
            </div>
          </c:when>
          <c:otherwise>
            <p class="cr-count">${fn:length(students)} student(s) with a confirmed resume</p>
            <table class="cr-table">
              <thead>
                <tr><th>Student</th><th>Programme</th><th>Score</th><th>Top skills</th><th>Confirmed</th><th></th></tr>
              </thead>
              <tbody>
                <c:forEach var="s" items="${students}">
                  <c:choose>
                    <c:when test="${empty s.qualityScore}"><c:set var="lvl" value="none" /></c:when>
                    <c:when test="${s.qualityScore >= 80}"><c:set var="lvl" value="excellent" /></c:when>
                    <c:when test="${s.qualityScore >= 65}"><c:set var="lvl" value="good" /></c:when>
                    <c:when test="${s.qualityScore >= 50}"><c:set var="lvl" value="fair" /></c:when>
                    <c:otherwise><c:set var="lvl" value="low" /></c:otherwise>
                  </c:choose>
                  <tr>
                    <td>
                      <div class="cr-name"><c:out value="${s.fullName}" /></div>
                      <div class="cr-sub"><c:out value="${empty s.matricNo ? '-' : s.matricNo}" /></div>
                    </td>
                    <td class="cr-sub"><c:out value="${empty s.programme ? '-' : s.programme}" /></td>
                    <td><span class="cr-score ${lvl}">${empty s.qualityScore ? 'N/A' : s.qualityScore}</span></td>
                    <td class="cr-skills"><c:out value="${s.topSkills}" /></td>
                    <td class="cr-sub"><fmt:formatDate value="${s.confirmedDate}" pattern="d MMM yyyy" /></td>
                    <td><a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/resumes/view?id=${s.studentId}">View</a></td>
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
