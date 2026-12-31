<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Coordinator Dashboard - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <style>
      .cd-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(230px, 1fr)); gap: 18px; margin-bottom: 22px; }
      .cd-card { display: flex; flex-direction: column; gap: 6px; background: #fff; border: 1px solid #e6e9f0; border-radius: 14px;
                 padding: 18px 20px; box-shadow: 0 2px 10px rgba(20, 40, 90, .05); text-decoration: none; color: inherit;
                 transition: box-shadow .15s, transform .15s; }
      .cd-card:hover { box-shadow: 0 6px 18px rgba(20, 40, 90, .12); transform: translateY(-2px); }
      .cd-ico { width: 42px; height: 42px; border-radius: 12px; display: flex; align-items: center; justify-content: center;
                font-size: 1.3em; background: #eef2ff; }
      .cd-ico.green { background: #e3f6ea; } .cd-ico.amber { background: #fff3d6; } .cd-ico.grey { background: #f1f3f6; }
      .cd-num { font-size: 2em; font-weight: 800; color: #1f2a44; line-height: 1.1; margin-top: 6px; }
      .cd-label { color: #4b5563; font-weight: 600; }
      .cd-link { margin-top: auto; padding-top: 8px; font-size: .85em; color: #1e3a8a; font-weight: 700; }
      .cd-progress { height: 10px; background: #eef0f4; border-radius: 999px; overflow: hidden; margin: 12px 0 8px; }
      .cd-progress span { display: block; height: 100%; background: #22a55a; border-radius: 999px; }
    </style>
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <h2>Welcome, <c:out value="${sessionScope.user.fullName}" /></h2>
      <p class="mr-sub">Industrial Training Coordinator overview.</p>

      <div class="cd-grid">
        <a class="cd-card" href="${pageContext.request.contextPath}/coordinator/students">
          <div class="cd-ico">&#128101;</div>
          <div class="cd-num">${totalStudents < 0 ? '-' : totalStudents}</div>
          <div class="cd-label">Registered students</div>
          <div class="cd-link">View student profiles &rarr;</div>
        </a>
        <a class="cd-card" href="${pageContext.request.contextPath}/coordinator/resumes">
          <div class="cd-ico green">&#10003;</div>
          <div class="cd-num">${confirmedResumes < 0 ? '-' : confirmedResumes}</div>
          <div class="cd-label">Confirmed resumes</div>
          <div class="cd-link">View student resumes &rarr;</div>
        </a>
        <a class="cd-card" href="${pageContext.request.contextPath}/coordinator/companies">
          <div class="cd-ico grey">&#127970;</div>
          <div class="cd-num">${companyCount < 0 ? '-' : companyCount}</div>
          <div class="cd-label">Companies</div>
          <div class="cd-link">Manage companies &rarr;</div>
        </a>
        <a class="cd-card" href="${pageContext.request.contextPath}/coordinator/vacancies">
          <div class="cd-ico amber">&#128188;</div>
          <div class="cd-num">${openVacancies < 0 ? '-' : openVacancies}</div>
          <div class="cd-label">Open vacancies
            <c:if test="${closedVacancies > 0}"><span class="mr-muted">(${closedVacancies} closed)</span></c:if></div>
          <div class="cd-link">Manage vacancies &rarr;</div>
        </a>
      </div>

      <div class="mr-card">
        <h3>Resume progress</h3>
        <p class="mr-muted">${confirmedResumes < 0 ? 0 : confirmedResumes} of ${totalStudents < 0 ? 0 : totalStudents}
          students (${resumePercent}%) have confirmed their resume.
          <c:if test="${pendingResumes > 0}">${pendingResumes} uploaded but not confirmed yet.</c:if></p>
        <div class="cd-progress"><span data-w="${resumePercent}"></span></div>
      </div>
    </div>
    <script>
      document.querySelectorAll('.cd-progress span').forEach(function (s) { s.style.width = s.dataset.w + '%'; });
    </script>
  </body>
</html>