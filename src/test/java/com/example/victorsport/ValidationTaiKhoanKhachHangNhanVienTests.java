package com.example.victorsport;

import com.example.victorsport.Service.QuanLyKhachHangService;
import com.example.victorsport.Service.QuanLyNhanVienService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ValidationTaiKhoanKhachHangNhanVienTests {
    private Map<String, String> khachHang() {
        return new HashMap<>(Map.of(
                "ten_khach_hang", "Khách kiểm thử",
                "ten_tai_khoan", "khach01",
                "mat_khau", "abc123",
                "trang_thai", "1"));
    }

    private Map<String, String> nhanVien() {
        return new HashMap<>(Map.of(
                "ten_nhan_vien", "Nhân viên kiểm thử",
                "email", "nhanvien@gmail.com",
                "mat_khau", "abc123",
                "id_quyen_han", "2",
                "trang_thai", "1"));
    }

    @Test
    void khachHangBatBuocCoTenVaTenTaiKhoan() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyKhachHangService(jdbc);
        var data = khachHang();
        data.put("ten_khach_hang", "   ");
        var blankName = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, blankName, 1));

        data = khachHang();
        data.put("ten_tai_khoan", " ");
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void khachHangTuChoiEmailVaSoDienThoaiSaiDinhDang() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyKhachHangService(jdbc);
        var data = khachHang();
        data.put("email", "khach@example.com");
        var invalidEmail = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, invalidEmail, 1));

        data = khachHang();
        data.put("so_dien_thoai", "123456789");
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void khachHangTuChoiMatKhauVuotGioiHanByteUtf8() {
        var jdbc = mock(JdbcTemplate.class);
        var data = khachHang();
        data.put("mat_khau", "é".repeat(37)); // 37 ký tự nhưng 74 byte UTF-8.

        assertThrows(IllegalArgumentException.class, () -> new QuanLyKhachHangService(jdbc).luu(null, data, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void khachHangTuChoiNgaySinhTuongLaiGioiTinhVaTrangThaiKhongHopLe() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyKhachHangService(jdbc);
        var data = khachHang();
        data.put("ngay_sinh", LocalDate.now().plusDays(1).toString());
        var futureBirthDate = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, futureBirthDate, 1));

        data = khachHang();
        data.put("gioi_tinh", "2");
        var genderData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, genderData, 1));

        data = khachHang();
        data.put("trang_thai", "2");
        var statusData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, statusData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void khachHangKhongChapNhanDiaChiThieuDiaChiCuThe() {
        var jdbc = mock(JdbcTemplate.class);
        var data = khachHang();
        data.put("thanh_pho", "Hà Nội");
        data.put("phuong", "Tây Hồ");

        assertThrows(IllegalArgumentException.class, () -> new QuanLyKhachHangService(jdbc).luu(null, data, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void nhanVienBatBuocCoTenVaEmailGmailHopLe() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyNhanVienService(jdbc);
        var data = nhanVien();
        data.put("ten_nhan_vien", " ");
        var blankName = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, blankName, 1));

        data = nhanVien();
        data.put("email", "nhanvien@outlook.com");
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void nhanVienTuChoiSoDienThoaiSaiVaMatKhauQua72Byte() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyNhanVienService(jdbc);
        var data = nhanVien();
        data.put("so_dien_thoai", "09876");
        var invalidPhone = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, invalidPhone, 1));

        data = nhanVien();
        data.put("mat_khau", "é".repeat(37));
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void nhanVienTuChoiNgaySinhSaiHoacTuongLai() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyNhanVienService(jdbc);
        var data = nhanVien();
        data.put("ngay_sinh", "31/12/2020");
        var invalidDate = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, invalidDate, 1));

        data = nhanVien();
        data.put("ngay_sinh", LocalDate.now().plusDays(1).toString());
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }

    @Test
    void nhanVienTuChoiQuyenVaTrangThaiKhongHopLeTruocKhiGhi() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLyNhanVienService(jdbc);
        var data = nhanVien();
        data.put("id_quyen_han", "0");
        var invalidRole = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, invalidRole, 1));

        data = nhanVien();
        data.put("trang_thai", "2");
        var finalData = data;
        assertThrows(IllegalArgumentException.class, () -> service.luu(null, finalData, 1));
        verifyNoInteractions(jdbc);
    }
}
