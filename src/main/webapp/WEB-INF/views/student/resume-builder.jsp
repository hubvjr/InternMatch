<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Resume Builder - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=5" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container">
                  
      <h2>Resume Builder</h2>
      <p class="hint">Optional. Create a resume from a template, download it as a PDF, then upload it in
        <a href="${pageContext.request.contextPath}/student/resume">My Resume</a>.</p>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>
      <c:if test="${not empty success}"><div class="alert alert-success"><c:out value="${success}" /></div></c:if>

      <div class="builder">
        <!-- ===== Form ===== -->
        <div class="card">
          <form method="post" action="${pageContext.request.contextPath}/student/resume-builder"
                enctype="multipart/form-data">
            <input type="hidden" name="action" value="save" />

            <label for="templateName">Template</label>
            <select id="templateName" name="templateName">
              <c:forEach var="t" items="${templates}">
                <option value="${t}" ${t == resume.templateName ? 'selected' : ''}>${t}</option>
              </c:forEach>
            </select>
            <p class="hint">SIDEBAR is the two-column design with your photo.</p>

            <h3>Photo</h3>
            <c:if test="${resume.hasPhoto}">
              <label class="inline"><input type="checkbox" name="removePhoto" /> Remove current photo</label>
            </c:if>
            <input type="file" id="photo" name="photo" accept="image/jpeg,image/png" />
            <p class="hint">Optional. JPG or PNG, up to 2 MB. A front-facing passport-style photo works best.</p>

            <h3>Personal Information</h3>
            <label for="fullName">Full name *</label>
            <input type="text" id="fullName" name="fullName" maxlength="100" value="<c:out value='${resume.fullName}'/>" />
            <label for="headline">Headline</label>
            <input type="text" id="headline" name="headline" maxlength="150" value="<c:out value='${resume.headline}'/>" />
            <p class="hint">Example: Bachelor of Computer Science (Informatics Maritime) Student</p>
            <label for="email">Email *</label>
            <input type="email" id="email" name="email" maxlength="100" value="<c:out value='${resume.email}'/>" />
            <label for="phone">Phone</label>
            <input type="text" id="phone" name="phone" maxlength="20" value="<c:out value='${resume.phone}'/>" />
            <label for="address">Address</label>
            <input type="text" id="address" name="address" maxlength="255" value="<c:out value='${resume.address}'/>" />
            <label for="summary">About Me</label>
            <textarea id="summary" name="summary" rows="4"><c:out value="${resume.summary}" /></textarea>

            <h3>Education *</h3>
            <p class="hint">One (1) per line: <b>Years | Institution | Qualification | Extra</b><br/>
              Example: 2024 – Present | Universiti Malaysia Terengganu (UMT) | Bachelor of Computer Science | Expected Graduation: 2027</p>
            <textarea id="education" name="education" rows="4"><c:out value="${resume.education}" /></textarea>

            <h3>Technical Skills *</h3>
            <p class="hint">One (1) group per line: <b>Group: item, item, item</b><br/>
              Example: Programming Languages: Java, Python, SQL</p>
            <textarea id="skills" name="skills" rows="4"><c:out value="${resume.skills}" /></textarea>

            <h3>Academic Projects</h3>
            <p class="hint">Leave one (1) empty line between projects. Line 1: project name. Line 2: technologies.
              Next lines: one (1) bullet point each.</p>
            <textarea id="projects" name="projects" rows="8"><c:out value="${resume.projects}" /></textarea>

            <h3>Work Experience</h3>
            <p class="hint">Leave one (1) empty line between jobs. Line 1: job title and company. Line 2: year.
              Next lines: one (1) bullet point each.</p>
            <textarea id="experience" name="experience" rows="8"><c:out value="${resume.experience}" /></textarea>

            <h3>Achievements</h3>
            <p class="hint">One (1) per line.</p>
            <textarea id="achievements" name="achievements" rows="3"><c:out value="${resume.achievements}" /></textarea>

            <h3>Languages</h3>
            <p class="hint">One (1) per line.</p>
            <textarea id="languages" name="languages" rows="3"><c:out value="${resume.languages}" /></textarea>

            <div class="actions">
              <button type="submit" class="btn">Save Resume</button>
            </div>
          </form>

          <c:if test="${exists}">
            <form method="post" action="${pageContext.request.contextPath}/student/resume-builder"
                  onsubmit="return confirm('Delete your created resume? This cannot be undone.');">
              <input type="hidden" name="action" value="delete" />
              <div class="actions"><button type="submit" class="btn btn-danger">Delete Resume</button></div>
            </form>
          </c:if>
        </div>

        <!-- ===== Preview ===== -->
        <div>
          <c:choose>
            <c:when test="${exists}">
              <form method="post" action="${pageContext.request.contextPath}/student/resume-builder" class="template-picker">
                <input type="hidden" name="action" value="template" />
                <c:forEach var="t" items="${templates}">
                  <button type="submit" name="template" value="${t}"
                          class="${t == resume.templateName ? 'active' : ''}">${t}</button>
                </c:forEach>
              </form>
              <div class="preview-box">${previewHtml}</div>
              <div class="actions">
                <a class="btn" href="${pageContext.request.contextPath}/student/resume-builder/pdf">Download PDF</a>
              </div>
            </c:when>
            <c:otherwise>
              <div class="card preview-empty">Save your resume to see the preview here.</div>
            </c:otherwise>
          </c:choose>
        </div>
      </div>
    </div>
  </body>
</html>
