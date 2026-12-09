<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <link rel="icon" type="image/svg+xml" href="/logo/favicon-victorsport.svg?v=1">
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý hóa đơn - Victor Sport</title>
    <link rel="stylesheet" href="/css/victorsport.css?v=20261107-balanced">
    <link rel="stylesheet" href="/css/san-pham-da-doi.css?v=20261127-exchange-history">
    <link rel="stylesheet" href="/css/chi-tiet-hoa-don.css?v=20261109-customer-dialog">
<link rel="stylesheet" href="/css/in-hoa-don.css?v=20261114-balanced-a4"><link rel="stylesheet" href="/css/giao-dien-chung.css?v=20261107-readable"><link rel="stylesheet" href="/css/admin-theme.css?v=20261112-jsp-3"><link rel="stylesheet" href="/css/chinh-sua-don-hang.css?v=20261127-premium"><style>.invoice-bottom>.invoice-history{min-width:0;padding:0}.invoice-history-collapse{overflow:visible}.invoice-history-scroll{box-sizing:border-box;max-height:320px;overflow-y:auto;overscroll-behavior:contain;scrollbar-width:thin;padding:5px 14px 8px 5px}.invoice-history-scroll:focus-visible{outline:2px solid #e86620;outline-offset:-2px}.invoice-history-collapse>summary{display:flex;align-items:center;justify-content:space-between;gap:16px;cursor:pointer;list-style:none;padding:12px 14px;border:1px solid #e2e9f3;border-radius:12px;background:#f7f9fc;color:#142d50}.invoice-history-collapse>summary::-webkit-details-marker{display:none}.invoice-history-collapse>summary h3{margin:0}.invoice-history-collapse>summary:focus-visible{outline:2px solid #e86620;outline-offset:3px}.invoice-history-chevron{flex-shrink:0;transition:transform .2s ease}.invoice-history-collapse[open]>summary .invoice-history-chevron{transform:rotate(180deg)}.invoice-history-collapse[open]>summary{margin-bottom:22px}@media(prefers-reduced-motion:reduce){.invoice-history-chevron{transition:none}}.invoice-history-actor{display:flex;align-items:center;flex-wrap:wrap;gap:7px;margin:10px 0 2px;font-size:12px;color:#526b88;line-height:1.6}.invoice-history-role{background:#eef3f9;border:1px solid #dfe7f1;border-radius:6px;padding:2px 8px;font-weight:600;white-space:nowrap}</style></head>
<body class="admin-page">
<div class="app-shell">
    <jsp:include page="/WEB-INF/view/admin/layout/sidebar.jsp"/>
    <div class="main-area">
        <header class="topbar">
            <div class="topbar-heading">
                <jsp:include page="/WEB-INF/view/admin/layout/menu-toggle.jsp"/>
                <div>
                    <h1>Quản lý hóa đơn</h1>
                    <div class="muted">Victor Sport</div>
                </div>
            </div>
            <div class="topbar-user">
                <jsp:include page="/WEB-INF/view/admin/layout/store-link.jsp"/>
                <a class="admin-user-chip" href="/tai-khoan" title="Thông tin tài khoản"><span class="admin-user-avatar" aria-hidden="true"><c:out value="${empty currentUser.hoTen ? 'V' : currentUser.hoTen.substring(0,1)}"/></span><span class="admin-user-name"><c:out value="${currentUser.hoTen}"/></span></a>
                <form method="post" action="/logout">
                    <button class="button secondary" type="submit">Đăng xuất</button>
                </form>
            </div>
        </header>
        <main class="content-layout invoice-detail" data-hoa-don-da-thanh-toan="${hoaDon.da_thanh_toan}" data-ma-hoa-don="${hoaDon.id}"><div class="invoice-print-brand"><img class="invoice-print-logo" src="/logo/logo-nobackgroud.png" alt="VictorSport" width="210" height="64"><span>Cầu Giấy, Hà Nội · 0325327602</span></div>
            <section class="panel">
                <div class="panel-header">
                    <div><span class="invoice-caption">CHI TIẾT HÓA ĐƠN</span><h2><c:out value="${hoaDon.ma_hoa_don}"/></h2></div>
                    <a class="button secondary" href="/quan-ly/hoa-don">Quay lại danh sách</a>
                </div>
                <div class="panel-body">
                    <c:if test="${not empty error}"><div class="alert error" role="alert" data-vs-flash="error"><c:out value="${error}"/></div></c:if>
                    <c:if test="${not empty success}"><div class="alert success" role="status" data-vs-flash="success"><c:out value="${success}"/></div></c:if>
                    <div class="invoice-toolbar invoice-no-print">
                        <span class="invoice-status invoice-status-${hoaDon.trang_thai_hien_tai}"><span aria-hidden="true">●</span> <c:out value="${hoaDon.ten_trang_thai}"/></span>
                        <div class="invoice-actions"><c:if test="${hoaDon.da_thanh_toan}"><button type="button" class="button secondary" onclick="window.print()">In / Lưu PDF</button></c:if>
<c:if test="${currentUser.xuLyDonHang and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.phuong_thuc == 'COD' and hoaDon.trang_thai_hien_tai == 1}">
<form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/xac-nhan-don-cod" data-xac-nhan-thanh-toan data-tieu-de="Xác nhận đơn COD" data-nhan-xac-nhan="Xác nhận đơn" data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-nhan-phuong-thuc="Trạng thái" data-phuong-thuc="Đã xác nhận đơn" data-noi-dung="Xác nhận đơn COD để chuyển sang bước chuẩn bị hàng."><input type="hidden" name="quayLai" value="chi-tiet"><button class="button">Xác nhận đơn COD</button></form></c:if>


                    <c:if test="${currentUser.xuLyDonHang and (hoaDon.vnpay or hoaDon.qr_demo) and hoaDon.trang_thai_hien_tai == 1}">
                        <c:choose>
                            <c:when test="${hoaDon.da_thanh_toan}"><form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/xac-nhan-thanh-toan" data-xac-nhan-thanh-toan data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-tieu-de="Xác nhận đơn hàng" data-nhan-xac-nhan="Xác nhận đơn" data-phuong-thuc="${hoaDon.qr_demo ? 'QR đã xác nhận thanh toán' : 'VNPAY Sandbox đã thanh toán'}" data-noi-dung="Hệ thống đã ghi nhận thanh toán thử nghiệm. Xác nhận tiếp nhận đơn để chuẩn bị hàng."><input type="hidden" name="quayLai" value="chi-tiet"><button class="button" type="submit">Xác nhận đơn hàng</button></form></c:when>
                            <c:otherwise><p class="muted">Chờ hệ thống xác nhận thanh toán tự động.</p></c:otherwise>
                        </c:choose>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.phuong_thuc != 'COD' and not hoaDon.vnpay and not hoaDon.qr_demo and hoaDon.trang_thai_hien_tai == 1}">
                        <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/xac-nhan-thanh-toan" class="invoice-actions" data-xac-nhan-thanh-toan data-ma-hoa-don="<c:out value='${hoaDon.ma_hoa_don}'/>" data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-nhan-phuong-thuc="Trạng thái" data-tieu-de="Xác nhận thanh toán" data-phuong-thuc="Đã xác nhận đơn" data-noi-dung="Kiểm tra khoản chuyển khoản để xác nhận thanh toán và đơn hàng. Đơn sẽ chuyển sang chờ chuẩn bị.">
                            <button class="button" type="submit">${hoaDon.vnpay ? 'Xác nhận đơn hàng' : 'Xác nhận thanh toán'}</button>
                        </form>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai == 2}">
                        <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/chuan-bi" class="invoice-actions" data-xac-nhan-thanh-toan data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-tieu-de="Bắt đầu chuẩn bị hàng" data-nhan-phuong-thuc="Trạng thái" data-phuong-thuc="Đang chuẩn bị hàng" data-noi-dung="Xác nhận cửa hàng bắt đầu lấy và đóng gói sản phẩm.">
                            <button class="button" type="submit">Bắt đầu chuẩn bị</button>
                        </form>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai == 3}">
                        <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/gui-hang" data-vs-confirm="Xác nhận bàn giao hàng cho shipper? Hệ thống sẽ tự tạo mã vận đơn GHN cho đơn giao qua GHN." data-vs-title="Xác nhận gửi hàng"><button class="button" type="submit">Gửi hàng</button></form>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and (hoaDon.loai_don == 0 or hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai == 1 and not hoaDon.da_thanh_toan}">
                        <form class="invoice-actions" method="post" action="/quan-ly/hoa-don/${hoaDon.id}/huy" data-xac-nhan-thanh-toan data-ma-hoa-don="<c:out value='${hoaDon.ma_hoa_don}'/>" data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-tieu-de="Hủy hóa đơn" data-nhan-xac-nhan="Hủy hóa đơn" data-nhan-phuong-thuc="Trạng thái" data-phuong-thuc="Đã hủy" data-noi-dung="Bạn có chắc muốn hủy hóa đơn này? Số lượng sản phẩm sẽ được hoàn lại tồn kho.">
                            <button class="button danger" type="submit">Hủy hóa đơn</button>
                        </form>
                    </c:if>
                        <c:if test="${currentUser.xuLyDonHang and (empty hoaDon.id_khach_hang or hoaDon.loai_don == 2) and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai == 4}">
                            <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/giao-khach-vang-lai" data-xac-nhan-thanh-toan data-tong-tien="${hoaDon.tong_tien_sau_giam}" data-tieu-de="Xác nhận khách đã nhận hàng" data-nhan-xac-nhan="Xác nhận đã nhận hàng" data-nhan-phuong-thuc="Trạng thái" data-phuong-thuc="Đã nhận hàng" data-noi-dung="Xác nhận khi khách đã nhận đủ hàng. Với đơn COD online, xác nhận đồng thời ghi nhận đã trả đủ tiền."><button class="button" type="submit">Xác nhận khách đã nhận hàng</button></form>
                        </c:if>
                        </div>
                    </div>
                    <c:if test="${(hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai == 5}">
                        <div class="alert success invoice-no-print">Đơn đã giao thành công. Trạng thái đơn hàng đã được khóa.</div>
                    </c:if>
                    <c:if test="${currentUser.banHangTaiQuay and hoaDon.trang_thai_hien_tai == 0 and (hoaDon.loai_don == 0 or hoaDon.loai_don == 2) and hoaDon.id_nhan_vien == currentUser.id}">
                        <div class="invoice-actions">
                            <form method="post" action="/pos/don-cho/mo">
                                <input type="hidden" name="idDonCho" value="${hoaDon.id}">
                                <button class="button" type="submit">Tiếp tục bán</button>
                            </form>
                            <form method="post" action="/pos/don-cho/huy">
                                <input type="hidden" name="idDonCho" value="${hoaDon.id}">
                                <input type="hidden" name="quayLai" value="hoa-don">
                                <button class="button danger" type="submit">Hủy đơn chờ</button>
                            </form>
                        </div>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and hoaDon.trang_thai_hien_tai == 5}"><p class="invoice-no-print"><a class="button secondary" href="/quan-ly/tra-hang/don/${hoaDon.id}">Trả hàng / hoàn tiền</a></p></c:if><c:if test="${hoaDon.tong_tien_da_hoan > 0}"><p><strong>Đã hoàn tiền:</strong> <fmt:formatNumber value="${hoaDon.tong_tien_da_hoan}" maxFractionDigits="2"/> đ</p></c:if>
                    <p><strong>Phương thức:</strong> <c:out value="${hoaDon.phuong_thuc}"/> · <strong>Thanh toán:</strong> ${hoaDon.da_thanh_toan ? 'Đã thanh toán' : 'Chưa thanh toán'}</p>
