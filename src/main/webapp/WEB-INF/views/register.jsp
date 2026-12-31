<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Student Registration - InternMatch</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>
  <body>
    <div class="auth-box card">
      <h1>Student Registration</h1>
      <p class="sub">Create your InternMatch account</p>

      <c:if test="${not empty errors}">
        <div class="alert alert-error">
          <c:forEach var="e" items="${errors}"
            ><div>&bull; <c:out value="${e}" /></div
          ></c:forEach>
        </div>
      </c:if>

      <form method="post" action="${pageContext.request.contextPath}/register">
        <label for="fullName">Full Name</label>
        <input
          type="text"
          id="fullName"
          name="fullName"
          value="<c:out value='${param.fullName}'/>"
        />

        <label for="matricNo">Matric Number</label>
        <input
          type="text"
          id="matricNo"
          name="matricNo"
          value="<c:out value='${param.matricNo}'/>"
          placeholder="e.g. S77194"
        />

        <label for="programme">Programme</label>
        <input
          type="text"
          id="programme"
          name="programme"
          value="<c:out value='${param.programme}'/>"
          placeholder="e.g. Bachelor of Computer Science (Software Engineering)"
        />

        <label for="email">Email</label>
        <input
          type="email"
          id="email"
          name="email"
          value="<c:out value='${param.email}'/>"
        />

        <label for="username">Username</label>
        <input
          type="text"
          id="username"
          name="username"
          value="<c:out value='${param.username}'/>"
        />

        <label for="password">Password</label>
        <input type="password" id="password" name="password" />

        <label for="confirmPassword">Confirm Password</label>
        <input type="password" id="confirmPassword" name="confirmPassword" />

        <button type="submit" class="btn btn-full">Register</button>
      </form>

      <p class="center">
        Already have an account?
        <a href="${pageContext.request.contextPath}/login">Log in</a>
      </p>
    </div>
  </body>
</html>
