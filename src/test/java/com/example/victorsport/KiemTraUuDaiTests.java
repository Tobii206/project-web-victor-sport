package com.example.victorsport;

import com.example.victorsport.Service.KiemTraUuDai;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class KiemTraUuDaiTests {
    private final LocalDate batDau=LocalDate.of(2026,11,1);
    private final LocalDate ketThuc=LocalDate.of(2026,11,30);

    @Test void chapNhanPhanTramToiDaVaMucTienCoTheLonHonMotTram() {
        assertDoesNotThrow(()->KiemTraUuDai.kiemTra(0,new BigDecimal("100"),batDau,ketThuc));
        assertDoesNotThrow(()->KiemTraUuDai.kiemTra(1,new BigDecimal("500000"),batDau,ketThuc));
    }
    @Test void tuChoiThieuNgayVaKhoangNgayNguoc() {
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(0,BigDecimal.TEN,null,ketThuc));
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(0,BigDecimal.TEN,ketThuc,batDau));
    }
    @Test void tuChoiLoaiVaGiaTriGiamKhongHopLe() {
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(2,BigDecimal.TEN,batDau,ketThuc));
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(0,null,batDau,ketThuc));
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(1,BigDecimal.ZERO,batDau,ketThuc));
        assertThrows(IllegalArgumentException.class,()->KiemTraUuDai.kiemTra(0,new BigDecimal("100.01"),batDau,ketThuc));
    }
}
