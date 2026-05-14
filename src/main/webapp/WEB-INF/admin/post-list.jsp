<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="MiniBlog | Quan tri bai viet" />
<%@ include file="/WEB-INF/webview/head.jspf" %>
<%@ include file="/WEB-INF/webview/navbar.jspf" %>

<main class="container py-4 py-lg-5">
  <section class="admin-shell p-4">
    <div class="d-flex flex-column flex-lg-row justify-content-between align-items-lg-center gap-3 mb-4">
      <div>
        <h1 class="h3 mb-1">Quan ly bai viet</h1>
        <p class="text-secondary mb-0">CRUD, tim kiem trong khu vuc admin.</p>
      </div>
      <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/posts/create">+ Tao bai viet</a>
    </div>

    <%@ include file="/WEB-INF/webview/flash.jspf" %>

    <form class="row g-3 mb-4" action="${pageContext.request.contextPath}/admin/posts" method="get">
      <div class="col-md-9">
        <input type="text" name="keyword" class="form-control" value="${fn:escapeXml(keyword)}" placeholder="Tim theo tieu de hoac tom tat...">
      </div>
      <div class="col-md-3 d-grid">
        <button class="btn btn-outline-primary" type="submit">Tim kiem</button>
      </div>
    </form>

    <div class="table-responsive">
      <table class="table table-hover align-middle">
        <thead>
        <tr>
          <th>ID</th>
          <th>Tieu de</th>
          <th>Chuyen muc</th>
          <th>Trang thai</th>
          <th>Ngay dang</th>
          <th class="text-end">Hanh dong</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="post" items="${posts}">
          <tr>
            <td><c:out value="${post.id}" /></td>
            <td>
              <div class="fw-semibold"><c:out value="${post.title}" /></div>
              <div class="small text-secondary">Slug: <c:out value="${post.slug}" /></div>
            </td>
            <td><c:out value="${post.categoryName}" /></td>
            <td>
              <span class="badge ${post.status == 'Da dang' ? 'text-bg-success' : 'text-bg-warning'}"><c:out value="${post.status}" /></span>
            </td>
            <td>
              <c:choose>
                <c:when test="${not empty post.publishedAt}">
                  <fmt:formatDate value="${post.publishedAt}" pattern="dd/MM/yyyy HH:mm" />
                </c:when>
                <c:otherwise>Chua dang</c:otherwise>
              </c:choose>
            </td>
            <td class="text-end">
              <div class="d-flex justify-content-end gap-2 flex-wrap">
                <c:if test="${post.status == 'Da dang'}">
                  <a class="btn btn-sm btn-outline-secondary" href="${pageContext.request.contextPath}/post?slug=${fn:escapeXml(post.slug)}">Xem</a>
                </c:if>
                <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/admin/posts/edit?id=${post.id}">Sua</a>
                <form action="${pageContext.request.contextPath}/admin/posts/delete" method="post" class="m-0">
                  <input type="hidden" name="_csrf" value="${csrfToken}">
                  <input type="hidden" name="id" value="${post.id}">
                  <button class="btn btn-sm btn-outline-danger" type="submit" onclick="return confirm('Ban chac chan muon xoa bai viet nay?');">Xoa</button>
                </form>
              </div>
            </td>
          </tr>
        </c:forEach>
        <c:if test="${empty posts}">
          <tr>
            <td colspan="6" class="text-center text-secondary py-4">Khong co bai viet nao.</td>
          </tr>
        </c:if>
        </tbody>
      </table>
    </div>

    <c:if test="${totalPages > 1}">
      <nav class="mt-4">
        <ul class="pagination justify-content-center flex-wrap">
          <c:forEach begin="1" end="${totalPages}" var="pageNumber">
            <c:url var="pageUrl" value="/admin/posts">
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
  </section>
</main>

<%@ include file="/WEB-INF/webview/footer.jspf" %>