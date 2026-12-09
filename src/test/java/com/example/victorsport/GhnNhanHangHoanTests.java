package com.example.victorsport;

import com.example.victorsport.Service.GhnService;
import com.example.victorsport.Service.GiaoHangGhnService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class GhnNhanHangHoanTests {
    private JdbcTemplate jdbcVoiDonDaHoan(int idDon, Object daNhan, String trangThaiGhn) {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("JOIN van_don_ghn vd WITH (UPDLOCK,HOLDLOCK)"), eq(idDon)))
                .thenReturn(List.of(Map.of(
                        "trang_thai_hien_tai", 4,
                        "ghn_trang_thai", trangThaiGhn,
                        "da_nhan_hang_hoan", daNhan)));
        return jdbc;
    }

    @Test
    void khongNhapKhoNeuGhnChuaXacNhanDaHoanDenCuaHang() {
        var jdbc = jdbcVoiDonDaHoan(42, false, "return_transporting");
        var service = new GiaoHangGhnService(jdbc, mock(GhnService.class));

        assertThrows(IllegalArgumentException.class, () -> service.xacNhanNhanHangHoan(42, 7));

        verify(jdbc, never()).queryForList(contains("SELECT id_chi_tiet_san_pham,so_luong"), eq(42));
        verify(jdbc, never()).update(contains("UPDATE chi_tiet_san_pham"), any(Object[].class));
        verify(jdbc, never()).update(contains("SET da_nhan_hang_hoan=1"), any(Object[].class));
    }

    @Test
    void donKhongCoSanPhamKhongDuocDanhDauDaNhan() {
        var jdbc = jdbcVoiDonDaHoan(43, false, "returned");
        when(jdbc.queryForList(contains("SELECT id_chi_tiet_san_pham,so_luong"), eq(43)))
                .thenReturn(List.of());
        var service = new GiaoHangGhnService(jdbc, mock(GhnService.class));

        assertThrows(IllegalArgumentException.class, () -> service.xacNhanNhanHangHoan(43, 7));

        verify(jdbc, never()).update(contains("UPDATE chi_tiet_san_pham"), any(Object[].class));
        verify(jdbc, never()).update(contains("SET da_nhan_hang_hoan=1"), any(Object[].class));
        verify(jdbc, never()).update(contains("UPDATE hoa_don SET trang_thai_hien_tai=6"), any(Object[].class));
    }

    @Test
    void soLuongKhongHopLeKhongDuocCongKhoHayDanhDauDaNhan() {
        var jdbc = jdbcVoiDonDaHoan(44, false, "returned");
        when(jdbc.queryForList(contains("SELECT id_chi_tiet_san_pham,so_luong"), eq(44)))
                .thenReturn(List.of(Map.of("id_chi_tiet_san_pham", 501, "so_luong", 0)));
        var service = new GiaoHangGhnService(jdbc, mock(GhnService.class));

        assertThrows(IllegalStateException.class, () -> service.xacNhanNhanHangHoan(44, 7));

        verify(jdbc, never()).update(contains("UPDATE chi_tiet_san_pham"), any(Object[].class));
        verify(jdbc, never()).update(contains("SET da_nhan_hang_hoan=1"), any(Object[].class));
    }

    @Test
    void loiCongTonMotBienTheThiKhongDanhDauDaNhanHayHuyDon() {
        var jdbc = jdbcVoiDonDaHoan(45, false, "returned");
        when(jdbc.queryForList(contains("SELECT id_chi_tiet_san_pham,so_luong"), eq(45)))
                .thenReturn(List.of(Map.of("id_chi_tiet_san_pham", 501, "so_luong", 2)));
        when(jdbc.update(contains("UPDATE chi_tiet_san_pham SET so_luong=ISNULL(so_luong,0)+?"),
                eq(2), eq(501), eq(2))).thenReturn(0);
        var service = new GiaoHangGhnService(jdbc, mock(GhnService.class));

        assertThrows(IllegalStateException.class, () -> service.xacNhanNhanHangHoan(45, 7));

        verify(jdbc, never()).update(contains("SET da_nhan_hang_hoan=1"), any(Object[].class));
        verify(jdbc, never()).update(contains("UPDATE hoa_don SET trang_thai_hien_tai=6"), any(Object[].class));
        verify(jdbc, never()).update(contains("INSERT INTO lich_su_hoa_don"), any(Object[].class));
    }
}
