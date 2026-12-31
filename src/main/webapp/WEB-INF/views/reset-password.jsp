<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>Reset Password - InternMatch</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>
  <body>
    <div class="auth-box card">
      <h1 class="center">InternMatch</h1>
      <p class="center">Set a New Password</p>

      <c:if test="${not empty error}"
        ><p class="msg-error"><c:out value="${error}" /></p
      ></c:if>

      <form
        method="post"
        action="${pageContext.request.contextPath}/reset-password"
      >
        <label for="newPassword">New password</label>
        <input
          type="password"
          id="newPassword"
          name="newPassword"
          minlength="8"
          required
        />
        <label for="confirmPassword">Confirm new password</label>
        <input
          type="password"
          id="confirmPassword"
          name="confirmPassword"
          minlength="8"
          required
        />
        <button type="submit">Reset Password</button>
      </form>
      <p class="center">At least 8 characters, with letters and numbers.</p>
    </div>
  </body>
</html>
