<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>Forgot Password - InternMatch</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>
  <body>
    <div class="auth-box card">
      <h1 class="center">InternMatch</h1>
      <p class="center">Forgot Password</p>

      <c:if test="${not empty error}"
        ><p class="msg-error"><c:out value="${error}" /></p
      ></c:if>

      <p>
        Enter your registered email address. We will send a 6-digit code to
        reset your password.
      </p>
      <form
        method="post"
        action="${pageContext.request.contextPath}/forgot-password"
      >
        <label for="email">Email</label>
        <input
          type="email"
          id="email"
          name="email"
          required
          value="<c:out value='${param.email}'/>"
        />
        <button type="submit">Send Code</button>
      </form>

      <p class="center">
        <a href="${pageContext.request.contextPath}/login">Back to login</a>
      </p>
    </div>
  </body>
</html>
