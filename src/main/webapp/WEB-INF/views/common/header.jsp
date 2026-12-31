<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="navCtx" value="${pageContext.request.contextPath}" />
<c:set var="navPath" value="${not empty requestScope['javax.servlet.forward.servlet_path'] ? requestScope['javax.servlet.forward.servlet_path'] : pageContext.request.servletPath}" />
<c:set var="navRole" value="${fn:toLowerCase(sessionScope.user.role)}" />
<link rel="stylesheet" href="${navCtx}/css/layout.css?v=1" />

<div class="app-top">
  <c:if test="${not empty sessionScope.user}">
    <button type="button" class="app-burger" onclick="document.body.classList.toggle('nav-open')" aria-label="Menu">&#9776;</button>
  </c:if>
  <a class="app-brand" href="${not empty sessionScope.user ? navCtx.concat('/').concat(navRole).concat('/dashboard') : navCtx.concat('/login')}">InternMatch</a>

  <c:if test="${not empty sessionScope.user}">
    <div class="app-user" id="appUser">
      <button type="button" class="app-avatar-btn" onclick="document.getElementById('appUser').classList.toggle('open')">
        <span class="app-user-name"><c:out value="${sessionScope.user.fullName}" /></span>
        <span class="app-avatar">${fn:toUpperCase(fn:substring(sessionScope.user.fullName, 0, 1))}</span>
      </button>
      <div class="app-user-menu">
        <div class="app-user-info">
          <b><c:out value="${sessionScope.user.fullName}" /></b>
          <span><c:out value="${sessionScope.user.role}" /></span>
        </div>
        <a href="${navCtx}/${navRole}/profile">&#128100;&nbsp; Manage Profile</a>
        <a class="logout" href="${navCtx}/logout">&#10162;&nbsp; Logout</a>
      </div>
    </div>
  </c:if>
</div>

<c:if test="${not empty sessionScope.user}">
  <div class="app-side">
    <c:choose>
      <c:when test="${navRole == 'student'}">
        <div class="grp">Vacancies</div>
        <a class="${navPath == '/student/dashboard' or fn:startsWith(navPath, '/student/vacancies') ? 'active' : ''}"
           href="${navCtx}/student/dashboard"><span class="ic">&#127968;</span>Dashboard</a>
        <a class="${fn:startsWith(navPath, '/student/recommendations') ? 'active' : ''}"
           href="${navCtx}/student/recommendations"><span class="ic">&#11088;</span>Recommended Vacancies</a>
        <div class="grp">Resume</div>
        <a class="${navPath == '/student/resume' ? 'active' : ''}"
           href="${navCtx}/student/resume"><span class="ic">&#128196;</span>My Resume</a>
        <a class="${fn:startsWith(navPath, '/student/resume-builder') ? 'active' : ''}"
           href="${navCtx}/student/resume-builder"><span class="ic">&#128736;</span>Resume Builder</a>
        <div class="grp">Placement</div>
        <a class="${fn:startsWith(navPath, '/student/applications') ? 'active' : ''}"
           href="${navCtx}/student/applications"><span class="ic">&#128203;</span>My Applications</a>
        <div class="grp">Career</div>
        <a class="${fn:startsWith(navPath, '/student/interview') ? 'active' : ''}"
           href="${navCtx}/student/interview"><span class="ic">&#127908;</span>AI Mock Interview</a>
        <a class="${fn:startsWith(navPath, '/student/chatbot') ? 'active' : ''}"
           href="${navCtx}/student/chatbot"><span class="ic">&#128172;</span>Career Chatbot</a>
      </c:when>

            <c:when test="${navRole == 'coordinator'}">
        <div class="grp">Main</div>
        <a class="${navPath == '/coordinator/dashboard' ? 'active' : ''}"
           href="${navCtx}/coordinator/dashboard"><span class="ic">&#127968;</span>Dashboard</a>
        <div class="grp">Students</div>
        <a class="${fn:startsWith(navPath, '/coordinator/students') ? 'active' : ''}"
           href="${navCtx}/coordinator/students"><span class="ic">&#128101;</span>Student Profiles</a>
        <a class="${fn:startsWith(navPath, '/coordinator/resumes') ? 'active' : ''}"
           href="${navCtx}/coordinator/resumes"><span class="ic">&#128196;</span>Student Resumes</a>
        <div class="grp">Internships</div>
        <a class="${fn:startsWith(navPath, '/coordinator/companies') ? 'active' : ''}"
           href="${navCtx}/coordinator/companies"><span class="ic">&#127970;</span>Companies</a>
        <a class="${fn:startsWith(navPath, '/coordinator/vacancies') ? 'active' : ''}"
           href="${navCtx}/coordinator/vacancies"><span class="ic">&#128188;</span>Vacancies</a>
        <div class="grp">Placement</div>
        <a class="${fn:startsWith(navPath, '/coordinator/applications') ? 'active' : ''}"
           href="${navCtx}/coordinator/applications"><span class="ic">&#128203;</span>Applications &amp; Documents</a>
        <a class="${fn:startsWith(navPath, '/coordinator/report') ? 'active' : ''}"
           href="${navCtx}/coordinator/report"><span class="ic">&#128202;</span>Placement Report</a>
      </c:when>

      <c:otherwise>
        <div class="grp">Main</div>
        <a class="${navPath == '/admin/dashboard' ? 'active' : ''}"
           href="${navCtx}/admin/dashboard"><span class="ic">&#127968;</span>Dashboard</a>
        <div class="grp">Monitoring</div>
        <a class="${fn:startsWith(navPath, '/admin/applications') ? 'active' : ''}"
           href="${navCtx}/admin/applications"><span class="ic">&#128203;</span>Student Applications</a>
      </c:otherwise>
    </c:choose>
  </div>
  <script>
    document.body.classList.add('app-shell', 'has-side');
    document.addEventListener('click', function (e) {
      var u = document.getElementById('appUser');
      if (u && !u.contains(e.target)) u.classList.remove('open');
    });
  </script>
</c:if>
<c:if test="${empty sessionScope.user}">
  <script>document.body.classList.add('app-shell');</script>
</c:if>