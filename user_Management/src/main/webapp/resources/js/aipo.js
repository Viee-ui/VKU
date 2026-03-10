/**
 * aipo.js - AIPO User Management JavaScript
 *
 * Chứa các hàm:
 *   - Modal Add User (mở/đóng)
 *   - Bulk Actions (submit form với action khác nhau)
 *   - Tìm kiếm (doSearch, searchByDept)
 *   - Ajax: check login name tồn tại
 *   - Ajax: real-time search (tùy chọn)
 *   - Checkbox Select All / Deselect All
 *   - Photo preview khi upload
 */

$(document).ready(function () {

    /* ==========================================================
       Auto-close flash messages sau 4 giây
       ========================================================== */
    setTimeout(function () {
        $('.alert').fadeOut(500);
    }, 4000);

    /* ==========================================================
       Mở popup modal nếu có lỗi validation (showModal = true)
       Server set attribute này khi form submit thất bại
       ========================================================== */
    var hasErrors = $('[class="field-error"]').length > 0;
    if (hasErrors || $('[data-show-modal="true"]').length > 0) {
        openAddUserModal();
    }

    /* ==========================================================
       Gắn CSRF token vào tất cả Ajax request
       Bắt buộc khi dùng Spring Security
       ========================================================== */
    var csrfToken  = $('meta[name="_csrf"]').attr('content');
    var csrfHeader = $('meta[name="_csrf_header"]').attr('content');
    if (csrfToken && csrfHeader) {
        $.ajaxSetup({
            beforeSend: function (xhr) {
                xhr.setRequestHeader(csrfHeader, csrfToken);
            }
        });
    }
});


/* ============================================================
   MODAL - Add User Popup
   ============================================================ */

/**
 * Mở modal Add User
 */
function openAddUserModal() {
    $('#addUserModal').fadeIn(200);
    $('#modalBackdrop').fadeIn(200);
    $('body').css('overflow', 'hidden'); // Khóa scroll nền
}

/**
 * Đóng modal Add User và reset form
 */
function closeAddUserModal() {
    $('#addUserModal').fadeOut(200);
    $('#modalBackdrop').fadeOut(200);
    $('body').css('overflow', '');

    // Reset form về trạng thái ban đầu
    var form = document.getElementById('addUserForm');
    if (form) {
        form.reset();
        // Reset photo preview về ảnh mặc định
        var preview = document.getElementById('photoPreview');
        if (preview) {
            preview.src = contextPath + '/resources/images/default-avatar.png';
        }
        // Xóa thông báo check login name
        $('#loginNameCheck').text('').removeClass('text-success text-danger');
    }
}

/* Đóng modal khi nhấn Escape */
$(document).on('keydown', function (e) {
    if (e.key === 'Escape') {
        closeAddUserModal();
    }
});


/* ============================================================
   BULK ACTIONS - Remove / Enable / Disable
   ============================================================ */

/**
 * Submit form bulk action với action URL và xác nhận từ user
 * @param {string} actionUrl  - URL đích của form
 * @param {string} actionName - Tên hành động để hiển thị confirm
 */
function submitBulkAction(actionUrl, actionName) {
    // Kiểm tra đã chọn ít nhất 1 user chưa
    var checkedUsers = $('input.user-checkbox:checked');
    if (checkedUsers.length === 0) {
        alert('Please select at least one user to ' + actionName + '.');
        return;
    }

    // Xác nhận với user trước khi thực hiện
    var confirmMessages = {
        'remove':  'Are you sure you want to REMOVE ' + checkedUsers.length + ' selected user(s)? This cannot be undone.',
        'enable':  'Enable ' + checkedUsers.length + ' selected user(s)?',
        'disable': 'Disable ' + checkedUsers.length + ' selected user(s)?'
    };
    var msg = confirmMessages[actionName] || 'Are you sure?';
    if (!confirm(msg)) return;

    // Đổi action của form và submit
    var form = document.getElementById('mainForm');
    form.action = actionUrl;
    form.submit();
}


/* ============================================================
   SEARCH - Tìm kiếm user
   ============================================================ */

/**
 * Tìm kiếm user bằng keyword (submit form GET)
 * Gọi khi click nút Search
 */
function doSearch() {
    var keyword = $('#searchKeyword').val().trim();
    var postId  = $('#searchDept').val();

    // Build URL với tham số
    var url = contextPath + '/users';
    var params = [];
    if (keyword) params.push('keyword=' + encodeURIComponent(keyword));
    if (postId)  params.push('postId=' + postId);
    if (params.length > 0) url += '?' + params.join('&');

    window.location.href = url;
}

