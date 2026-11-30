package com.example.victorsport.Security;

import com.example.victorsport.Controller.DangNhapController;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

public class PhanQuyenInterceptor implements HandlerInterceptor {
    private final com.example.victorsport.Service.PhanQuyenService phanQuyenService;
    public PhanQuyenInterceptor(com.example.victorsport.Service.PhanQuyenService phanQuyenService) {
        this.phanQuyenService = phanQuyenService;
    }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        Object taiKhoan = null;
        if (session != null) {
            taiKhoan = session.getAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP);
        }
        if (!(taiKhoan instanceof NguoiDungDangNhap)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        NguoiDungDangNhap nguoiDung = (NguoiDungDangNhap) taiKhoan;
        // Đọc lại quyền để việc đổi quyền trong database có hiệu lực ngay.
        nguoiDung = phanQuyenService.layQuyen(nguoiDung.getId());
        if (nguoiDung == null) {
            session.removeAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP);
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        session.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP, nguoiDung);

        String duongDan = request.getRequestURI().substring(request.getContextPath().length());
        boolean chiXem = request.getMethod().equals("GET") || request.getMethod().equals("HEAD");
        boolean duocTruyCap = false;
        if (thuocMuc(duongDan, "/pos")) duocTruyCap = nguoiDung.isBanHangTaiQuay();
        else if (thuocMuc(duongDan, "/quan-ly/san-pham")) {
            duocTruyCap = chiXem ? nguoiDung.isXemSanPham() : nguoiDung.isSuaSanPham();
            if (duongDan.equals("/quan-ly/san-pham/them")) duocTruyCap = nguoiDung.isSuaSanPham();
        }
        else if (thuocMuc(duongDan, "/quan-ly/hoa-don")) {
            duocTruyCap = nguoiDung.isQuanLy() || (chiXem ? nguoiDung.isXemHoaDon() : nguoiDung.isSuaHoaDon());
            if (duongDan.endsWith("/xac-nhan-thanh-toan") || duongDan.endsWith("/huy") || duongDan.endsWith("/xac-nhan-don-cod")
                    || duongDan.endsWith("/thu-tien-cod") || duongDan.endsWith("/giao-khach-vang-lai")
                    || duongDan.endsWith("/chuan-bi") || duongDan.endsWith("/gui-hang")) duocTruyCap = nguoiDung.isXuLyDonHang();
        }
        else if (thuocMuc(duongDan, "/quan-ly/tra-hang") || thuocMuc(duongDan, "/quan-ly/doi-hang")
                || thuocMuc(duongDan, "/quan-ly/van-chuyen")) duocTruyCap = nguoiDung.isXuLyDonHang();
        else if (thuocMuc(duongDan, "/quan-ly/dot-giam-gia") || thuocMuc(duongDan, "/quan-ly/phieu-giam-gia")) {
            duocTruyCap = nguoiDung.isQuanLy() || (chiXem && duongDan.matches("/quan-ly/(dot-giam-gia|phieu-giam-gia)(/[0-9]+)?"));
        }
        else if (thuocMuc(duongDan, "/quan-ly/khach-hang")) {
            duocTruyCap = nguoiDung.isQuanLy() || (chiXem && nguoiDung.isXemKhachHang());
            if (duongDan.equals("/quan-ly/khach-hang/them")) duocTruyCap = nguoiDung.isQuanLy();
        }
        else if (thuocMuc(duongDan, "/quan-ly/nhan-vien") || thuocMuc(duongDan, "/quan-ly/gio-hang")
                || thuocMuc(duongDan, "/quan-ly/thong-ke")) duocTruyCap = nguoiDung.isQuanLy();
        if (duocTruyCap) return true;
        response.setHeader("Cache-Control", "no-store");
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.getRequestDispatcher("/WEB-INF/view/error/403.jsp").forward(request, response);
        return false;
    }

    private boolean thuocMuc(String duongDan, String muc) {
        return duongDan.equals(muc) || duongDan.startsWith(muc + "/");
    }
}
