<%@ page contentType="text/html;charset=UTF-8" %> <%@ taglib prefix="c"
uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
  <head>
    <meta charset="UTF-8" />
    <title>Enter Code - InternMatch</title>
    <link
      rel="stylesheet"
      href="${pageContext.request.contextPath}/css/style.css"
    />
  </head>
  <body>
    <div class="auth-box card">
      <h1 class="center">InternMatch</h1>
      <p class="center">Enter Verification Code</p>

      <c:if test="${not empty error}"
        ><p class="msg-error"><c:out value="${error}" /></p
      ></c:if>
      <c:if test="${not empty success}"
        ><p class="msg-success"><c:out value="${success}" /></p
      ></c:if>

      <p>
        If <strong><c:out value="${sessionScope.resetEmail}" /></strong> is
        registered, a 6-digit code has been sent to it. The code expires in 10
        minutes.
      </p>

      <form
        method="post"
        action="${pageContext.request.contextPath}/verify-otp"
      >
        <label for="otp">Verification code</label>
        <input
          type="text"
          id="otp"
          name="otp"
          maxlength="6"
          pattern="\d{6}"
          inputmode="numeric"
          autocomplete="one-time-code"
          required
        />
        <button type="submit">Verify</button>
      </form>

      <form
        method="post"
        action="${pageContext.request.contextPath}/verify-otp"
        class="center"
      >
        <input type="hidden" name="action" value="resend" />
        <p>
          Didn't get the code?
          <button type="submit" class="btn-link">Resend code</button>
        </p>
      </form>

      <p class="center">
        <a href="${pageContext.request.contextPath}/forgot-password"
          >Use a different email</a
        >
      </p>
    </div>
  </body>
</html>
