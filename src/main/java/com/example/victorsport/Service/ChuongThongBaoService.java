package com.example.victorsport.Service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class ChuongThongBaoService {
    @org.springframework.beans.factory.annotation.Autowired
    private ChuongTrucTuyenService trucTuyen;
    private final JdbcTemplate jdbc;
    public ChuongThongBaoService(JdbcTemplate jdbc) { this.jdbc=jdbc; }

    // Dùng lịch sử đơn đã lưu trong giao dịch, tránh báo đơn bị rollback.
    private String dieuKien(boolean admin) {
        return " FROM lich_su_hoa_don ls JOIN hoa_don hd ON hd.id=ls.id_hoa_don "
            + " WHERE ISNULL(ls.xoa_mem,0)=0 AND ISNULL(hd.xoa_mem,0)=0 AND (hd.loai_don IN (1,2)"
            + (admin?" OR ls.ghi_chu LIKE N'Trả hàng TH%'":"") + ")"
            + " AND ls.trang_thai IN (1,2,3,4,5,6)" + (admin?"":" AND hd.id_khach_hang=?");
    }
    private String cotChu(boolean admin) { return admin?"id_nhan_vien":"id_khach_hang"; }
    private String chuaDoc(boolean admin) {
        return admin
            ? " AND NOT EXISTS (SELECT 1 FROM thong_bao_da_doc d WHERE d.id_lich_su=ls.id AND d.id_nhan_vien IS NOT NULL)"
            : " AND NOT EXISTS (SELECT 1 FROM thong_bao_da_doc d WHERE d.id_lich_su=ls.id AND d.id_khach_hang=?)";
    }
    public Map<String,Object> danhSach(boolean admin,int chu) {
        String sql="SELECT TOP 20 ls.id,hd.id AS id_hoa_don,hd.ma_hoa_don,ls.trang_thai,ls.ghi_chu,"
            +"CONVERT(VARCHAR(19),ls.thoi_gian,126) AS thoi_gian,"
            +(admin
                ? "CASE WHEN EXISTS (SELECT 1 FROM thong_bao_da_doc d WHERE d.id_lich_su=ls.id AND d.id_nhan_vien IS NOT NULL) THEN 1 ELSE 0 END AS da_doc"
                : "CASE WHEN EXISTS (SELECT 1 FROM thong_bao_da_doc d WHERE d.id_lich_su=ls.id AND d.id_khach_hang=?) THEN 1 ELSE 0 END AS da_doc")
            +dieuKien(admin)+" ORDER BY ls.id DESC";
        var ds=jdbc.queryForList(sql,admin?new Object[]{ }:new Object[]{chu,chu});
        var maTra=java.util.regex.Pattern.compile("^Trả hàng TH([0-9]+) · (.+)$");
        for(var dong:ds) {
            String note=Objects.toString(dong.get("ghi_chu"),"");var match=maTra.matcher(note);
            if(match.matches()) {
                String idYeuCau=match.group(1);
                dong.put("tieu_de","Trả hàng · TH"+idYeuCau);
                dong.put("ghi_chu",match.group(2));
                dong.put("duong_dan",(admin?"/quan-ly/tra-hang/":"/tra-hang/")+idYeuCau);
            } else {
                dong.put("tieu_de",Objects.toString(dong.get("ma_hoa_don"),"")+" · Đơn hàng");
                dong.put("duong_dan",(admin?"/quan-ly/hoa-don/":"/don-hang/")+dong.get("id_hoa_don"));
            }
        }
        Integer dem=jdbc.queryForObject("SELECT COUNT(*)"+dieuKien(admin)+chuaDoc(admin),Integer.class,
            admin?new Object[]{ }:new Object[]{chu,chu});
        return Map.of("danhSach",ds,"chuaDoc",dem==null?0:dem);
    }
    @Transactional
    public void danhDau(boolean admin,int chu,int id,boolean tatCa) {
        if(id<=0) throw new IllegalArgumentException("Thông báo không hợp lệ.");
        // Giới hạn theo ID đã hiển thị để không đọc nhầm thông báo vừa đến.
        String sql="INSERT INTO thong_bao_da_doc(id_lich_su,"+cotChu(admin)+") SELECT ls.id,?"
            +dieuKien(admin)+" AND ls.id"+(tatCa?"<=?":"=?")
            +(admin
                ? " AND NOT EXISTS (SELECT 1 FROM thong_bao_da_doc d WITH (UPDLOCK,HOLDLOCK) WHERE d.id_lich_su=ls.id AND d.id_nhan_vien IS NOT NULL)"
                : " AND NOT EXISTS (SELECT 1 FROM thong_bao_da_doc d WITH (UPDLOCK,HOLDLOCK) WHERE d.id_lich_su=ls.id AND d.id_khach_hang=?)");
        jdbc.update(sql,admin?new Object[]{chu,id}:new Object[]{chu,chu,id,chu});
        if(trucTuyen!=null) trucTuyen.daDoc(admin,chu);
    }
}
