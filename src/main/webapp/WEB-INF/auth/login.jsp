<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="MiniBlog | Dang nhap" />
<%@ include file="/WEB-INF/webview/head.jspf" %>

<main class="container py-5">
    <div class="card login-card mx-auto p-4 p-lg-5">
        <div class="text-center mb-4">
            <h1 class="h3 mb-2">Dang nhap vao tai khoan</h1>
            <p class="text-secondary mb-0">Admin duoc chinh sua bai viet, user duoc dang nhap de doc noi dung.</p>
        </div>

        <%--    Hien thi thong bao loi - thanh cong    --%>
        <%@ include file="/WEB-INF/webview/flash.jspf" %>

        <%--  Form gui du lieu dang nhap ve servlet /login bang POST.  --%>
        <form action="${pageContext.request.contextPath}/login" method="post">
            <%-- CSRF token giup ngan submit form gia mao tu website khac. --%>
            <input type="hidden" name="_csrf" value="${csrfToken}">

            <div class="mb-3">
                <label class="form-label">Ten dang nhap</label>
                <%-- giữ lại username khi tên đăng nhập hoặc mật khẩu sai --%>
                <input type="text" name="username" class="form-control" value="${fn:escapeXml(param.username)}" required>
            </div>

            <div class="mb-4">
                <label class="form-label">Mat khau</label>
                <input type="password" name="password" class="form-control" required>
            </div>

            <button class="btn btn-primary w-100" type="submit">Dang nhap</button>
        </form>

        <div class="mt-4 small text-secondary">
            Tai khoan mau: <strong>admin</strong> / <strong>admin123</strong>
        </div>
    </div>
</main>

<%@ include file="/WEB-INF/webview/footer.jspf" %>