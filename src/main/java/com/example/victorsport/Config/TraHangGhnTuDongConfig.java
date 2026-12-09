package com.example.victorsport.Config;

import com.example.victorsport.Service.TraHangService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Creates return GHN labels automatically after the store approves the return. */
@Component
public class TraHangGhnTuDongConfig {
    private static final Logger log = LoggerFactory.getLogger(TraHangGhnTuDongConfig.class);
    private final JdbcTemplate jdbc;
    private final TraHangService traHang;

    public TraHangGhnTuDongConfig(JdbcTemplate jdbc, TraHangService traHang) {
        this.jdbc = jdbc;
        this.traHang = traHang;
    }

    @Scheduled(initialDelay = 15000, fixedDelay = 15000)
    public void taoVanDonChoYeuCauDaDuyet() {
        if (!traHang.ghnTraHangSanSang()) return;
        try {
            var requests = jdbc.queryForList("""
                SELECT TOP 20 id FROM yeu_cau_tra_hang
                WHERE trang_thai='DA_XAC_NHAN' AND hinh_thuc_tra='GUI_HANG' AND ma_van_don IS NULL
                ORDER BY ngay_cap_nhat,id
                """);
            for (var row : requests) {
                int id = ((Number) row.get("id")).intValue();
                try {
                    traHang.taoVanDonTraGhnTuDong(id);
                } catch (RuntimeException ex) {
                    log.warn("Chưa tạo được vận đơn GHN cho yêu cầu trả hàng {}. Hệ thống sẽ thử lại tự động.", id);
                }
            }
        } catch (RuntimeException ex) {
            log.warn("Chưa lấy được danh sách yêu cầu trả hàng cần vận đơn GHN. Hệ thống sẽ thử lại tự động.");
        }
    }
}
