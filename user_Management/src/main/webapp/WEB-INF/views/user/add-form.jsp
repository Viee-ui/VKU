<%-- =============================================================
  add-form.jsp - Form thêm mới User (hiển thị trong popup modal)
  
  Form này được include trực tiếp vào search.jsp để tránh thêm
  DOCTYPE và HTML tag thừa trong popup.
  
  Dùng Spring form:form để tự động bind với UserFormDto.
============================================================= --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c"    uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<!-- Form Add User - POST đến /users/add -->
<form:form action="${pageContext.request.contextPath}/users/add"
           method="POST"
           modelAttribute="userForm"
           enctype="multipart/form-data"
           id="addUserForm"
           class="add-user-form">

    <!-- CSRF Token -->
    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

    <!-- ====================================================
         SECTION 1: Thông tin đăng nhập
         ==================================================== -->
    <fieldset class="form-section">
        <legend class="section-title">&#128273; Login Information</legend>

        <div class="form-row">
            <!-- Login Name -->
            <div class="form-group">
                <label class="form-label required" for="loginName">Login Name</label>
                <form:input path="loginName"
                            id="loginName"
                            class="form-control"
                            placeholder="e.g. tanaka.taro"
                            maxlength="32"
                            onblur="checkLoginNameAsync(this.value)"/>
                <span id="loginNameCheck" class="field-hint"></span>
                <form:errors path="loginName" cssClass="field-error"/>
            </div>
        </div>

        <div class="form-row two-col">
            <!-- Password -->
            <div class="form-group">
                <label class="form-label required" for="password">Password</label>
                <form:password path="password"
                               id="password"
                               class="form-control"
                               placeholder="6-20 characters"
                               maxlength="20"/>
                <form:errors path="password" cssClass="field-error"/>
            </div>
            <!-- Password Confirm -->
            <div class="form-group">
                <label class="form-label required" for="passwordConfirm">Confirm Password</label>
                <form:password path="passwordConfirm"
                               id="passwordConfirm"
                               class="form-control"
                               placeholder="Re-enter password"
                               maxlength="20"/>
                <form:errors path="passwordConfirm" cssClass="field-error"/>
            </div>
        </div>
    </fieldset>

    <!-- ====================================================
         SECTION 2: Thông tin cá nhân
         ==================================================== -->
    <fieldset class="form-section">
        <legend class="section-title">&#128100; Personal Information</legend>

        <div class="form-row two-col">
            <!-- Last Name -->
            <div class="form-group">
                <label class="form-label required" for="lastName">Last Name</label>
                <form:input path="lastName"
                            id="lastName"
                            class="form-control"
                            placeholder="e.g. Tanaka"
                            maxlength="99"/>
                <form:errors path="lastName" cssClass="field-error"/>
            </div>
            <!-- First Name -->
            <div class="form-group">
                <label class="form-label required" for="firstName">First Name</label>
                <form:input path="firstName"
                            id="firstName"
                            class="form-control"
                            placeholder="e.g. Taro"
                            maxlength="99"/>
                <form:errors path="firstName" cssClass="field-error"/>
            </div>
        </div>

        <div class="form-row two-col">
            <!-- Last Name Kana -->
            <div class="form-group">
                <label class="form-label" for="lastNameKana">Last Name (Kana)</label>
                <form:input path="lastNameKana"
                            id="lastNameKana"
                            class="form-control"
                            placeholder="e.g. タナカ"
                            maxlength="99"/>
            </div>
            <!-- First Name Kana -->
            <div class="form-group">
                <label class="form-label" for="firstNameKana">First Name (Kana)</label>
                <form:input path="firstNameKana"
                            id="firstNameKana"
                            class="form-control"
                            placeholder="e.g. タロウ"
                            maxlength="99"/>
            </div>
        </div>

        <!-- Email -->
        <div class="form-row">
            <div class="form-group">
                <label class="form-label required" for="email">Email</label>
                <form:input path="email"
                            id="email"
                            type="email"
                            class="form-control"
                            placeholder="e.g. tanaka@company.com"
                            maxlength="99"/>
                <form:errors path="email" cssClass="field-error"/>
            </div>
        </div>

        <div class="form-row three-col">
            <!-- Out Telephone -->
            <div class="form-group">
                <label class="form-label" for="outTelephone">External Phone</label>
                <form:input path="outTelephone"
                            id="outTelephone"
                            class="form-control"
                            placeholder="03-XXXX-XXXX"
                            maxlength="15"/>
                <form:errors path="outTelephone" cssClass="field-error"/>
            </div>
            <!-- In Telephone -->
            <div class="form-group">
                <label class="form-label" for="inTelephone">Internal Phone</label>
                <form:input path="inTelephone"
                            id="inTelephone"
                            class="form-control"
                            placeholder="Extension no."
                            maxlength="15"/>
            </div>
            <!-- Cellular Phone -->
            <div class="form-group">
                <label class="form-label" for="cellularPhone">Mobile Phone</label>
                <form:input path="cellularPhone"
                            id="cellularPhone"
                            class="form-control"
                            placeholder="090-XXXX-XXXX"
                            maxlength="15"/>
            </div>
        </div>

        <!-- Cellular Mail -->
        <div class="form-row">
            <div class="form-group">
                <label class="form-label" for="cellularMail">Mobile Email</label>
                <form:input path="cellularMail"
                            id="cellularMail"
                            type="email"
                            class="form-control"
                            placeholder="mobile@carrier.com"
                            maxlength="99"/>
            </div>
        </div>

        <!-- Photo Upload -->
        <div class="form-row">
            <div class="form-group">
                <label class="form-label" for="photo">Profile Photo</label>
                <div class="photo-upload-wrapper">
                    <img id="photoPreview" src="${pageContext.request.contextPath}/resources/images/default-avatar.png"
                         alt="Preview" class="photo-preview"/>
                    <input type="file"
                           name="photo"
                           id="photo"
                           class="form-control-file"
                           accept="image/jpeg,image/png,image/gif"
                           onchange="previewPhoto(this)"/>
                    <small class="field-hint">JPG, PNG, GIF. Max 5MB.</small>
                </div>
            </div>
        </div>
    </fieldset>

    <!-- ====================================================
         SECTION 3: Phân loại (Department, Position, Admin)
         ==================================================== -->
    <fieldset class="form-section">
        <legend class="section-title">&#127970; Organization</legend>

        <div class="form-row two-col">
            <!-- Department (Listbox - chọn phòng ban) -->
            <div class="form-group">
                <label class="form-label required" for="postId">Department</label>
                <form:select path="postId"
                             id="postId"
                             class="form-control"
                             size="4">
                    <form:option value="" label="-- Select Department --"/>
                    <c:forEach var="post" items="${posts}">
                        <form:option value="${post.postId}">${post.postName}</form:option>
                    </c:forEach>
                </form:select>
                <form:errors path="postId" cssClass="field-error"/>
            </div>

            <!-- Position (Combobox) -->
            <div class="form-group">
                <label class="form-label required" for="positionId">Position</label>
                <form:select path="positionId"
                             id="positionId"
                             class="form-control">
                    <form:option value="" label="-- Select Position --"/>
                    <c:forEach var="pos" items="${positions}">
                        <form:option value="${pos.positionId}">${pos.positionName}</form:option>
                    </c:forEach>
                </form:select>
                <form:errors path="positionId" cssClass="field-error"/>
            </div>
        </div>

        <!-- Is Admin checkbox -->
        <div class="form-row">
            <div class="form-group form-group-check">
                <form:checkbox path="admin"
                               id="isAdmin"
                               class="form-check-input"/>
                <label class="form-check-label" for="isAdmin">
                    Grant Administrator Privileges
                </label>
            </div>
        </div>
    </fieldset>

    <!-- ====================================================
         FORM BUTTONS
         ==================================================== -->
    <div class="form-actions">
        <button type="submit" class="btn btn-primary btn-lg">
            &#128190; Save User
        </button>
        <button type="button" class="btn btn-secondary btn-lg"
                onclick="closeAddUserModal()">
            &#10005; Cancel
        </button>
    </div>

</form:form>
