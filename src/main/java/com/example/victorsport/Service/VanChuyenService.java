package com.example.victorsport.Service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class VanChuyenService {
    private final JdbcTemplate jdbc;
    public VanChuyenService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public Map<String,Object> danhSach(String tuKhoa, Integer trangThai, int trang) {
        if (trangThai != null && (trangThai < 1 || trangThai > 6))
            throw new IllegalArgumentException("Trạng thái vận chuyển không hợp lệ.");
        if (trang < 1 || trang > 100000) throw new IllegalArgumentException("Số trang không hợp lệ.");
        String loc = " WHERE loai_don IN (1,2) AND trang_thai_hien_tai BETWEEN 1 AND 6 AND ISNULL(xoa_mem,0)=0 ";
        List<Object> thamSo = new ArrayList<>();
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            if (tuKhoa.length()>100) throw new IllegalArgumentException("Từ khóa tối đa 100 ký tự.");
            loc += " AND (ma_hoa_don LIKE ? OR ten_khach_hang COLLATE Vietnamese_100_CI_AI LIKE ? OR so_dien_thoai_khach_hang LIKE ?) ";
            for (int i=0;i<3;i++) thamSo.add("%"+tuKhoa.trim()+"%");
        }
        if (trangThai != null) { loc += " AND trang_thai_hien_tai=? "; thamSo.add(trangThai); }
        var tongQuan = jdbc.queryForMap("""
                SELECT COUNT(*) AS so_don,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=1 THEN 1 ELSE 0 END),0) AS cho_xac_nhan,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=2 THEN 1 ELSE 0 END),0) AS da_xac_nhan,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=3 THEN 1 ELSE 0 END),0) AS dang_chuan_bi,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=4 THEN 1 ELSE 0 END),0) AS dang_giao,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=4 AND vd.trang_thai IN ('waiting_to_return','return','return_transporting','return_sorting','returning','returned') AND ISNULL(vd.da_nhan_hang_hoan,0)=0 THEN 1 ELSE 0 END),0) AS dang_hoan_ve,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=5 THEN 1 ELSE 0 END),0) AS da_nhan,
                  ISNULL(SUM(CASE WHEN trang_thai_hien_tai=6 THEN 1 ELSE 0 END),0) AS da_huy
                FROM hoa_don LEFT JOIN van_don_ghn vd ON vd.id_hoa_don=hoa_don.id
                """ + loc, thamSo.toArray());
        int soTrang = Math.max(1, (((Number)tongQuan.get("so_don")).intValue()+19)/20);
        int trangHienTai = Math.min(trang,soTrang);
        thamSo.add((trangHienTai-1)*20);
        var donHang = jdbc.queryForList("""
                SELECT id,ma_hoa_don,ten_khach_hang,so_dien_thoai_khach_hang,dia_chi_khach_hang,
                  ngay_tao,phi_van_chuyen,tong_tien_sau_giam,trang_thai_hien_tai,
                  vd.id_hoa_don AS ghn_id_hoa_don,vd.ma_van_don,vd.trang_thai AS ghn_trang_thai,vd.phi_thuc_te,
                  CASE WHEN vd.trang_thai IN ('waiting_to_return','return','return_transporting','return_sorting','returning','returned') AND ISNULL(vd.da_nhan_hang_hoan,0)=0 THEN 1 ELSE 0 END AS dang_tra_ve,
                  ISNULL(vd.da_nhan_hang_hoan,0) AS da_nhan_hang_hoan,
                  CASE WHEN COALESCE(pt.nha_cung_cap,CASE WHEN hoa_don.ghi_chu LIKE N'%COD%' THEN N'COD' END)=N'COD' THEN 1 ELSE 0 END AS la_cod,
                  ISNULL(thu.da_thu,0) AS da_thu,
                  CASE WHEN trang_thai_hien_tai=4 AND vd.trang_thai IN ('waiting_to_return','return','return_transporting','return_sorting','returning','returned') AND ISNULL(vd.da_nhan_hang_hoan,0)=0 THEN N'Đang trả hàng về cửa hàng'
                    ELSE CASE trang_thai_hien_tai WHEN 1 THEN N'Chờ xác nhận' WHEN 2 THEN N'Đã xác nhận đơn'
                    WHEN 3 THEN N'Đang chuẩn bị hàng' WHEN 4 THEN N'Đang vận chuyển'
                    WHEN 5 THEN N'Đã nhận hàng' WHEN 6 THEN N'Đã hủy' END END AS ten_trang_thai
                FROM hoa_don LEFT JOIN van_don_ghn vd ON vd.id_hoa_don=hoa_don.id
                OUTER APPLY (SELECT TOP 1 pt.nha_cung_cap FROM giao_dich_thanh_toan gd
                    JOIN phuong_thuc_thanh_toan pt ON pt.id=gd.id_phuong_thuc_thanh_toan
                    WHERE gd.id_hoa_don=hoa_don.id AND gd.trang_thai<>N'da_huy' AND ISNULL(gd.xoa_mem,0)=0
                    ORDER BY gd.id DESC) pt
                OUTER APPLY (SELECT ISNULL(SUM(so_tien),0) AS da_thu FROM giao_dich_thanh_toan
                    WHERE id_hoa_don=hoa_don.id AND trang_thai=N'thanh_cong' AND ISNULL(xoa_mem,0)=0) thu
                """ + loc + " ORDER BY ngay_tao DESC,id DESC OFFSET ? ROWS FETCH NEXT 20 ROWS ONLY", thamSo.toArray());
        return Map.of("tongQuan",tongQuan,"donHang",donHang,"trang",trangHienTai,"soTrang",soTrang);
    }
}