<c:if test="${not empty hoaDon.vanDonGhn.ma_van_don}"><p><strong>Mã vận đơn:</strong> <c:out value="${hoaDon.vanDonGhn.ma_van_don}"/></p></c:if>
<div class="invoice-info">
                        <div class="invoice-info-card">
                            <h3>Thông tin khách hàng</h3>
                            <p><strong>Khách hàng:</strong> <c:out value="${hoaDon.ten_khach_hang}"/></p>
                            <p><strong>Số điện thoại:</strong>
                                <c:choose>
                                    <c:when test="${empty hoaDon.so_dien_thoai_khach_hang or hoaDon.so_dien_thoai_khach_hang == '0000000000'}">Không có</c:when>
                                    <c:otherwise><c:out value="${hoaDon.so_dien_thoai_khach_hang}"/></c:otherwise>
                                </c:choose>
                            </p>
                            <p><strong>Email:</strong>
                                <c:choose>
                                    <c:when test="${empty hoaDon.email_hien_thi or hoaDon.email_hien_thi == 'khachvanglai@gmail.com'}">Không có</c:when>
                                    <c:otherwise><c:out value="${hoaDon.email_hien_thi}"/></c:otherwise>
                                </c:choose>
                            </p>
                            <p><strong>Địa chỉ:</strong> <c:out value="${hoaDon.dia_chi_khach_hang}"/></p>
                            <c:if test="${currentUser.quanLy and (hoaDon.loai_don == 1 or hoaDon.loai_don == 2) and hoaDon.trang_thai_hien_tai ge 1 and hoaDon.trang_thai_hien_tai lt 4 and empty hoaDon.vanDonGhn.ma_van_don}">
                                <div class="invoice-edit-address invoice-no-print">
                                    <button class="button secondary" type="button" id="moSuaNhanHang" aria-haspopup="dialog" aria-controls="suaNhanHangHoaDon">Sửa thông tin nhận hàng</button>
                                </div>
                                <dialog id="suaNhanHangHoaDon" class="invoice-address-dialog invoice-no-print" aria-labelledby="tieuDeSuaNhanHang">
                                    <h2 id="tieuDeSuaNhanHang">Sửa thông tin nhận hàng</h2>
                                    <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/dia-chi">
                                        <div class="field"><label for="hoaDonTenNhan">Người nhận</label><input class="input" id="hoaDonTenNhan" name="ten" maxlength="100" value="<c:out value='${hoaDon.ten_khach_hang}'/>" required autofocus></div>
                                        <div class="field"><label for="hoaDonSdtNhan">Điện thoại</label><input class="input" id="hoaDonSdtNhan" name="sdt" type="tel" maxlength="10" pattern="0[0-9]{9}" value="<c:out value='${hoaDon.so_dien_thoai_khach_hang}'/>" required></div>
                                        <c:if test="${not empty hoaDon.vanDonGhn}">
                                            <p class="muted">Khu vực hiện tại: <c:out value="${hoaDon.vanDonGhn.ten_xa}"/>, <c:out value="${hoaDon.vanDonGhn.ten_tinh}"/></p>
                                            <div class="field"><label for="hoaDonTinh">Đổi tỉnh / thành phố</label><select class="select" id="hoaDonTinh" name="tinh"><option value="">Giữ khu vực hiện tại</option></select></div>
                                            <div class="field"><label for="hoaDonXa">Phường / xã</label><select class="select" id="hoaDonXa" name="xa" disabled><option value="">Chọn phường / xã</option></select></div>
                                            <p id="hoaDonDiaChiStatus" class="muted" role="status"></p>
                                        </c:if>
                                        <div class="field"><label for="hoaDonDiaChi">Địa chỉ chi tiết</label><input class="input" id="hoaDonDiaChi" name="diaChi" maxlength="255" value="<c:out value='${hoaDon.dia_chi_chi_tiet}'/>" required></div>
                                        <p class="muted">Số tiền đã chốt trên hóa đơn được giữ khi đổi địa chỉ.</p>
                                        <div class="invoice-address-actions">
                                            <button class="button secondary" type="button" data-dong-sua-nhan-hang>Đóng</button>
                                            <button class="button" type="submit">Lưu thông tin</button>
                                        </div>
                                    </form>
                                </dialog>
                            </c:if>
                        </div>
                        <div class="invoice-info-card">
                            <h3>Thông tin hóa đơn</h3>
                            <p><strong>Nhân viên:</strong> <c:out value="${hoaDon.ten_nhan_vien}" default="Chưa có"/></p>
                            <p><strong>Ngày tạo:</strong> <fmt:formatDate value="${hoaDon.ngay_tao}" pattern="dd/MM/yyyy HH:mm"/></p>
                            <p><strong>Ngày thanh toán:</strong>
                                <c:choose>
                                    <c:when test="${empty hoaDon.ngay_thanh_toan}">Chưa thanh toán</c:when>
                                    <c:otherwise><fmt:formatDate value="${hoaDon.ngay_thanh_toan}" pattern="dd/MM/yyyy HH:mm"/></c:otherwise>
                                </c:choose>
                            </p>
                            <p class="invoice-no-print"><strong>Trạng thái:</strong> <c:out value="${hoaDon.ten_trang_thai}"/></p>
                        </div>
                    </div>
                    <c:if test="${not empty hoaDon.ghi_chu and hoaDon.ghi_chu != 'Chờ thanh toán QR'}"><p class="invoice-note"><strong>Ghi chú:</strong> <c:out value="${hoaDon.ghi_chu}"/></p></c:if>
                    <c:if test="${hoaDon.trang_thai_hien_tai == 0 and hoaDon.id_nhan_vien == currentUser.id}">
                        <form method="post" action="/pos/don-cho/mo" class="invoice-no-print">
                            <input type="hidden" name="idDonCho" value="${hoaDon.id}">
                            <button class="button secondary" type="submit">Sửa đơn chờ tại quầy</button>
                        </form>
                    </c:if>
                    <h3 class="invoice-section-title">Sản phẩm trong đơn <span>${danhSachSanPham.size()} sản phẩm</span></h3>
                    <div class="invoice-table">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Sản phẩm</th>
                                <th>Màu sắc</th>
                                <th>Kích thước</th>
                                <th>Số lượng</th>
                                <th>Đơn giá</th>
                                <th>Thành tiền</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${danhSachSanPham}" var="sp">
                                <tr>
                                    <td>
                                        <c:out value="${sp.ten_san_pham}" default="Sản phẩm không còn thông tin"/>
                                        <div class="muted"><c:out value="${sp.ma_san_pham}"/></div>
                                    </td>
                                    <td><c:out value="${sp.ten_gioi_tinh}"/> · <c:out value="${sp.ten_mau_sac}"/></td>
                                    <td><c:out value="${sp.ten_kich_thuoc}"/></td>
                                    <td>
                                        <c:out value="${sp.so_luong}"/>
                                    </td>
                                    <td class="money"><fmt:formatNumber value="${sp.don_gia}" groupingUsed="true"/> đ</td>
                                    <td class="money"><fmt:formatNumber value="${sp.thanh_tien}" groupingUsed="true"/> đ</td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty danhSachSanPham}">
                                <tr><td colspan="6" class="muted">Hóa đơn chưa có sản phẩm.</td></tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                    <c:if test="${not empty sanPhamDaDoi}">
                        <section class="panel exchange-completed-card invoice-no-print" aria-labelledby="exchangeCompletedTitle">
                            <div class="panel-header exchange-completed-heading">
                                <h3 id="exchangeCompletedTitle">Sản phẩm đã đổi</h3>
                                <span class="exchange-completed-badge"><span aria-hidden="true">✓</span> Đổi thành công</span>
                            </div>
                            <div class="panel-body">
                                <c:forEach items="${sanPhamDaDoi}" var="spDoi">
                                    <article class="exchange-completed-item">
                                        <div class="exchange-completed-product">
                                            <img src="<c:out value='${not empty spDoi.anh_dai_dien ? spDoi.anh_dai_dien : "/images/giay-mac-dinh.svg"}'/>" alt="Ảnh <c:out value='${spDoi.ten_san_pham}'/>" onerror="this.onerror=null;this.src='/images/giay-mac-dinh.svg';">
                                            <div>
                                                <strong class="exchange-completed-name"><c:out value="${spDoi.ten_san_pham}"/></strong>
                                                <div class="exchange-completed-variants">
                                                    <span><c:out value="${spDoi.mau_cu}"/> · Size <c:out value="${spDoi.size_cu}"/></span>
                                                    <span aria-hidden="true">→</span>
                                                    <span class="exchange-new-variant"><c:out value="${spDoi.mau_moi}"/> · Size <c:out value="${spDoi.size_moi}"/></span>
                                                </div>
                                            </div>
                                        </div>
                                        <strong>Số lượng: <c:out value="${spDoi.so_luong}"/></strong>
                                        <div class="exchange-completed-meta"><span>Mã yêu cầu: <c:out value="${spDoi.ma_yeu_cau}"/></span><span>Hoàn tất: <fmt:formatDate value="${spDoi.ngay_doi}" pattern="dd/MM/yyyy HH:mm"/></span></div>
                                    </article>
                                </c:forEach>
                            </div>
                        </section>
                    </c:if>
                    <c:if test="${currentUser.xuLyDonHang and coTheSuaSanPhamDon}">
                    <section class="account-card order-edit-products invoice-no-print" aria-labelledby="tieuDeSuaSanPham">
                        <div class="order-edit-heading"><span class="order-edit-icon" aria-hidden="true">＋</span><div><span class="order-edit-eyebrow">TÙY CHỈNH ĐƠN HÀNG</span><h3 id="tieuDeSuaSanPham">Sản phẩm trong đơn</h3><p>Đổi mẫu, cập nhật số lượng hoặc thêm sản phẩm. Tồn kho, tổng tiền và mã thanh toán sẽ được cập nhật khi lưu.</p></div></div>
                        <form method="post" action="/quan-ly/hoa-don/${hoaDon.id}/san-pham" data-edit-order-lines>
                            <div class="order-edit-list" data-edit-order-rows><div class="order-edit-list-heading"><span>SẢN PHẨM / PHIÊN BẢN</span><span>SỐ LƯỢNG</span><span></span></div>
                                <c:forEach items="${danhSachSanPham}" var="sp">
                                <article class="order-edit-row" data-edit-order-row data-current-variant="${sp.id_chi_tiet_san_pham}"><input type="hidden" name="idDong" value="${sp.id_dong}"><div class="order-edit-product"><div class="order-edit-preview"><img src="<c:out value='${not empty sp.anh_dai_dien ? sp.anh_dai_dien : "/images/giay-mac-dinh.svg"}'/>" data-product-image alt="Ảnh <c:out value='${sp.ten_san_pham}'/>" onerror="this.onerror=null;this.src='/images/giay-mac-dinh.svg';"><span class="order-edit-index" aria-hidden="true">01</span></div><div class="order-edit-choice-fields"><label class="order-edit-field"><span>Sản phẩm</span><select data-product-select required aria-label="Chọn sản phẩm"><c:forEach items="${sanPhamCoTheChonSua}" var="spChon"><option value="${spChon.id}" data-image="${fn:escapeXml(spChon.anh_dai_dien)}" ${sp.id_san_pham == spChon.id ? 'selected' : ''}><c:out value="${spChon.ten_san_pham}"/></option></c:forEach></select></label><label class="order-edit-field"><span>Màu sắc · size · giá</span><select class="input" name="idMau" data-variant-select required aria-label="Chọn màu và size"><option value="">Chọn phiên bản</option><c:forEach items="${mauCoTheChonSua}" var="mau"><option value="${mau.id}" data-product-id="${mau.id_san_pham}" data-stock="${mau.so_luong}" data-image="${fn:escapeXml(mau.anh_dai_dien)}" ${sp.id_chi_tiet_san_pham == mau.id ? 'selected' : ''} ${mau.so_luong <= 0 and sp.id_chi_tiet_san_pham != mau.id ? 'disabled' : ''}><c:out value="${mau.ten_mau_sac}"/> · <c:out value="${mau.ten_gioi_tinh}"/> · Size <c:out value="${mau.ten_kich_thuoc}"/> · <fmt:formatNumber value="${mau.gia_sau_giam}" groupingUsed="true"/> đ · <c:choose><c:when test="${mau.so_luong > 0}">Còn <c:out value="${mau.so_luong}"/></c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></option></c:forEach></select></label></div></div><label class="order-edit-field order-edit-quantity"><span>Số lượng</span><input class="input" type="number" name="soLuong" min="0" max="100" value="${sp.so_luong}" required aria-label="Số lượng mới"></label><button class="order-edit-remove" type="button" data-remove-order-row aria-label="Bỏ sản phẩm khỏi đơn"><span aria-hidden="true">×</span><span class="order-edit-remove-label">Bỏ sản phẩm</span></button></article>
                                </c:forEach>
                            </div>
                            <template data-new-order-row><article class="order-edit-row" data-edit-order-row data-current-variant=""><input type="hidden" name="idDong" value="0"><div class="order-edit-product"><div class="order-edit-preview"><img src="/images/giay-mac-dinh.svg" data-product-image alt="Ảnh sản phẩm" onerror="this.onerror=null;this.src='/images/giay-mac-dinh.svg';"><span class="order-edit-index" aria-hidden="true">01</span></div><div class="order-edit-choice-fields"><label class="order-edit-field"><span>Sản phẩm</span><select data-product-select required aria-label="Chọn sản phẩm"><option value="">Chọn sản phẩm muốn thêm</option><c:forEach items="${sanPhamCoTheChonSua}" var="spChon"><option value="${spChon.id}" data-image="${fn:escapeXml(spChon.anh_dai_dien)}"><c:out value="${spChon.ten_san_pham}"/></option></c:forEach></select></label><label class="order-edit-field"><span>Màu sắc · size · giá</span><select class="input" name="idMau" data-variant-select required aria-label="Chọn màu và size"><option value="">Chọn sản phẩm trước</option><c:forEach items="${mauCoTheChonSua}" var="mau"><option value="${mau.id}" data-product-id="${mau.id_san_pham}" data-stock="${mau.so_luong}" data-image="${fn:escapeXml(mau.anh_dai_dien)}" ${mau.so_luong <= 0 ? 'disabled' : ''}><c:out value="${mau.ten_mau_sac}"/> · <c:out value="${mau.ten_gioi_tinh}"/> · Size <c:out value="${mau.ten_kich_thuoc}"/> · <fmt:formatNumber value="${mau.gia_sau_giam}" groupingUsed="true"/> đ · <c:choose><c:when test="${mau.so_luong > 0}">Còn <c:out value="${mau.so_luong}"/></c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></option></c:forEach></select></label></div></div><label class="order-edit-field order-edit-quantity"><span>Số lượng</span><input class="input" type="number" name="soLuong" min="1" max="100" value="1" required aria-label="Số lượng mới"></label><button class="order-edit-remove" type="button" data-remove-order-row aria-label="Xóa sản phẩm mới"><span aria-hidden="true">×</span><span class="order-edit-remove-label">Xóa dòng</span></button></article></template>
                            <div class="edit-order-actions"><button class="button secondary order-edit-neutral" type="button" data-add-order-row><span aria-hidden="true">＋</span> Thêm sản phẩm</button><button class="button order-edit-save" type="submit"><span>Lưu thay đổi</span><span aria-hidden="true">→</span></button></div>
                        </form>
                        <dialog id="orderProductDialog-${hoaDon.id}" class="order-product-dialog" data-order-product-dialog aria-labelledby="orderProductDialogTitle"><div class="order-product-dialog-shell"><div class="order-product-dialog-header"><div><span class="order-edit-eyebrow">CẬP NHẬT ĐƠN HÀNG</span><h2 id="orderProductDialogTitle">Chọn sản phẩm muốn thêm</h2><p>Chọn sản phẩm, màu sắc và size. Ảnh sẽ thay đổi theo lựa chọn của bạn.</p></div><button class="order-product-dialog-close" type="button" data-close-order-dialog aria-label="Đóng cửa sổ">×</button></div><div class="order-product-dialog-content"><div class="order-product-dialog-preview"><div class="order-product-dialog-image"><img src="/images/giay-mac-dinh.svg" data-dialog-product-image alt="Ảnh xem trước sản phẩm" onerror="this.onerror=null;this.src='/images/giay-mac-dinh.svg';"></div><div class="order-product-dialog-caption"><strong data-dialog-product-name>Chọn sản phẩm để xem ảnh</strong><span data-dialog-variant-name>Ảnh sản phẩm sẽ hiện ở đây</span></div></div><div class="order-product-dialog-fields"><label class="order-edit-field"><span>Sản phẩm</span><select data-dialog-product-select required aria-label="Chọn sản phẩm"><option value="">Chọn sản phẩm muốn thêm</option><c:forEach items="${sanPhamCoTheChonSua}" var="spChon"><option value="${spChon.id}" data-image="${fn:escapeXml(spChon.anh_dai_dien)}"><c:out value="${spChon.ten_san_pham}"/></option></c:forEach></select></label><label class="order-edit-field"><span>Màu sắc · size · giá · tồn kho</span><select data-dialog-variant-select required aria-label="Chọn màu và size"><option value="">Chọn sản phẩm trước</option><c:forEach items="${mauCoTheChonSua}" var="mau"><option value="${mau.id}" data-product-id="${mau.id_san_pham}" data-stock="${mau.so_luong}" data-image="${fn:escapeXml(mau.anh_dai_dien)}" ${mau.so_luong <= 0 ? 'disabled' : ''}><c:out value="${mau.ten_mau_sac}"/> · <c:out value="${mau.ten_gioi_tinh}"/> · Size <c:out value="${mau.ten_kich_thuoc}"/> · <fmt:formatNumber value="${mau.gia_sau_giam}" maxFractionDigits="0"/> đ · <c:choose><c:when test="${mau.so_luong > 0}">Còn <c:out value="${mau.so_luong}"/></c:when><c:otherwise>Hết hàng</c:otherwise></c:choose></option></c:forEach></select></label><label class="order-edit-field"><span>Số lượng</span><input type="number" data-dialog-quantity min="1" max="1" value="1" required aria-label="Số lượng sản phẩm muốn thêm"></label></div></div><div class="order-product-dialog-actions"><button class="button secondary order-edit-neutral" type="button" data-close-order-dialog>Để sau</button><button class="button order-edit-save" type="button" data-confirm-add-product>Thêm vào đơn</button></div></div></dialog>
                    </section>
                    </c:if>
                    <c:if test="${hoaDon.loai_don == 1 or hoaDon.loai_don == 2}">
                    <section class="invoice-delivery-steps" aria-label="Tiến trình giao hàng">
                        <h3>Tiến trình giao hàng</h3>
                        <c:choose>
                            <c:when test="${hoaDon.trang_thai_hien_tai == 6}"><p class="delivery-cancelled">Đơn hàng đã hủy.</p></c:when>
                            <c:otherwise><ol class="delivery-steps">
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai > 1 ? 'is-done' : 'is-current'}"><span class="delivery-step-number">1</span><strong>Khách đặt đơn</strong><small>${hoaDon.trang_thai_hien_tai > 1 ? 'Đã xong' : 'Hiện tại'}</small></li>
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai > 2 ? 'is-done' : (hoaDon.trang_thai_hien_tai == 2 ? 'is-current' : 'is-waiting')}"><span class="delivery-step-number">2</span><strong>Admin xác nhận đơn</strong><small>${hoaDon.trang_thai_hien_tai > 2 ? 'Đã xong' : (hoaDon.trang_thai_hien_tai == 2 ? 'Hiện tại' : 'Đang chờ')}</small></li>
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai > 3 ? 'is-done' : (hoaDon.trang_thai_hien_tai == 3 ? 'is-current' : 'is-waiting')}"><span class="delivery-step-number">3</span><strong>Đang chuẩn bị hàng</strong><small>${hoaDon.trang_thai_hien_tai > 3 ? 'Đã xong' : (hoaDon.trang_thai_hien_tai == 3 ? 'Hiện tại' : 'Đang chờ')}</small></li>
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai >= 4 ? 'is-done' : 'is-waiting'}"><span class="delivery-step-number">4</span><strong>Gửi hàng cho shipper</strong><small>${hoaDon.trang_thai_hien_tai >= 4 ? 'Đã bàn giao' : 'Đang chờ'}</small></li>
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai > 4 ? 'is-done' : (hoaDon.trang_thai_hien_tai == 4 ? 'is-current' : 'is-waiting')}"><span class="delivery-step-number">5</span><strong>Đang vận chuyển</strong><small>${hoaDon.trang_thai_hien_tai > 4 ? 'Đã xong' : (hoaDon.trang_thai_hien_tai == 4 ? 'Hiện tại' : 'Đang chờ')}</small></li>
                                <li class="delivery-step ${hoaDon.trang_thai_hien_tai == 5 ? 'is-done' : 'is-waiting'}"><span class="delivery-step-number">6</span><strong>GHN xác nhận giao thành công</strong><small>${hoaDon.trang_thai_hien_tai == 5 ? 'Đã xong' : 'Đang chờ GHN cập nhật'}</small></li>
                            </ol></c:otherwise>
                        </c:choose>
                    </section>
                    </c:if>
                    <div class="invoice-bottom">
                    <section class="invoice-history">
                        <details class="invoice-history-collapse">
                        <summary><h3>Lịch sử đơn hàng</h3><svg class="invoice-history-chevron" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true"><path d="m6 9 6 6 6-6"/></svg></summary>
                        <div class="invoice-history-scroll" tabindex="0" role="region" aria-label="Chi tiết lịch sử đơn hàng">
                        <ol>
                            <c:forEach items="${lichSu}" var="buoc"><li><strong><fmt:formatDate value="${buoc.thoi_gian}" pattern="dd/MM/yyyy HH:mm"/></strong><p><c:out value="${buoc.ghi_chu}"/></p><c:if test="${not empty buoc.id_yeu_cau and currentUser.xuLyDonHang}"><a href="/quan-ly/tra-hang/${buoc.id_yeu_cau}" style="font-size:12px;color:#b56228">Xem yêu cầu <c:out value="${buoc.ma_yeu_cau}"/> →</a></c:if><div class="invoice-history-actor"><span class="invoice-history-role"><c:out value="${buoc.vai_tro_thao_tac}" default="Chưa ghi nhận"/></span><span><c:out value="${buoc.nguoi_thao_tac}" default="Chưa ghi nhận người thực hiện"/><c:if test="${not empty buoc.ma_nguoi_thao_tac}"> · <c:out value="${buoc.ma_nguoi_thao_tac}"/></c:if></span></div></li></c:forEach>
                        </ol>
                        <c:if test="${empty lichSu}"><p class="muted">Chưa có lịch sử đơn hàng.</p></c:if>
                        </div>
                        </details>
                    </section>
                    <div class="summary invoice-total">
                        <h3>Thanh toán</h3>
                        <div class="summary-row"><span>Tổng tiền hàng</span><strong><fmt:formatNumber value="${hoaDon.tong_tien}" groupingUsed="true"/> đ</strong></div>
                        <div class="summary-row"><span>Giảm giá</span><strong><fmt:formatNumber value="${hoaDon.tong_tien_giam}" groupingUsed="true"/> đ</strong></div>
                        <div class="summary-row"><span>Phí vận chuyển</span><strong><fmt:formatNumber value="${hoaDon.phi_van_chuyen}" groupingUsed="true"/> đ</strong></div>
                        <div class="summary-row total"><span>Tổng thanh toán</span><strong><fmt:formatNumber value="${hoaDon.tong_tien_sau_giam}" groupingUsed="true"/> đ</strong></div>
                        <div class="summary-row"><span>Đã thu</span><strong><fmt:formatNumber value="${hoaDon.da_thu}" groupingUsed="true"/> đ</strong></div>
                        <c:if test="${not empty hoaDon.ghi_chu_tien_mat}"><p><c:out value="${hoaDon.ghi_chu_tien_mat}"/></p></c:if>
                    </div>
                    </div>
                </div>
            </section>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/view/client/layout/payment-confirm.jsp" %>
<script>
(function(){
 var details=document.querySelector('.invoice-history-collapse');if(!details)return;
 var scroll=details.querySelector('.invoice-history-scroll'),payment=details.closest('.invoice-bottom').querySelector('.invoice-total');
 function sizeHistory(){
  if(!details.isConnected)return;
  var summary=details.querySelector('summary');
  var height=window.matchMedia('(min-width:1101px)').matches
   ? Math.max(120,payment.getBoundingClientRect().height-summary.getBoundingClientRect().height-22) : 320;
  scroll.style.maxHeight=Math.floor(height)+'px';
 }
 details.addEventListener('toggle',sizeHistory);
 if(window.ResizeObserver){var observer=new ResizeObserver(sizeHistory);observer.observe(payment);observer.observe(details.querySelector('summary'));}
 sizeHistory();
}());
</script>
<script src="/js/chinh-sua-don-hang.js?v=20261127-picker7"></script><script src="/js/in-hoa-don.js?v=20261109-customer-dialog"></script>
</body>
</html>
