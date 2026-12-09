<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html><html lang="vi"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title><c:out value="${tenChucNang}"/> — VictorSport</title><link rel="icon" href="/logo/favicon-victorsport.svg">
<link rel="stylesheet" href="/css/victorsport.css?v=20261107-balanced"><link rel="stylesheet" href="/css/quan-ly-san-pham.css?v=20261112-gender-20261107-balanced">
<link rel="stylesheet" href="/css/giao-dien-chung.css?v=20261107-readable"><link rel="stylesheet" href="/css/admin-theme.css?v=20261112-jsp-3"></head><body class="admin-page"><div class="app-shell"><jsp:include page="/WEB-INF/view/admin/layout/sidebar.jsp"/><div class="main-area">
<%@ include file="/WEB-INF/view/admin/layout/promotion-header.jsp" %><main class="content-layout">
<section class="panel"><div class="panel-header"><h2>Danh sách phiếu giảm tiền hàng</h2><c:if test="${not chiXem}"><a class="button" href="/quan-ly/phieu-giam-gia/them">+ Thêm phiếu giảm tiền hàng</a></c:if></div><div class="panel-body">
<c:if test="${not empty error}"><div class="alert error" role="alert" data-vs-flash="error"><c:out value="${error}"/></div></c:if>
<c:if test="${not empty success}"><div class="alert success" role="status" data-vs-flash="success"><c:out value="${success}"/></div></c:if>
<form method="get" class="product-admin-filters">
<div class="field"><label for="tuKhoa">Tìm theo tên hoặc mã phiếu</label><input class="input" id="tuKhoa" name="tuKhoa" placeholder="Nhập tên hoặc mã phiếu" value='<c:out value="${tuKhoa}"/>'></div>
<div class="field"><label for="trangThai">Trạng thái</label><select class="select" id="trangThai" name="trangThai"><option value="">Tất cả trạng thái</option><option value="1" ${trangThai == '1' ? 'selected' : ''}>Đang áp dụng</option><option value="0" ${trangThai == '0' ? 'selected' : ''}>Ngừng áp dụng</option><option value="3" ${trangThai == '3' ? 'selected' : ''}>Sắp mở</option><option value="2" ${trangThai == '2' ? 'selected' : ''}>Hết hạn</option></select></div>
<div class="field"><label for="kieuGiam">Hình thức giảm</label><select class="select" id="kieuGiam" name="kieuGiam"><option value="">Tất cả hình thức</option><option value="TIEN" ${kieuGiam == 'TIEN' ? 'selected' : ''}>Giảm số tiền (đ)</option><option value="PHAN_TRAM" ${kieuGiam == 'PHAN_TRAM' ? 'selected' : ''}>Giảm theo phần trăm (%)</option></select></div>
<div class="field"><label for="tuNgay">Thời gian áp dụng từ</label><input class="input" type="date" id="tuNgay" name="tuNgay" value="<c:out value='${tuNgay}'/>"></div>
<div class="field"><label for="denNgay">Đến ngày</label><input class="input" type="date" id="denNgay" name="denNgay" value="<c:out value='${denNgay}'/>"></div>
<div class="product-admin-actions"><button class="button">Tìm kiếm / Lọc</button><a class="button secondary" href="${duongDanDanhSach}">Xóa bộ lọc</a></div></form>
<div class="product-admin-table"><table class="table"><thead><tr><th scope="col" class="table-stt">STT</th><th>Mã / Tên</th><th>Giá trị giảm</th><th>Thời gian</th><th>Lượt còn lại</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>
<c:forEach items="${danhSach}" var="u" varStatus="st"><tr><td class="table-stt">${st.count}</td><td><strong><c:out value="${u.ten_phieu_giam_gia}"/></strong><div class="muted"><c:out value="${u.ma_phieu_giam_gia}"/></div><span class="product-admin-tag">Phiếu giảm tiền hàng</span></td>
<td><fmt:formatNumber value="${u.gia_tri_giam_gia}" maxFractionDigits="2"/> ${u.loai_phieu_giam_gia ? 'đ' : '%'}</td><td><c:out value="${u.ngay_bat_dau}"/><div class="muted">đến <c:out value="${u.ngay_ket_thuc}"/></div></td>
<td><c:out value="${u.so_luong_su_dung}"/></td><td><span class="product-admin-tag ${u.het_han ? 'expired' : (u.sap_mo ? 'upcoming' : (u.trang_thai ? '' : 'off'))}"><c:out value="${u.ten_trang_thai}"/></span></td>
<td><div class="product-admin-actions"><a class="button secondary" href="/quan-ly/phieu-giam-gia/${u.id}">${chiXem ? 'Xem chi tiết' : 'Chi tiết / Sửa'}</a>
<c:if test="${not chiXem and u.trang_thai and not u.het_han}"><form method="post" action="/quan-ly/phieu-giam-gia/${u.id}/ngung" data-vs-confirm="Bạn muốn ngừng áp dụng phiếu giảm giá này? Khách hàng sẽ không thể chọn phiếu cho đơn hàng mới." data-vs-title="Ngừng phiếu giảm giá" data-vs-button="Ngừng áp dụng" data-vs-tone="danger"><button class="button danger">Ngừng áp dụng</button></form></c:if></div></td></tr></c:forEach>
<c:if test="${empty danhSach}"><tr><td colspan="7">Không có phiếu giảm giá phù hợp.</td></tr></c:if></tbody></table></div>
</div></section></main></div></div></body></html>
