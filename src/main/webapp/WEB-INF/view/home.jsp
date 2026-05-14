<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="MiniBlog | Trang chu" />
<%@ include file="/WEB-INF/webview/head.jspf" %>
<%@ include file="/WEB-INF/webview/navbar.jspf" %>

<main class="container py-4 py-lg-5">
    <section class="hero-card p-4 p-lg-5 mb-4">
        <div class="row align-items-center g-4">
            <div class="col-lg-7">
                <h1 class="display-6 fw-bold mb-3">Blog tin tuc: Trang chu</h1>
                <p class="mb-0 text-white-50">
                    Giao dien uu tien doc bai viet nhanh, tim kiem tieu de
                </p>
            </div>
            <div class="col-lg-5">
                <form action="${pageContext.request.contextPath}/home" method="get" class="bg-white rounded-4 p-3">
                    <label class="form-label text-dark fw-semibold">Tim bai viet</label>
                    <div class="input-group">
                        <input type="text" name="keyword" class="form-control" value="${fn:escapeXml(keyword)}" placeholder="Nhap tieu de hoac tom tat...">
                        <button class="btn btn-primary" type="submit">Tim</button>
                    </div>
                </form>
            </div>
        </div>
    </section>

    <%@ include file="/WEB-INF/webview/flash.jspf" %>

    <section class="row g-4">
        <c:choose>
            <c:when test="${empty posts}">
                <div class="col-12">
                    <div class="alert alert-secondary">Chua co bai viet nao phu hop voi tu khoa tim kiem.</div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="post" items="${posts}">
                    <div class="col-12">
                        <article class="card post-card p-4">
                            <div class="d-flex flex-wrap gap-2 mb-2">
                                <span class="badge text-bg-primary"><c:out value="${post.categoryName}" /></span>
                                <span class="badge text-bg-secondary"><c:out value="${post.status}" /></span>
                            </div>
                            <h2 class="h3 mb-2">
                                <a class="text-decoration-none" href="${pageContext.request.contextPath}/post?slug=${fn:escapeXml(post.slug)}"><c:out value="${post.title}" /></a>
                            </h2>
                            <div class="post-meta mb-3">
                                Tac gia <c:out value="${post.authorUsername}" />
                                <c:if test="${not empty post.publishedAt}">
                                    | <fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy HH:mm" />
                                </c:if>
                            </div>
                            <p class="post-summary mb-3"><c:out value="${post.summary}" /></p>
                            <div class="post-content post-content-preview mb-3"><c:out value="${post.content}" /></div>
                            <div>
                                <a class="btn btn-outline-primary" href="${pageContext.request.contextPath}/post?slug=${fn:escapeXml(post.slug)}">Doc tiep</a>
                            </div>
                        </article>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <c:if test="${totalPages > 1}">
        <nav class="mt-4">
            <ul class="pagination justify-content-center flex-wrap">
                <c:forEach begin="1" end="${totalPages}" var="pageNumber">
                    <c:url var="pageUrl" value="/home">
                        <c:param name="page" value="${pageNumber}" />
                        <c:param name="keyword" value="${keyword}" />
                    </c:url>
                    <li class="page-item ${pageNumber == currentPage ? 'active' : ''}">
                        <a class="page-link" href="${pageUrl}">${pageNumber}</a>
                    </li>
                </c:forEach>
            </ul>
        </nav>
    </c:if>
</main>

<%@ include file="/WEB-INF/webview/footer.jspf" %>