<%-- login.jsp - Trang đăng nhập --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AIPO - Login</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/fStyle.css">
</head>
<body class="login-body">

<div class="login-container">
    <div class="login-card">
        <!-- Logo -->
        <div class="login-logo">
            <span class="logo-icon">&#9670;</span>
            <span class="logo-text">AIPO</span>
        </div>
        <h2 class="login-title">User Management System</h2>

        <!-- Thông báo lỗi / thành công -->
        <c:if test="${param.error == 'true'}">
            <div class="alert alert-error">Invalid username or password.</div>
        </c:if>
        <c:if test="${param.logout == 'true'}">
            <div class="alert alert-success">You have been logged out successfully.</div>
        </c:if>

        <!-- Form Login -->
        <!-- action phải khớp với loginProcessingUrl trong SecurityConfig -->
        <form action="${pageContext.request.contextPath}/login-process" method="POST" class="login-form">
            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

            <div class="form-group">
                <label class="form-label" for="loginName">Username</label>
                <input type="text" id="loginName" name="loginName"
                       class="form-control"
                       placeholder="Enter your username"
                       required autofocus/>
            </div>

            <div class="form-group">
                <label class="form-label" for="password">Password</label>
                <input type="password" id="password" name="password"
                       class="form-control"
                       placeholder="Enter your password"
                       required/>
            </div>

            <button type="submit" class="btn btn-primary btn-block btn-lg">
                &#128272; Login
            </button>
        </form>

        <p class="login-hint">Default: admin / password</p>
    </div>
</div>

</body>
</html>
