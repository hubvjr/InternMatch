<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %> <%@ taglib prefix="fmt"
uri="http://java.sun.com/jsp/jstl/fmt" %> <%@ taglib prefix="fn"
uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
  <head>
    <title>My Resume - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=4" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
          
      <div class="mr-title">
        <h2>My Resume</h2>
        <c:if test="${not empty resume}">
          <span class="mr-badge ${resume.confirmed ? 'confirmed' : 'uploaded'}">
            ${resume.confirmed ? '&#10003; CONFIRMED' : '&#9679; UPLOADED'}
          </span>
        </c:if>
      </div>
      <p class="mr-sub">Upload your resume, review the analysis, then confirm it to unlock recommendations,
        the AI mock interview and application recording.</p>

      <%-- Progress steps --%>
      <c:set var="hasScore" value="${not empty analysis.qualityScore}" />
      <ol class="mr-steps">
        <li class="${empty resume ? 'current' : 'done'}">Upload</li>
        <li class="${empty resume ? '' : (hasScore or resume.confirmed ? 'done' : 'current')}">Review analysis</li>
        <li class="${resume.confirmed ? 'done' : (not empty resume and hasScore ? 'current' : '')}">Confirm</li>
        <li class="${resume.confirmed ? 'done' : ''}">Features unlocked</li>
      </ol>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>
      <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}" /></div></c:if>

      <c:choose>
        <%-- ===================== No resume yet ===================== --%>
        <c:when test="${empty resume}">
          <div class="mr-card">
            <form method="post" action="${pageContext.request.contextPath}/student/resume" enctype="multipart/form-data">
              <input type="hidden" name="action" value="upload" />
              <div class="mr-drop">
                <div class="big">&#128196;</div>
                <strong>Upload your resume</strong>
                <div class="mr-muted">PDF or DOCX &middot; up to 5 MB &middot; one (1) resume at a time</div>
                <input type="file" name="resumeFile"
                       accept=".pdf,.docx,application/pdf,application/vnd.openxmlformats-officedocument.wordprocessingml.document" />
                <button type="submit" class="mr-btn big">Upload and Analyse</button>
              </div>
            </form>
            <p class="mr-muted" style="margin-top:14px">No resume yet? Create one in the
              <a href="${pageContext.request.contextPath}/student/resume-builder">Resume Builder</a>,
              download it as a PDF and upload it here.</p>
          </div>
        </c:when>

        <%-- ===================== Resume uploaded ===================== --%>
        <c:otherwise>
          <%-- File --%>
          <div class="mr-card">
            <div class="mr-file">
              <div class="mr-file-ico ${resume.fileType == 'DOCX' ? 'docx' : ''}">${resume.fileType}</div>
              <div class="mr-file-info">
                <div class="mr-file-name"><c:out value="${resume.fileName}" /></div>
                <div class="mr-muted">Uploaded <fmt:formatDate value="${resume.uploadDate}" pattern="d MMM yyyy, h:mm a" /></div>
              </div>
              <a class="mr-btn ghost" href="${pageContext.request.contextPath}/student/resume?file=1" target="_blank">View File</a>
            </div>
          </div>

          <%-- AI score --%>
          <div class="mr-card">
            <h3><span class="ico">&#9733;</span> Resume Quality Score</h3>
            <c:choose>
              <c:when test="${hasScore}">
                <c:set var="sc" value="${analysis.qualityScore}" />
                <c:choose>
                  <c:when test="${sc >= 80}"><c:set var="lvl" value="excellent" /><c:set var="lvlName" value="Excellent" />
                    <c:set var="lvlText" value="Your resume is strong and ready for internship applications." /></c:when>
                  <c:when test="${sc >= 65}"><c:set var="lvl" value="good" /><c:set var="lvlName" value="Good" />
                    <c:set var="lvlText" value="A solid resume. The suggestions below will help it stand out to employers." /></c:when>
                  <c:when test="${sc >= 50}"><c:set var="lvl" value="fair" /><c:set var="lvlName" value="Fair" />
                    <c:set var="lvlText" value="A good start. Work on the suggestions below before applying." /></c:when>
                  <c:otherwise><c:set var="lvl" value="low" /><c:set var="lvlName" value="Needs improvement" />
                    <c:set var="lvlText" value="Your resume needs more detail. Follow the suggestions below, then upload a new version." /></c:otherwise>
                </c:choose>
                <div class="mr-score">
                  <div class="mr-ring ${lvl}" style="--p:${sc}"><div><b>${sc}</b><span>out of 100</span></div></div>
                  <div class="mr-score-text">
                    <h4>${lvlName}</h4>
                    <p>${lvlText}</p>
                  </div>
                </div>
              </c:when>
              <c:otherwise>
                <p class="mr-muted">The quality score, strengths and suggestions are not available yet.
                  Your resume and its skills, education and experience are saved.</p>
                <form method="post" action="${pageContext.request.contextPath}/student/resume">
                  <input type="hidden" name="action" value="analyse" />
                  <button type="submit" class="mr-btn">Generate AI Analysis</button>
                </form>
              </c:otherwise>
            </c:choose>
          </div>

          <%-- Strengths and suggestions --%>
          <c:if test="${hasScore}">
            <div class="mr-two">
              <div class="mr-card">
                <h3><span class="ico" style="background:#e3f6ea;color:#1e7b34">&#10003;</span> What you're doing well</h3>
                <ul class="mr-list mr-good">
                  <c:forEach var="s" items="${analysis.strengthList}">
                    <li><span class="dot">&#10003;</span><span><c:out value="${s}" /></span></li>
                  </c:forEach>
                </ul>
              </div>
              <div class="mr-card">
                <h3><span class="ico" style="background:#fff4d6;color:#8a5a00">&#9998;</span> How to improve</h3>
                <ul class="mr-list mr-tip">
                  <c:forEach var="g" items="${analysis.suggestionList}">
                    <li><span class="dot">!</span><span><c:out value="${g}" /></span></li>
                  </c:forEach>
                </ul>
              </div>
            </div>
          </c:if>

          <%-- Confirm --%>
          <c:choose>
            <c:when test="${resume.confirmed}">
              <div class="mr-card mr-done">
                <div class="big-ico">&#10003;</div>
                <div>
                  <strong>Your resume is confirmed</strong>
                  <div class="mr-muted">Confirmed on <fmt:formatDate value="${resume.confirmedDate}" pattern="d MMM yyyy, h:mm a" />.
                    It is visible to the Industrial Training Coordinator, and recommended vacancies, the AI mock interview
                    and application recording are unlocked.</div>
                </div>
              </div>
            </c:when>
            <c:otherwise>
              <div class="mr-card mr-cta">
                <div class="grow">
                  <h3>Happy with your resume?</h3>
                  <p>Confirm it to share it with the Industrial Training Coordinator and unlock recommended vacancies,
                     the AI mock interview and application recording. Want to improve it first? Delete it below and
                     upload a new version.</p>
                </div>
                <form method="post" action="${pageContext.request.contextPath}/student/resume"
                      onsubmit="return confirm('Confirm this resume? It will become visible to the coordinator.');">
                  <input type="hidden" name="action" value="confirm" />
                  <button type="submit" class="mr-btn big">Confirm Resume</button>
                </form>
              </div>
            </c:otherwise>
          </c:choose>

          <%-- What the system found --%>
          <div class="mr-two">
            <div class="mr-card">
              <h3><span class="ico">&#128295;</span> Skills found
                <span class="mr-count">${fn:length(analysis.skillList)}</span></h3>
              <c:choose>
                <c:when test="${not empty analysis.skillList}">
                  <div class="mr-chips"><c:forEach var="s" items="${analysis.skillList}"><span class="mr-chip"><c:out value="${s}" /></span></c:forEach></div>
                </c:when>
                <c:otherwise><p class="mr-muted">No skills were found. Add a clear Skills section to your resume.</p></c:otherwise>
              </c:choose>

              <h3 style="margin-top:22px"><span class="ico">#</span> Top keywords</h3>
              <c:choose>
                <c:when test="${not empty analysis.keywordList}">
                  <div class="mr-chips"><c:forEach var="k" items="${analysis.keywordList}"><span class="mr-chip grey"><c:out value="${k}" /></span></c:forEach></div>
                </c:when>
                <c:otherwise><p class="mr-muted">No keywords were found.</p></c:otherwise>
              </c:choose>
            </div>

            <div class="mr-card">
              <h3><span class="ico">&#127891;</span> Education</h3>
              <c:choose>
                <c:when test="${not empty analysis.educationList}">
                  <ul class="mr-list mr-plain"><c:forEach var="e" items="${analysis.educationList}"><li><span class="dot">&#9679;</span><span><c:out value="${e}" /></span></li></c:forEach></ul>
                </c:when>
                <c:otherwise><p class="mr-muted">No education details were found.</p></c:otherwise>
              </c:choose>

              <h3 style="margin-top:22px"><span class="ico">&#128188;</span> Experience</h3>
              <c:choose>
                <c:when test="${not empty analysis.experienceList}">
                  <ul class="mr-list mr-plain"><c:forEach var="x" items="${analysis.experienceList}"><li><span class="dot">&#9679;</span><span><c:out value="${x}" /></span></li></c:forEach></ul>
                </c:when>
                <c:otherwise><p class="mr-muted">No work experience was found. Internships, part-time jobs and volunteering all count.</p></c:otherwise>
              </c:choose>
            </div>
          </div>

          <%-- Delete --%>
          <div class="mr-card mr-danger">
            <div>
              <h3>Replace your resume</h3>
              <div class="mr-muted">Only one (1) resume can be kept. Delete this one to upload a new version.
                A confirmed resume will need to be confirmed again.</div>
            </div>
            <form method="post" action="${pageContext.request.contextPath}/student/resume"
                  onsubmit="return confirm('Delete your resume and its analysis? If it is confirmed, the unlocked features will be locked again until you confirm a new resume.');">
              <input type="hidden" name="action" value="delete" />
              <button type="submit" class="mr-btn danger">Delete Resume</button>
            </form>
          </div>
        </c:otherwise>
      </c:choose>
    </div>
  </body>
</html>
