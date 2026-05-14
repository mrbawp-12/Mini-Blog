<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="isEdit" value="${not empty post.id and post.id > 0}" />
<c:set var="pageTitle" value="MiniBlog | ${isEdit ? 'Sua bai viet' : 'Tao bai viet'}" />
<%@ include file="/WEB-INF/webview/head.jspf" %>
<%@ include file="/WEB-INF/webview/navbar.jspf" %>

<main class="container py-4 py-lg-5">
    <section class="admin-shell p-4">
        <div class="mb-4">
            <h1 class="h3 mb-1">${isEdit ? 'Cap nhat bai viet' : 'Tao bai viet moi'}</h1>
            <p class="text-secondary mb-0">Sau khi tao xong se tra ve trang chu.</p>
        </div>

        <%@ include file="/WEB-INF/webview/flash.jspf" %>

        <form action="${pageContext.request.contextPath}${isEdit ? '/admin/posts/edit' : '/admin/posts/create'}" method="post">
            <input type="hidden" name="_csrf" value="${csrfToken}">
            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${post.id}">
            </c:if>

            <div class="row g-3">
                <div class="col-12">
                    <label class="form-label">Tieu de</label>
                    <input type="text" name="title" class="form-control" value="${fn:escapeXml(post.title)}" required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Chuyen muc</label>
                    <select name="categoryId" class="form-select" required>
                        <option value="">Chon chuyen muc</option>
                        <c:forEach var="category" items="${categories}">
                            <option value="${category.id}" ${category.id == post.categoryId ? 'selected' : ''}><c:out value="${category.name}" /></option>
                        </c:forEach>
                    </select>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Trang thai</label>
                    <select name="status" class="form-select" required>
                        <option value="Ban nhap" ${post.status == 'Bản nháp' || empty post.status ? 'selected' : ''}>DRAFT</option>
                        <option value="Da dang" ${post.status == 'Đã đăng' ? 'selected' : ''}>PUBLISHED</option>
                    </select>
                </div>

                <div class="col-12">
                    <label class="form-label">Tom tat ngan</label>
                    <textarea name="summary" class="form-control" rows="3" required><c:out value="${post.summary}" /></textarea>
                </div>

                <div class="col-12">
                    <label class="form-label">Noi dung</label>
                    <textarea name="content" class="form-control" rows="12" required><c:out value="${post.content}" /></textarea>
                </div>

                <div class="col-12 d-flex gap-2 flex-wrap">
                    <button class="btn btn-primary" type="submit">${isEdit ? 'Luu thay doi' : 'Tao bai viet'}</button>
                    <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/admin/posts">Quay lai</a>
                </div>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/webview/footer.jspf" %>