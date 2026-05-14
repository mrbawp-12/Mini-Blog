<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="MiniBlog | Chi tiet bai viet" />
<%@ include file="/WEB-INF/webview/head.jspf" %>
<%@ include file="/WEB-INF/webview/navbar.jspf" %>

<main class="container py-4 py-lg-5">
    <article class="admin-shell p-4 p-lg-5">
        <div class="d-flex flex-wrap gap-2 mb-3">
            <span class="badge text-bg-primary"><c:out value="${post.categoryName}" /></span>
            <span class="badge text-bg-secondary"><c:out value="${post.status}" /></span>
        </div>

        <h1 class="display-6 fw-bold mb-3"><c:out value="${post.title}" /></h1>

        <div class="post-meta mb-4">
            Tac gia <c:out value="${post.authorUsername}" />
            <c:if test="${not empty post.publishedAt}">
                | <fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy HH:mm" />
            </c:if>
        </div>

        <p class="lead post-summary"><c:out value="${post.summary}" /></p>
        <hr>
        <div class="post-content"><c:out value="${post.content}" /></div>

        <div class="mt-4">
            <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/home">Quay lai danh sach</a>
        </div>
    </article>
</main>

<%@ include file="/WEB-INF/webview/footer.jspf" %>