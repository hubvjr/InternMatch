<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Login - InternMatch</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>
  <body>
    <div class="auth-box card">
      <h1>InternMatch</h1>
      <p class="sub">Intelligent Internship Matching System</p>

      <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}" /></div>
      </c:if>
      <c:if test="${param.logout == '1'}">
        <div class="alert alert-success">You have been logged out.</div>
      </c:if>
      <c:if test="${param.registered == '1'}">
        <div class="alert alert-success">
          Registration successful. Please log in.
        </div>
      </c:if>
      <c:if test="${param.reset == '1'}">
        <div class="alert alert-success">
          Your password has been reset. Please log in with your new password.
        </div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/login">
        <label for="username">Username</label>
        <input
          type="text"
          id="username"
          name="username"
          value="<c:out value='${username}'/>"
          autofocus
        />

        <label for="password">Password</label>
        <input type="password" id="password" name="password" />

        <p class="link-right">
          <a href="${pageContext.request.contextPath}/forgot-password"
            >Forgot password?</a
          >
        </p>

        <button type="submit" class="btn btn-full">Log In Now</button>
      </form>

      <p class="center">
        New student?
        <a href="${pageContext.request.contextPath}/register">Register here</a>
      </p>
    </div>
  </body>
</html>
