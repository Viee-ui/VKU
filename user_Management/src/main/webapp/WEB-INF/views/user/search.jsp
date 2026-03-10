<%-- =============================================================
  search.jsp - Search User Page
  Dùng UserSearchResult DTO (không phải TurbineUser entity trực tiếp)
  Ảnh hiển thị qua endpoint /users/{userId}/photo (stream BLOB)
============================================================= --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"   uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn"  uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<%@ include file="/WEB-INF/views/common/header.jsp" %>

<div class="page-container">

    <!-- Flash Messages -->
    <c:if test="${not empty successMessage}">
        <div class="alert alert-success">&#10003; ${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">&#10005; ${errorMessage}</div>
    </c:if>
    <c:if test="${not empty warningMessage}">
        <div class="alert alert-warning">&#9888; ${warningMessage}</div>
    </c:if>

    <div class="page-header">
        <h1 class="page-title">&#128100; User Management</h1>
    </div>

    <!-- ======================================================
         Main Form (bao cả toolbar + table để submit bulk action)
         ====================================================== -->
    <form id="mainForm" action="${pageContext.request.contextPath}/users/remove"
          method="POST" enctype="multipart/form-data">
        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

        <!-- TOOLBAR -->
        <div class="toolbar">
            <button type="button" class="btn btn-primary" onclick="openAddUserModal()">
                &#43; Add User
            </button>

            <!-- Combobox Search theo phòng ban -->
            <select id="searchDept" class="form-select" onchange="searchByDept()">
                <option value="">-- All Departments --</option>
                <c:forEach var="post" items="${posts}">
                    <option value="${post.postId}" ${postId == post.postId ? 'selected' : ''}>
                        ${post.postName}
                    </option>
                </c:forEach>
            </select>

            <!-- Input search tự do -->
            <input type="text" id="searchKeyword"
                   value="${keyword}"
                   placeholder="Search by name or login..."
                   class="form-input search-input"/>

            <button type="button" class="btn btn-search" onclick="doSearch()">
                &#128269; Search
            </button>

            <div class="toolbar-separator"></div>

            <button type="button" class="btn btn-danger"
                    onclick="submitBulkAction('${pageContext.request.contextPath}/users/remove','remove')">
                &#128465; Remove
            </button>
            <button type="button" class="btn btn-success"
                    onclick="submitBulkAction('${pageContext.request.contextPath}/users/enable','enable')">
                &#9989; Enable
            </button>
            <button type="button" class="btn btn-warning"
                    onclick="submitBulkAction('${pageContext.request.contextPath}/users/disable','disable')">
                &#128683; Disable
            </button>
            <button type="button" class="btn btn-secondary" onclick="changeSingleSelected()">
                &#9998; Change
            </button>
        </div>

        <!-- USER TABLE -->
        <div class="table-wrapper">
            <table class="data-table" id="userTable">
                <thead>
                    <tr>
                        <th class="col-check">
                            <input type="checkbox" id="checkAll" onclick="toggleAll(this)" title="Select All">
                        </th>
                        <th class="col-photo"></th>
                        <th class="col-username">Username</th>
                        <th class="col-name">Full Name</th>
                        <th class="col-dept">Department</th>
                        <th class="col-status">Status</th>
                    </tr>
                </thead>
                <tbody>
                    <c:choose>
                        <c:when test="${empty users}">
                            <tr>
                                <td colspan="6" class="no-data">No users found.</td>
                            </tr>
                        </c:when>
                        <c:otherwise>
                            <%-- users là List<UserSearchResult> --%>
                            <c:forEach var="user" items="${users}">
                                <tr class="user-row ${user.disabled == 'T' ? 'row-disabled' : ''}">
                                    <!-- Checkbox -->
                                    <td class="col-check">
                                        <input type="checkbox"
                                               name="userIds"
                                               value="${user.userId}"
                                               class="user-checkbox">
                                    </td>

                                    <!-- Ảnh đại diện: stream từ BLOB endpoint -->
                                    <td class="col-photo">
                                        <c:choose>
                                            <c:when test="${user.hasPhoto == 'T'}">
                                                <img src="${pageContext.request.contextPath}/users/${user.userId}/photo"
                                                     alt="${user.loginName}"
                                                     class="avatar-small"
                                                     onerror="this.src='${pageContext.request.contextPath}/resources/images/default-avatar.png'"/>
                                            </c:when>
                                            <c:otherwise>
                                                <img src="${pageContext.request.contextPath}/resources/images/default-avatar.png"
                                                     alt="No photo"
                                                     class="avatar-small"/>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <!-- Login Name -->
                                    <td class="col-username">
                                        <a href="#" class="user-link"
                                           onclick="openEditUser(${user.userId}); return false;">
                                            ${user.loginName}
                                        </a>
                                    </td>

                                    <!-- Họ tên đầy đủ: last_name + " " + first_name -->
                                    <td class="col-name">${user.fullName}</td>

                                    <!-- Tên phòng ban (từ JOIN query) -->
                                    <td class="col-dept">
                                        <c:choose>
                                            <c:when test="${not empty user.postName}">
                                                ${user.postName}
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-muted">-</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <!-- Trạng thái -->
                                    <td class="col-status">
                                        <c:choose>
                                            <c:when test="${user.disabled != 'T'}">
                                                <span class="badge badge-active">Active</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge badge-inactive">Disabled</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>
                </tbody>
            </table>
        </div>

        <div class="table-footer">
            Total: <strong>${fn:length(users)}</strong> user(s)
        </div>

    </form>
</div>

<!-- ============================================================
     MODAL - ADD USER POPUP
     showModal=true khi có lỗi validation từ server
     ============================================================ -->
<div id="addUserModal" class="modal-overlay" style="display:none;">
    <div class="modal-dialog">
        <div class="modal-header">
            <h2 class="modal-title">&#43; Add New User</h2>
            <button type="button" class="modal-close" onclick="closeAddUserModal()">&times;</button>
        </div>
        <div class="modal-body">
            <%@ include file="/WEB-INF/views/user/add-form.jsp" %>
        </div>
    </div>
</div>
<div id="modalBackdrop" class="modal-backdrop" style="display:none;"
     onclick="closeAddUserModal()"></div>

<%-- Truyền contextPath sang JavaScript --%>
<script>
    var contextPath = '${pageContext.request.contextPath}';
    <%-- Mở popup nếu server báo có lỗi validation --%>
    <c:if test="${showModal == true}">
    $(document).ready(function() { openAddUserModal(); });
    </c:if>
</script>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
