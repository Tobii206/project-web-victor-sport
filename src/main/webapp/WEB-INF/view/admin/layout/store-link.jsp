<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:if test="${currentUser.xuLyDonHang}"><jsp:include page="/WEB-INF/view/layout/notification-bell.jsp"><jsp:param name="kenhChuong" value="${currentUser.quanLy ? 'admin' : 'noi-bo'}"/></jsp:include></c:if>
<a class="button secondary admin-store-link" href="/" title="Về trang bán hàng online">
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M4 8h16v13H4zM8 8V6a4 4 0 0 1 8 0v2"/></svg>
    <span>Trang bán hàng</span>
</a>
