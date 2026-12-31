<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isEdit" value="${vacancy.vacancyId > 0}" />
<!DOCTYPE html>
<html>
  <head>
    <title>${isEdit ? 'Edit' : 'Add'} Vacancy - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/coordinator.css?v=3" />
    <style>
      /* Company dropdown with a search box inside */
      .dd { position: relative; }
      .dd-btn { width: 100%; display: flex; justify-content: space-between; align-items: center; padding: 9px 10px;
                border: 1px solid #ccc; border-radius: 6px; background: #fff; font: inherit; font-size: 14px;
                color: #222; cursor: pointer; text-align: left; }
      .dd-btn .dd-text.placeholder { color: #888; }
      .dd-panel { display: none; position: absolute; left: 0; right: 0; top: 100%; z-index: 30; margin-top: 4px;
                  background: #fff; border: 1px solid #d5dae3; border-radius: 8px; padding: 8px;
                  box-shadow: 0 6px 18px rgba(20, 40, 90, .12); }
      .dd.open .dd-panel { display: block; }
      .dd-search { margin-bottom: 6px; }
      .dd-list { list-style: none; margin: 0; padding: 0; max-height: 200px; overflow-y: auto; }
      .dd-list li { padding: 8px 10px; border-radius: 6px; cursor: pointer; }
      .dd-list li:hover, .dd-list li.active { background: #eef2ff; color: #1e3a8a; }
      .dd-list li.none { color: #6b7280; cursor: default; background: none; }
    </style>
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/coordinator/vacancies">&larr; Back to Vacancies</a>
      <h2>${isEdit ? 'Edit Vacancy' : 'Add Vacancy'}</h2>
      <p class="mr-sub">Fields marked * are required. The job description and required skills are used to match
        vacancies with students' resumes, so describe them clearly.</p>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>

      <div class="mr-card cr-form">
        <form method="post" action="${pageContext.request.contextPath}/coordinator/vacancies">
          <input type="hidden" name="action" value="save" />
          <input type="hidden" name="vacancyId" value="${vacancy.vacancyId}" />

          <label for="companyId">Company *</label>
          <%-- The real select still sends companyId; it is hidden and controlled by the dropdown below --%>
          <select id="companyId" name="companyId" style="display:none">
            <option value="">Choose a company</option>
            <c:forEach var="co" items="${companies}">
              <option value="${co.companyId}" ${co.companyId == vacancy.companyId ? 'selected' : ''}><c:out value="${co.companyName}" /></option>
            </c:forEach>
          </select>
          <div class="dd" id="companyDD">
            <button type="button" class="dd-btn"><span class="dd-text">Choose a company</span><span>&#9662;</span></button>
            <div class="dd-panel">
              <input type="text" class="dd-search" placeholder="Search company..." autocomplete="off" />
              <ul class="dd-list"></ul>
            </div>
          </div>

          <label for="jobTitle">Job title *</label>
          <input type="text" id="jobTitle" name="jobTitle" maxlength="150" required placeholder="For example: Software Developer Intern"
                 value="<c:out value='${vacancy.jobTitle}'/>" />

          <label for="jobDescription">Job description *</label>
          <textarea id="jobDescription" name="jobDescription" rows="6" required
                    placeholder="Responsibilities and what the intern will learn"><c:out value="${vacancy.jobDescription}" /></textarea>

          <label for="requiredSkills">Required skills</label>
          <input type="text" id="requiredSkills" name="requiredSkills" placeholder="Separate with commas: Java, MySQL, HTML, CSS"
                 value="<c:out value='${vacancy.requiredSkills}'/>" />

          <label for="qualifications">Qualifications</label>
          <textarea id="qualifications" name="qualifications" rows="3"
                    placeholder="For example: Degree in Computer Science, minimum CGPA 3.00"><c:out value="${vacancy.qualifications}" /></textarea>

          <div class="cr-row">
            <div>
              <label for="location">Location</label>
              <input type="text" id="location" name="location" maxlength="100" placeholder="Kuala Lumpur"
                     value="<c:out value='${vacancy.location}'/>" />
            </div>
            <div>
              <label for="duration">Duration</label>
              <input type="text" id="duration" name="duration" maxlength="50" placeholder="6 months"
                     value="<c:out value='${vacancy.duration}'/>" />
            </div>
          </div>

          <div class="cr-row">
            <div>
              <label for="allowance">Monthly allowance</label>
              <input type="text" id="allowance" name="allowance" maxlength="50" placeholder="RM 800"
                     value="<c:out value='${vacancy.allowance}'/>" />
            </div>
            <div>
              <label for="deadline">Application deadline</label>
              <input type="date" id="deadline" name="deadline" value="${vacancy.deadline}" />
            </div>
          </div>

          <label for="applicationLink">External application link *</label>
          <input type="text" id="applicationLink" name="applicationLink" maxlength="500" required
                 placeholder="https://careers.company.com/internship"
                 value="<c:out value='${vacancy.applicationLink}'/>" />

          <label for="status">Status</label>
          <select id="status" name="status">
            <option value="OPEN" ${vacancy.status != 'CLOSED' ? 'selected' : ''}>Open (visible to students)</option>
            <option value="CLOSED" ${vacancy.status == 'CLOSED' ? 'selected' : ''}>Closed (hidden from students)</option>
          </select>

          <div class="actions">
            <button type="submit" class="mr-btn">${isEdit ? 'Save Changes' : 'Add Vacancy'}</button>
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/vacancies">Cancel</a>
          </div>
        </form>
      </div>
    </div>

    <script>
      (function () {
        var select = document.getElementById('companyId');
        var dd = document.getElementById('companyDD');
        var btn = dd.querySelector('.dd-btn');
        var text = dd.querySelector('.dd-text');
        var search = dd.querySelector('.dd-search');
        var list = dd.querySelector('.dd-list');

        function showSelected() {
          var opt = select.options[select.selectedIndex];
          var chosen = opt && opt.value;
          text.textContent = chosen ? opt.text : 'Choose a company';
          text.className = 'dd-text' + (chosen ? '' : ' placeholder');
        }

        function render() {
          var q = search.value.trim().toLowerCase();
          list.innerHTML = '';
          for (var i = 1; i < select.options.length; i++) {          // skip "Choose a company"
            var opt = select.options[i];
            if (opt.text.toLowerCase().indexOf(q) === -1) continue;
            var li = document.createElement('li');
            li.textContent = opt.text;
            li.dataset.value = opt.value;
            if (opt.selected) li.className = 'active';
            li.addEventListener('mousedown', function (e) {
              e.preventDefault();
              select.value = this.dataset.value;
              showSelected();
              dd.classList.remove('open');
            });
            list.appendChild(li);
          }
          if (!list.children.length) {
            var none = document.createElement('li');
            none.className = 'none';
            none.textContent = 'No company found';
            list.appendChild(none);
          }
        }

        btn.addEventListener('click', function () {
          dd.classList.toggle('open');
          if (dd.classList.contains('open')) { search.value = ''; render(); search.focus(); }
        });
        search.addEventListener('input', render);
        document.addEventListener('click', function (e) { if (!dd.contains(e.target)) dd.classList.remove('open'); });

        select.form.addEventListener('submit', function (e) {
          if (!select.value) { e.preventDefault(); alert('Please choose a company.'); btn.focus(); }
        });

        showSelected();
      })();
    </script>
  </body>
</html>