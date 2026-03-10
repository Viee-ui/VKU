<%-- =============================================================
  header.jsp - Common header fragment (Banner + Menu)
  Included by all pages using: <%@ include file="/WEB-INF/views/common/header.jsp" %>
============================================================= --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>AIPO - User Management</title>

    <!-- Custom CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/fStyle.css">

    <!-- CSRF Token for Ajax requests -->
    <meta name="_csrf"        content="${_csrf.token}"/>
    <meta name="_csrf_header" content="${_csrf.headerName}"/>
</head>
<body>

<!-- ============================================================
     BANNER SECTION
     ============================================================ -->
<header class="aipo-banner">
    <div class="banner-logo">
        <span class="logo-icon">&#9670;</span>
        <span class="logo-text">AIPO</span>
        <span class="logo-subtitle">Open Source Groupware</span>
    </div>
    <div class="banner-user-info">
        <sec:authorize access="isAuthenticated()">
            <span class="welcome-text">
                Welcome, <strong><sec:authentication property="name"/></strong>
            </span>
            <a href="${pageContext.request.contextPath}/logout"
               class="btn btn-logout"
               onclick="return confirm('Are you sure you want to logout?')">
                Logout
            </a>
        </sec:authorize>
    </div>
</header>

<!-- ============================================================
     NAVIGATION MENU SECTION
     ============================================================ -->
<nav class="aipo-menu">
    <ul class="menu-list">
        <li class="menu-item">
            <a href="${pageContext.request.contextPath}/users"
               class="menu-link ${pageContext.request.servletPath.contains('/users') ? 'active' : ''}">
                &#128100; User Management
            </a>
        </li>
        <li class="menu-item">
            <a href="#" class="menu-link">&#9989; Todo</a>
        </li>
        <li class="menu-item">
            <a href="#" class="menu-link">&#128197; Schedule</a>
        </li>
        <li class="menu-item">
            <a href="#" class="menu-link">&#128240; News</a>
        </li>
        <li class="menu-item">
            <a href="#" class="menu-link">&#128203; Blog</a>
        </li>
    </ul>
</nav>

<!-- ============================================================
     BODY SECTION starts here (closed in footer.jsp)
     ============================================================ -->
<main class="aipo-body">
