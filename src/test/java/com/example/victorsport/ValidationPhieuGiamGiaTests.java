package com.example.victorsport;

import com.example.victorsport.Dto.PhieuGiamGiaForm;
import com.example.victorsport.Service.KiemTraUuDai;
import com.example.victorsport.Service.QuanLyPhieuGiamGiaService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class ValidationPhieuGiamGiaTests {
    private LocalDate ngayBatDau() { return LocalDate.of(2026, 12, 1); }

    @Test
    void ngayKetThucPhaiCoVaKhongSomHonNgayBatDau() {
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(1, BigDecimal.ONE, null, ngayBatDau()));
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(1, BigDecimal.ONE, ngayBatDau(), ngayBatDau().minusDays(1)));
        assertDoesNotThrow(() -> KiemTraUuDai.kiemTra(1, BigDecimal.ONE, ngayBatDau(), ngayBatDau()));
    }

    @Test
    void loaiPhieuVaGiaTriGiamPhaiNamTrongPhamViHopLe() {
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(null, BigDecimal.ONE, ngayBatDau(), ngayBatDau()));
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(2, BigDecimal.ONE, ngayBatDau(), ngayBatDau()));
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(1, BigDecimal.ZERO, ngayBatDau(), ngayBatDau()));
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(1, new BigDecimal("-1"), ngayBatDau(), ngayBatDau()));
    }

    @Test
    void phanTramGiamToiDaLaMotTramVaTienMatKhongBiGioiHanPhanTram() {
        assertDoesNotThrow(() -> KiemTraUuDai.kiemTra(0, new BigDecimal("100"), ngayBatDau(), ngayBatDau()));
        assertThrows(IllegalArgumentException.class,
                () -> KiemTraUuDai.kiemTra(0, new BigDecimal("100.01"), ngayBatDau(), ngayBatDau()));
        assertDoesNotThrow(() -> KiemTraUuDai.kiemTra(1, new BigDecimal("5000000"), ngayBatDau(), ngayBatDau()));
    }

    @Test
    void phieuGiamPhiVanChuyenBiChanKhongGhiDatabase() {
        var jdbc = mock(JdbcTemplate.class);
        var form = new PhieuGiamGiaForm();
        form.setLoai_phieu_giam_gia(1);
        form.setGia_tri_giam_gia(new BigDecimal("10000"));
        form.setNgay_bat_dau(ngayBatDau());
        form.setNgay_ket_thuc(ngayBatDau().plusDays(1));
        form.setAp_dung_van_chuyen(1);

        assertThrows(IllegalArgumentException.class, () -> new QuanLyPhieuGiamGiaService(jdbc).luu(null, form));

        verifyNoInteractions(jdbc);
    }
}
