package com.example.victorsport;

import com.example.victorsport.Config.TraHangGhnTuDongConfig;
import com.example.victorsport.Service.TraHangService;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.*;

class TraHangGhnTuDongConfigTests {
    @Test
    void chuaSanSangGhnThiKhongTimYeuCauHayTaoVanDon() {
        var jdbc = mock(JdbcTemplate.class);
        var traHang = mock(TraHangService.class);
        when(traHang.ghnTraHangSanSang()).thenReturn(false);

        new TraHangGhnTuDongConfig(jdbc, traHang).taoVanDonChoYeuCauDaDuyet();

        verify(traHang).ghnTraHangSanSang();
        verifyNoMoreInteractions(traHang);
        verifyNoInteractions(jdbc);
    }

    @Test
    void tuDongTaoVanDonChoMoiYeuCauDaDuyetCanGui() {
        var jdbc = mock(JdbcTemplate.class);
        var traHang = mock(TraHangService.class);
        when(traHang.ghnTraHangSanSang()).thenReturn(true);
        when(jdbc.queryForList(contains("SELECT TOP 20 id FROM yeu_cau_tra_hang")))
                .thenReturn(List.of(Map.of("id", 17), Map.of("id", 18), Map.of("id", 19)));

        new TraHangGhnTuDongConfig(jdbc, traHang).taoVanDonChoYeuCauDaDuyet();

        verify(jdbc).queryForList(argThat(sql -> sql.contains("trang_thai='DA_XAC_NHAN'")
                && sql.contains("hinh_thuc_tra='GUI_HANG'") && sql.contains("ma_van_don IS NULL")));
        verify(traHang).taoVanDonTraGhnTuDong(17);
        verify(traHang).taoVanDonTraGhnTuDong(18);
        verify(traHang).taoVanDonTraGhnTuDong(19);
    }

    @Test
    void motYeuCauTaoVanDonLoiKhongChanCacYeuCauSau() {
        var jdbc = mock(JdbcTemplate.class);
        var traHang = mock(TraHangService.class);
        when(traHang.ghnTraHangSanSang()).thenReturn(true);
        when(jdbc.queryForList(contains("SELECT TOP 20 id FROM yeu_cau_tra_hang")))
                .thenReturn(List.of(Map.of("id", 27), Map.of("id", 28), Map.of("id", 29)));
        doThrow(new IllegalStateException("GHN tạm lỗi"))
                .when(traHang).taoVanDonTraGhnTuDong(28);

        assertDoesNotThrow(() -> new TraHangGhnTuDongConfig(jdbc, traHang).taoVanDonChoYeuCauDaDuyet());

        verify(traHang).taoVanDonTraGhnTuDong(27);
        verify(traHang).taoVanDonTraGhnTuDong(28);
        verify(traHang).taoVanDonTraGhnTuDong(29);
    }

    @Test
    void loiLayDanhSachKhongLamDungLichChayNgam() {
        var jdbc = mock(JdbcTemplate.class);
        var traHang = mock(TraHangService.class);
        when(traHang.ghnTraHangSanSang()).thenReturn(true);
        when(jdbc.queryForList(contains("SELECT TOP 20 id FROM yeu_cau_tra_hang")))
                .thenThrow(new IllegalStateException("Database tạm thời không sẵn sàng"));

        assertDoesNotThrow(() -> new TraHangGhnTuDongConfig(jdbc, traHang).taoVanDonChoYeuCauDaDuyet());

        verify(traHang, never()).taoVanDonTraGhnTuDong(anyInt());
    }
}
