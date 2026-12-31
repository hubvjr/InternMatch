<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="isEdit" value="${company.companyId > 0}" />
<!DOCTYPE html>
<html>
  <head>
    <title>${isEdit ? 'Edit' : 'Add'} Company - InternMatch</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/my-resume.css?v=6" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/coordinator.css?v=2" />
  </head>
  <body>
    <%@ include file="/WEB-INF/views/common/header.jsp" %>
    <div class="container mr-wrap">
      <a class="mr-back" href="${pageContext.request.contextPath}/coordinator/companies">&larr; Back to Companies</a>
      <h2>${isEdit ? 'Edit Company' : 'Add Company'}</h2>
      <p class="mr-sub">Fields marked * are required.</p>

      <c:if test="${not empty error}"><div class="alert alert-error"><c:out value="${error}" /></div></c:if>

      <div class="mr-card cr-form">
        <form method="post" action="${pageContext.request.contextPath}/coordinator/companies">
          <input type="hidden" name="action" value="save" />
          <input type="hidden" name="companyId" value="${company.companyId}" />

          <label for="companyName">Company name *</label>
          <input type="text" id="companyName" name="companyName" maxlength="150" required
                 value="<c:out value='${company.companyName}'/>" />

          <label for="industry">Industry</label>
          <input type="text" id="industry" name="industry" maxlength="100" placeholder="For example: Software Development, Maritime, Banking"
                 value="<c:out value='${company.industry}'/>" />

          <label for="address">Address</label>
          <input type="text" id="address" name="address" maxlength="255"
                 value="<c:out value='${company.address}'/>" />

          <div class="cr-row">
            <div>
              <label for="contactNumber">Contact number</label>
              <input type="text" id="contactNumber" name="contactNumber" maxlength="20" placeholder="03-1234 5678"
                     value="<c:out value='${company.contactNumber}'/>" />
            </div>
            <div>
              <label for="email">Email</label>
              <input type="email" id="email" name="email" maxlength="100" placeholder="hr@company.com"
                     value="<c:out value='${company.email}'/>" />
            </div>
          </div>

          <label for="website">Website</label>
          <input type="text" id="website" name="website" maxlength="255" placeholder="https://www.company.com"
                 value="<c:out value='${company.website}'/>" />

          <div class="actions">
            <button type="submit" class="mr-btn">${isEdit ? 'Save Changes' : 'Add Company'}</button>
            <a class="mr-btn ghost" href="${pageContext.request.contextPath}/coordinator/companies">Cancel</a>
          </div>
        </form>
      </div>
    </div>
  </body>
</html>