/**
 * Lọc theo phòng ban khi thay đổi dropdown
 * Tự động submit không cần bấm nút
 */
function searchByDept() {
    doSearch();
}

/* Hỗ trợ nhấn Enter trong ô tìm kiếm */
$('#searchKeyword').on('keypress', function (e) {
    if (e.which === 13) doSearch();
});


/* ============================================================
   AJAX - Kiểm tra Login Name tồn tại
   Gọi khi user blur (rời khỏi) ô login name
   ============================================================ */

/**
 * Kiểm tra login name đã tồn tại chưa bằng Ajax
 * @param {string} loginName - Giá trị cần kiểm tra
 */
function checkLoginNameAsync(loginName) {
    if (!loginName || loginName.trim().length < 3) return;

    var $hint = $('#loginNameCheck');
    $hint.text('Checking...').css('color', '#6b7280');

    $.ajax({
        url:      contextPath + '/users/ajax/check-login',
        method:   'GET',
        data:     { loginName: loginName.trim() },
        dataType: 'json',
        success: function (response) {
            if (response.exists) {
                $hint.text('✗ This login name is already taken.')
                     .css('color', '#dc2626');
            } else {
                $hint.text('✓ Login name is available.')
                     .css('color', '#16a34a');
            }
        },
        error: function () {
            $hint.text('').css('color', '');
        }
    });
}


/* ============================================================
   CHECKBOX - Select All / Deselect All
   ============================================================ */

/**
 * Toggle tất cả checkbox theo trạng thái của #checkAll
 * @param {HTMLElement} masterCheckbox - Checkbox "Select All"
 */
function toggleAll(masterCheckbox) {
    $('input.user-checkbox').prop('checked', masterCheckbox.checked);
}

/* Cập nhật trạng thái #checkAll khi user check/uncheck từng dòng */
$(document).on('change', '.user-checkbox', function () {
    var total   = $('.user-checkbox').length;
    var checked = $('.user-checkbox:checked').length;
    $('#checkAll').prop('indeterminate', checked > 0 && checked < total);
    $('#checkAll').prop('checked', checked === total);
});


/* ============================================================
   PHOTO PREVIEW - Xem trước ảnh trước khi upload
   ============================================================ */

/**
 * Hiển thị preview ảnh khi user chọn file
 * @param {HTMLInputElement} input - Input file element
 */
function previewPhoto(input) {
    if (!input.files || !input.files[0]) return;

    var file = input.files[0];

    // Kiểm tra định dạng cho phép
    var allowedTypes = ['image/jpeg', 'image/png', 'image/gif'];
    if (!allowedTypes.includes(file.type)) {
        alert('Please select a JPG, PNG, or GIF image.');
        input.value = '';
        return;
    }

    // Kiểm tra kích thước tối đa 5MB
    var maxSize = 5 * 1024 * 1024;
    if (file.size > maxSize) {
        alert('Image size must not exceed 5MB.');
        input.value = '';
        return;
    }

    // Hiển thị preview bằng FileReader
    var reader = new FileReader();
    reader.onload = function (e) {
        $('#photoPreview').attr('src', e.target.result);
    };
    reader.readAsDataURL(file);
}


/* ============================================================
   CHANGE - Mở form edit user đã chọn
   ============================================================ */

/**
 * Mở form edit cho 1 user được chọn (nút Change)
 * Chỉ cho phép chọn đúng 1 user
 */
function changeSingleSelected() {
    var checked = $('input.user-checkbox:checked');
    if (checked.length === 0) {
        alert('Please select one user to change.');
        return;
    }
    if (checked.length > 1) {
        alert('Please select only one user to change at a time.');
        return;
    }
    var userId = checked.first().val();
    openEditUser(userId);
}

/**
 * Mở form edit cho user theo ID
 * @param {number} userId - ID của user cần edit
 */
function openEditUser(userId) {
    // TODO: Load form edit user vào modal (tương tự Add User)
    // Hiện tại chỉ redirect sang trang edit riêng
    window.location.href = contextPath + '/users/edit/' + userId;
}


/* ============================================================
   CONTEXT PATH - Helper
   Lấy context path từ thẻ <base> hoặc mặc định là ''
   ============================================================ */
var contextPath = $('base').attr('href') || '';
// Loại bỏ dấu / cuối nếu có
if (contextPath.endsWith('/')) {
    contextPath = contextPath.slice(0, -1);
}
