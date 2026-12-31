<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title><c:out value="${vacancy.jobTitle}" /> - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/vacancies.css?v=1" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/student/vacancies">&larr; Back to Vacancies</a>

      <div class="mr-card">
        <div class="vd-head">
          <div class="vc-logo">${fn:toUpperCase(fn:substring(vacancy.companyName, 0, 1))}</div>
          <div>
            <h2><c:out value="${vacancy.jobTitle}" /></h2>
            <div class="vc-company-name"><c:out value="${vacancy.companyName}" /></div>
          </div>
        </div>
        <div class="vd-facts">
          <div><span>Location</span><b><c:out value="${empty vacancy.location ? '-' : vacancy.location}" /></b></div>
          <div><span>Duration</span><b><c:out value="${empty vacancy.duration ? '-' : vacancy.duration}" /></b></div>
          <div><span>Monthly allowance</span><b><c:out value="${empty vacancy.allowance ? '-' : vacancy.allowance}" /></b></div>
          <div><span>Apply by</span><b>${empty vacancy.deadline ? 'No deadline' : vacancy.deadline}</b></div>
        </div>
      </div>

      <div class="mr-card">
        <h3>Job description</h3>
        <p class="vd-text"><c:out value="${vacancy.jobDescription}" /></p>
      </div>

      <c:if test="${not empty vacancy.skillList}">
        <div class="mr-card">
          <h3>Required skills</h3>
          <div class="vc-tags">
            <c:forEach var="s" items="${vacancy.skillList}"><span class="mr-chip"><c:out value="${s}" /></span></c:forEach>
          </div>
        </div>
      </c:if>

      <c:if test="${not empty vacancy.qualifications}">
        <div class="mr-card">
          <h3>Qualifications</h3>
          <p class="vd-text"><c:out value="${vacancy.qualifications}" /></p>
        </div>
      </c:if>

      <div class="mr-card">
        <h3>How to apply</h3>
        <ol class="vd-steps">
          <li>Click <b>Apply on Company Website</b> below. The company's page opens in a new tab.</li>
          <li>Follow the company's instructions to submit your application there.</li>
          <li>Come back to InternMatch to record your application and upload your letters (coming in Applications).</li>
        </ol>
      </div>

      <div class="mr-card vd-apply">
        <div class="grow">
          <h3>Ready to apply?</h3>
          <p>Applications are made on the company's own website. InternMatch does not send your details to the company.</p>
        </div>
        <a class="mr-btn" href="<c:out value='${vacancy.applicationLink}'/>" target="_blank" rel="noopener noreferrer">Apply on Company Website &#8599;</a>
      </div>
    </div>
  </body>
</html>