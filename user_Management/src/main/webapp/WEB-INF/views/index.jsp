<%-- =============================================================
  index.jsp - Trang chủ AIPO
  3 phần: Banner (header) + Menu (nav) + Body (main)
  Cấu trúc được quản lý qua header.jsp và footer.jsp
============================================================= --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/WEB-INF/views/common/header.jsp" %>

<!-- ============================================================
     BODY SECTION - Index page content
     ============================================================ -->
<div class="page-container">
    <div class="page-header">
        <h1 class="page-title">Welcome to AIPO</h1>
        <p class="page-subtitle">Open Source Groupware System</p>
    </div>

    <!-- Service Cards -->
    <div class="service-grid">
        <div class="service-card" onclick="location.href='${pageContext.request.contextPath}/users'">
            <div class="service-icon">&#128100;</div>
            <h3 class="service-name">User Management</h3>
            <p class="service-desc">Manage system users, departments, and roles</p>
        </div>
        <div class="service-card disabled-card">
            <div class="service-icon">&#9989;</div>
            <h3 class="service-name">Todo</h3>
            <p class="service-desc">Organize and track your tasks</p>
        </div>
        <div class="service-card disabled-card">
            <div class="service-icon">&#128197;</div>
            <h3 class="service-name">Schedule</h3>
            <p class="service-desc">Manage your day-to-day schedule</p>
        </div>
        <div class="service-card disabled-card">
            <div class="service-icon">&#128240;</div>
            <h3 class="service-name">News</h3>
            <p class="service-desc">Company information and announcements</p>
        </div>
        <div class="service-card disabled-card">
            <div class="service-icon">&#128203;</div>
            <h3 class="service-name">Blog</h3>
            <p class="service-desc">Share your knowledge and know-how</p>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
