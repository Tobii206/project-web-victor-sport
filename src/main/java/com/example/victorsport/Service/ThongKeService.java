package com.example.victorsport.Service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ThongKeService {
    private final JdbcTemplate jdbc;
    public ThongKeService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public Map<String, Object> thongKe(LocalDate tuNgay, LocalDate denNgay, String kenh) {
        return thongKe(tuNgay, denNgay, kenh, null, "");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> thongKe(LocalDate tuNgay, LocalDate denNgay, String kenh, Integer trangThai, String thanhToan) {
        kiemTraKhoangNgay(tuNgay, denNgay);
        String loaiDon = switch (kenh) {
            case "online" -> " AND hd.loai_don=1 ";
            case "quay" -> " AND hd.loai_don IN (0,2) ";
            case "nhan-tai-quay" -> " AND hd.loai_don=0 ";
            case "quay-giao-hang" -> " AND hd.loai_don=2 ";
            case "tat-ca" -> "";
            default -> throw new IllegalArgumentException("Kênh bán hàng không hợp lệ.");
        };
        // Lọc theo ngày tạo đơn. Chỉ trạng thái 5 được tính vào doanh thu.
        String dieuKien = " WHERE ISNULL(hd.xoa_mem,0)=0 AND hd.ngay_tao>=? AND hd.ngay_tao<? " + loaiDon;
        List<Object> thamSoLoc = new ArrayList<>(List.of(tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay()));
        if (trangThai != null) {
            if (trangThai < 0 || trangThai > 6) throw new IllegalArgumentException("Trạng thái đơn không hợp lệ.");
            dieuKien += " AND hd.trang_thai_hien_tai=? ";
            thamSoLoc.add(trangThai);
        }
        if (!thanhToan.isEmpty()) {
            String phepSoSanh = switch (thanhToan) {
                case "da-thanh-toan" -> ">=";
                case "chua-thanh-toan" -> "<";
                default -> throw new IllegalArgumentException("Bộ lọc thanh toán không hợp lệ.");
            };
            dieuKien += """
                AND (SELECT ISNULL(SUM(gd.so_tien),0) FROM giao_dich_thanh_toan gd
                     WHERE gd.id_hoa_don=hd.id AND gd.trang_thai=N'thanh_cong' AND ISNULL(gd.xoa_mem,0)=0)
                """ + phepSoSanh + " ISNULL(hd.tong_tien_sau_giam,0) ";
        }
        Object[] thamSo = thamSoLoc.toArray();
        Map<String,Object> ketQua = new LinkedHashMap<>();
        var tongQuan = new LinkedHashMap<String,Object>(jdbc.queryForMap("""
                SELECT COUNT(*) AS so_don,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=5 THEN ISNULL(hd.tong_tien_sau_giam,0)-ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0) ELSE 0 END),0) AS doanh_thu,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=5 THEN 1 ELSE 0 END),0) AS hoan_tat,
                  ISNULL(SUM(hd.tong_tien_da_hoan),0) AS da_hoan_tien,
                  ISNULL(SUM(CASE WHEN hd.tong_tien_da_hoan>0 THEN 1 ELSE 0 END),0) AS don_co_hoan,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai BETWEEN 0 AND 4 THEN 1 ELSE 0 END),0) AS dang_xu_ly,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=0 THEN 1 ELSE 0 END),0) AS don_cho,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=6 THEN 1 ELSE 0 END),0) AS da_huy,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=1 THEN 1 ELSE 0 END),0) AS cho_xac_nhan,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=2 THEN 1 ELSE 0 END),0) AS da_xac_nhan,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=3 THEN 1 ELSE 0 END),0) AS chuan_bi,
                  ISNULL(SUM(CASE WHEN hd.trang_thai_hien_tai=4 THEN 1 ELSE 0 END),0) AS van_chuyen
                FROM hoa_don hd
                """ + dieuKien + " AND hd.trang_thai_hien_tai BETWEEN 0 AND 6", thamSo));
        BigDecimal tongDoanhThu = so(tongQuan.get("doanh_thu")), hoanTat = so(tongQuan.get("hoan_tat"));
        tongQuan.put("trung_binh_don", hoanTat.signum()==0 ? BigDecimal.ZERO : tongDoanhThu.divide(hoanTat,0,RoundingMode.HALF_UP));
        BigDecimal soDon = so(tongQuan.get("so_don"));
        tongQuan.put("ty_le_huy", soDon.signum()==0 ? BigDecimal.ZERO : so(tongQuan.get("da_huy")).multiply(new BigDecimal("100")).divide(soDon,1,RoundingMode.HALF_UP));
        ketQua.put("tongQuan", tongQuan);
        ketQua.put("chiSo", jdbc.queryForMap("""
                SELECT ISNULL(SUM(hang.so_doi),0) AS so_doi,
                  COUNT(DISTINCT hd.id_khach_hang) AS khach_mua,
                  ISNULL(SUM(hd.phi_van_chuyen),0) AS phi_ship,
                  ISNULL(SUM(hd.tong_tien_giam),0) AS uu_dai,
                  ISNULL(SUM(phi.phi_gui_tra),0) AS phi_gui_tra,
                  ISNULL(SUM(CASE WHEN
                    CASE WHEN thu.so_tien>hd.tong_tien_sau_giam THEN hd.tong_tien_sau_giam ELSE thu.so_tien END
                      -ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0)>0
                    THEN CASE WHEN thu.so_tien>hd.tong_tien_sau_giam THEN hd.tong_tien_sau_giam ELSE thu.so_tien END
                      -ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0) ELSE 0 END),0) AS da_thu
                FROM hoa_don hd
                OUTER APPLY (SELECT SUM(ct.so_luong-ISNULL(ct.so_luong_da_tra,0)) AS so_doi FROM hoa_don_chi_tiet ct
                  WHERE ct.id_hoa_don=hd.id AND ISNULL(ct.xoa_mem,0)=0) hang
                OUTER APPLY (SELECT ISNULL(SUM(gd.so_tien),0) AS so_tien FROM giao_dich_thanh_toan gd
                  WHERE gd.id_hoa_don=hd.id AND gd.trang_thai=N'thanh_cong' AND ISNULL(gd.xoa_mem,0)=0) thu
                OUTER APPLY (SELECT ISNULL(SUM(gt.phi_gui_tra),0) AS phi_gui_tra FROM giao_dich_hoan_tien gt
                  WHERE gt.id_hoa_don=hd.id) phi
                """ + dieuKien + " AND hd.trang_thai_hien_tai=5", thamSo));
        Object phiGuiTraThamChieu=ketQua.get("chiSo") instanceof Map<?,?> chiSo ? chiSo.get("phi_gui_tra") : null;
        BigDecimal phiGuiTra=so(phiGuiTraThamChieu);
        tongQuan.put("phi_gui_tra",phiGuiTra);
        tongQuan.put("doanh_thu_sau_chi_phi_gui_tra",tongDoanhThu.subtract(phiGuiTra));
        ketQua.put("theoKenh", jdbc.queryForList("""
                SELECT CASE WHEN hd.loai_don IN (0,2) THEN N'Tại quầy' ELSE N'Online' END AS kenh,
                  COUNT(*) AS so_don, SUM(ISNULL(hd.tong_tien_sau_giam,0)-ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0)) AS doanh_thu
                FROM hoa_don hd
                """ + dieuKien + " AND hd.trang_thai_hien_tai=5 GROUP BY CASE WHEN hd.loai_don IN (0,2) THEN N'Tại quầy' ELSE N'Online' END", thamSo));
        ketQua.put("khachHang", jdbc.queryForList("""
                SELECT TOP 5 hd.id_khach_hang, kh.ten_khach_hang, kh.ma_khach_hang,
                  COUNT(*) AS so_don, SUM(ISNULL(hd.tong_tien_sau_giam,0)-ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0)) AS chi_tieu
                FROM hoa_don hd JOIN khach_hang kh ON kh.id=hd.id_khach_hang
                """ + dieuKien + " AND hd.trang_thai_hien_tai=5 GROUP BY hd.id_khach_hang,kh.ten_khach_hang,kh.ma_khach_hang ORDER BY chi_tieu DESC,hd.id_khach_hang", thamSo));
        ketQua.put("tonKho", jdbc.queryForMap("""
                SELECT COUNT(*) AS so_mau, ISNULL(SUM(ct.so_luong),0) AS so_doi,
                  ISNULL(SUM(CASE WHEN ct.so_luong=0 THEN 1 ELSE 0 END),0) AS het_hang,
                  ISNULL(SUM(CASE WHEN ct.so_luong BETWEEN 1 AND 5 THEN 1 ELSE 0 END),0) AS sap_het
                FROM chi_tiet_san_pham ct JOIN san_pham sp ON sp.id=ct.id_san_pham
                WHERE ISNULL(ct.xoa_mem,0)=0 AND ct.trang_thai=1 AND ISNULL(sp.xoa_mem,0)=0 AND sp.trang_thai_kinh_doanh=1
                """));
        ketQua.put("canhBaoTonKho", jdbc.queryForList("""
                SELECT TOP 30 sp.id AS id_san_pham, sp.ma_san_pham, sp.ten_san_pham,
                  ct.id AS id_bien_the,
                  CASE ct.doi_tuong WHEN 'NAM' THEN N'Nam' WHEN 'NU' THEN N'Nữ' ELSE N'Unisex' END AS ten_gioi_tinh,
                  ms.ten_mau_sac, kt.ten_kich_thuoc, ct.so_luong
                FROM chi_tiet_san_pham ct JOIN san_pham sp ON sp.id=ct.id_san_pham
                JOIN mau_sac ms ON ms.id=ct.id_mau_sac JOIN kich_thuoc kt ON kt.id=ct.id_kich_thuoc
                WHERE ISNULL(ct.xoa_mem,0)=0 AND ct.trang_thai=1 AND ISNULL(ct.so_luong,0)<=5
                  AND ISNULL(sp.xoa_mem,0)=0 AND sp.trang_thai_kinh_doanh=1
                ORDER BY CASE WHEN ISNULL(ct.so_luong,0)=0 THEN 0 ELSE 1 END,ct.so_luong,sp.ten_san_pham,kt.ten_kich_thuoc
                """));
        var theoNgay = jdbc.queryForList("""
                SELECT CAST(hd.ngay_tao AS DATE) AS ngay,
                  SUM(ISNULL(hd.tong_tien_sau_giam,0)-ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0)) AS doanh_thu, COUNT(*) AS so_don
                FROM hoa_don hd
                """ + dieuKien + " AND hd.trang_thai_hien_tai=5 GROUP BY CAST(hd.ngay_tao AS DATE) ORDER BY ngay", thamSo);
        Map<LocalDate,Map<String,Object>> theoNgayMap = new HashMap<>();
        BigDecimal caoNhat = BigDecimal.ONE;
        for (var dong : theoNgay) {
            LocalDate ngay = LocalDate.parse(dong.get("ngay").toString());
            theoNgayMap.put(ngay, dong);
            caoNhat = caoNhat.max((BigDecimal) dong.get("doanh_thu"));
        }
        List<Map<String,Object>> bieuDo = new ArrayList<>();
        for (LocalDate ngay = tuNgay; !ngay.isAfter(denNgay); ngay = ngay.plusDays(1)) {
            var dong = theoNgayMap.getOrDefault(ngay, Map.of("doanh_thu", BigDecimal.ZERO, "so_don", 0));
            BigDecimal doanhThu = (BigDecimal) dong.get("doanh_thu");
            bieuDo.add(Map.of("ngay", ngay.toString(), "nhan", ngay.getDayOfMonth()+"/"+ngay.getMonthValue(),
                    "doanh_thu", doanhThu, "so_don", dong.get("so_don"),
                    "cao", doanhThu.multiply(BigDecimal.valueOf(100)).divide(caoNhat, 2, RoundingMode.HALF_UP)));
        }
        ketQua.put("bieuDo", bieuDo);
        ketQua.put("banChay", jdbc.queryForList("""
                SELECT TOP 10 sp.id, sp.ma_san_pham, sp.ten_san_pham,
                  SUM(ct.so_luong-ISNULL(ct.so_luong_da_tra,0)) AS so_luong, SUM(ct.don_gia*(ct.so_luong-ISNULL(ct.so_luong_da_tra,0))) AS tien_hang
                FROM hoa_don hd JOIN hoa_don_chi_tiet ct ON ct.id_hoa_don=hd.id AND ISNULL(ct.xoa_mem,0)=0
                JOIN chi_tiet_san_pham mau ON mau.id=ct.id_chi_tiet_san_pham
                JOIN san_pham sp ON sp.id=mau.id_san_pham
                """ + dieuKien + " AND hd.trang_thai_hien_tai=5 GROUP BY sp.id,sp.ma_san_pham,sp.ten_san_pham ORDER BY so_luong DESC,sp.id", thamSo));
        LocalDate kyTruocBatDau = tuNgay.minusDays(ChronoUnit.DAYS.between(tuNgay, denNgay) + 1);
        LocalDate kyTruocKetThuc = tuNgay;
        var tiemNang = new ArrayList<>(jdbc.queryForList("""
                SELECT sp.id,sp.ma_san_pham,sp.ten_san_pham,
                  SUM(CASE WHEN hd.ngay_tao>=? AND hd.ngay_tao<? THEN ct.so_luong-ISNULL(ct.so_luong_da_tra,0) ELSE 0 END) AS so_luong_ky,
                  SUM(CASE WHEN hd.ngay_tao>=? AND hd.ngay_tao<? THEN ct.so_luong-ISNULL(ct.so_luong_da_tra,0) ELSE 0 END) AS so_luong_ky_truoc
                FROM hoa_don hd JOIN hoa_don_chi_tiet ct ON ct.id_hoa_don=hd.id AND ISNULL(ct.xoa_mem,0)=0
                JOIN chi_tiet_san_pham mau ON mau.id=ct.id_chi_tiet_san_pham
                JOIN san_pham sp ON sp.id=mau.id_san_pham
                WHERE ISNULL(hd.xoa_mem,0)=0 AND hd.trang_thai_hien_tai=5
                  AND hd.ngay_tao>=? AND hd.ngay_tao<? """ + loaiDon + """
                GROUP BY sp.id,sp.ma_san_pham,sp.ten_san_pham
                HAVING SUM(CASE WHEN hd.ngay_tao>=? AND hd.ngay_tao<? THEN ct.so_luong-ISNULL(ct.so_luong_da_tra,0) ELSE 0 END)>0
                """, tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay(),
                kyTruocBatDau.atStartOfDay(), kyTruocKetThuc.atStartOfDay(),
                kyTruocBatDau.atStartOfDay(), denNgay.plusDays(1).atStartOfDay(),
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay()));
        for (var sp : tiemNang) {
            BigDecimal hienTai = so(sp.get("so_luong_ky"));
            BigDecimal truoc = so(sp.get("so_luong_ky_truoc"));
            BigDecimal tang = hienTai.subtract(truoc);
            BigDecimal phanTram = truoc.signum() == 0 ? new BigDecimal("100")
                    : tang.multiply(new BigDecimal("100")).divide(truoc, 1, RoundingMode.HALF_UP);
            sp.put("so_luong_tang", tang);
            sp.put("tang_truong", phanTram);
            sp.put("moi_phat_sinh", truoc.signum() == 0);
        }
        tiemNang.removeIf(sp -> so(sp.get("so_luong_tang")).signum() <= 0);
        tiemNang.sort((x,y) -> {
            int tangTruong = so(y.get("tang_truong")).compareTo(so(x.get("tang_truong")));
            return tangTruong != 0 ? tangTruong : so(y.get("so_luong_ky")).compareTo(so(x.get("so_luong_ky")));
        });
        ketQua.put("sanPhamTiemNang", tiemNang.stream().limit(10).toList());
        return ketQua;
    }

    public static void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null || tuNgay.isAfter(denNgay))
            throw new IllegalArgumentException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc.");
        if (ChronoUnit.DAYS.between(tuNgay,denNgay)>365 || denNgay.getYear()>9998 || tuNgay.getYear()<1900)
            throw new IllegalArgumentException("Vui lòng chọn khoảng thời gian tối đa 366 ngày, từ năm 1900.");
    }

    private static BigDecimal so(Object value) {
        return value instanceof Number ? new BigDecimal(value.toString()) : BigDecimal.ZERO;
    }
}
