package com.example.victorsport;

import com.example.victorsport.Service.QuanLySanPhamService;
import com.example.victorsport.Service.SanPhamOnlineService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ValidationMuaHangSanPhamTests {
    @Test
    void gioHangChiChapNhanSoLuongTuMotDenTonKho() {
        var service = new SanPhamOnlineService(mock(JdbcTemplate.class));
        var bienThe = Map.<String, Object>of("so_luong", 4);

        assertThrows(IllegalArgumentException.class, () -> service.kiemTraSoLuong(bienThe, 0));
        assertThrows(IllegalArgumentException.class, () -> service.kiemTraSoLuong(bienThe, -1));
        assertThrows(IllegalArgumentException.class, () -> service.kiemTraSoLuong(bienThe, 5));
        assertDoesNotThrow(() -> service.kiemTraSoLuong(bienThe, 1));
        assertDoesNotThrow(() -> service.kiemTraSoLuong(bienThe, 4));
    }

    @Test
    void datHangTuChoiPhuongThucThanhToanKhongHoTroTruocKhiDocDatabase() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new SanPhamOnlineService(jdbc);

        var loi = assertThrows(IllegalArgumentException.class,
                () -> service.datHang(Map.of(1, 1), null, "Khách thử", "0912345678", "Hà Nội", false, "THE_TIN_DUNG"));

        assertEquals("Phương thức thanh toán không hợp lệ.", loi.getMessage());
        verifyNoInteractions(jdbc);
    }

    @Test
    void datHangTuChoiTenNguoiNhanRongSoDienThoaiSaiVaDiaChiQuaDai() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new SanPhamOnlineService(jdbc);

        assertThrows(IllegalArgumentException.class,
                () -> service.datHang(Map.of(1, 1), null, " ", "0912345678", "Hà Nội", false, "COD"));
        assertThrows(IllegalArgumentException.class,
                () -> service.datHang(Map.of(1, 1), null, "Khách thử", "9123456789", "Hà Nội", false, "COD"));
        assertThrows(IllegalArgumentException.class,
                () -> service.datHang(Map.of(1, 1), null, "Khách thử", "0912345678", "x".repeat(256), false, "COD"));
        verifyNoInteractions(jdbc);
    }

    @Test
    void datHangTuChoiGioHangTrongVaPhiVanChuyenCoPhanLe() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new SanPhamOnlineService(jdbc);

        assertThrows(IllegalArgumentException.class,
                () -> service.datHang(Map.of(), null, "Khách thử", "0912345678", "Hà Nội", false, "COD"));
        verifyNoInteractions(jdbc);

        org.springframework.test.util.ReflectionTestUtils.setField(service, "phiGiaoHang", new BigDecimal("1000.5"));
        assertThrows(IllegalArgumentException.class, service::phiGiaoHang);
        org.springframework.test.util.ReflectionTestUtils.setField(service, "phiGiaoHang", new BigDecimal("1000000"));
        assertEquals(new BigDecimal("1000000"), service.phiGiaoHang());
    }

    @Test
    void boSungTonKhoTuChoiSoLuongVuotMucToiDaTruocKhiGhi() {
        var jdbc = mock(JdbcTemplate.class);

        assertThrows(IllegalArgumentException.class,
                () -> new QuanLySanPhamService(jdbc).boSungTonKho(1, 2, 100001, 3));

        verifyNoInteractions(jdbc);
    }

    @Test
    void themNhanhMauTuChoiDanhSachSizeRongQuaNhieuHoacCoSizeKhongHopLe() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLySanPhamService(jdbc);
        var data = Map.of("ton_size_39", "2");

        assertThrows(IllegalArgumentException.class, () -> service.themNhanhMau(1, List.of(), data, 7));
        assertThrows(IllegalArgumentException.class,
                () -> service.themNhanhMau(1, java.util.Collections.nCopies(31, 39), data, 7));
        assertThrows(IllegalArgumentException.class, () -> service.themNhanhMau(1, List.of(0), data, 7));
        assertThrows(IllegalArgumentException.class, () -> service.themNhanhMau(1, List.of(39), Map.of(), 7));
        verifyNoInteractions(jdbc);
    }

    @Test
    void themNhanhMauTuChoiTonKhoAmVaGiaTriTonKhoKhongPhaiSo() {
        var jdbc = mock(JdbcTemplate.class);
        var service = new QuanLySanPhamService(jdbc);

        assertThrows(IllegalArgumentException.class,
                () -> service.themNhanhMau(1, List.of(39), Map.of("ton_size_39", "-1"), 7));
        assertThrows(IllegalArgumentException.class,
                () -> service.themNhanhMau(1, List.of(39), Map.of("ton_size_39", "hai"), 7));
        verifyNoInteractions(jdbc);
    }
}
