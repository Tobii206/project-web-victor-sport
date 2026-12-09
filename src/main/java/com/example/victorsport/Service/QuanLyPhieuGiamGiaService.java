package com.example.victorsport.Service;

import com.example.victorsport.Dto.PhieuGiamGiaForm;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.LocalDate;
import java.time.ZoneId;

@Service
public class QuanLyPhieuGiamGiaService {
    private final JdbcTemplate jdbc;
    public QuanLyPhieuGiamGiaService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Map<String,Object>> tim(String tuKhoa, String trangThai) {
        return tim(tuKhoa,trangThai,"","","");
    }
    public List<Map<String,Object>> tim(String tuKhoa, String trangThai,String loai) {
        return tim(tuKhoa,trangThai,loai,"","");
    }
    public List<Map<String,Object>> tim(String tuKhoa,String trangThai,String kieuGiam,String tuNgay,String denNgay) {
        String sql = "SELECT * FROM phieu_giam_gia WHERE ISNULL(xoa_mem,0)=0 AND ISNULL(ap_dung_van_chuyen,0)=0 AND (ten_phieu_giam_gia COLLATE Vietnamese_100_CI_AI LIKE ? OR ma_phieu_giam_gia LIKE ?)";
        List<Object> args = new ArrayList<>();
        args.add("%" + tuKhoa.trim() + "%"); args.add("%" + tuKhoa.trim() + "%");
        var homNay=LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));
        if ("0".equals(trangThai) || "1".equals(trangThai)) {
            sql += " AND trang_thai=? AND ngay_ket_thuc>=?";
            args.add(Integer.valueOf(trangThai));args.add(homNay);
            if("1".equals(trangThai)) {sql+=" AND ngay_bat_dau<=?";args.add(homNay);}
        } else if("2".equals(trangThai)) {sql+=" AND ngay_ket_thuc<?";args.add(homNay);}
        else if("3".equals(trangThai)) {
            sql+=" AND trang_thai=1 AND ngay_bat_dau>? AND ngay_ket_thuc>=?";
            args.add(homNay);args.add(homNay);
        }
        if("TIEN".equals(kieuGiam)||"PHAN_TRAM".equals(kieuGiam)){sql+=" AND loai_phieu_giam_gia=?";args.add("TIEN".equals(kieuGiam)?1:0);}
        LocalDate tu=parseNgay(tuNgay),den=parseNgay(denNgay);
        if(tu!=null&&den!=null&&tu.isAfter(den))throw new IllegalArgumentException("Ngày kết thúc lọc phải bằng hoặc sau ngày bắt đầu.");
        if(tu!=null&&den!=null){sql+=" AND ngay_bat_dau<=? AND ngay_ket_thuc>=?";args.add(den);args.add(tu);}
        else if(tu!=null){sql+=" AND ngay_ket_thuc>=?";args.add(tu);}
        else if(den!=null){sql+=" AND ngay_bat_dau<=?";args.add(den);}
        return jdbc.queryForList(sql + " ORDER BY id DESC", args.toArray()).stream()
                .map(d->themTrangThai(d,homNay)).toList();
    }

    private static LocalDate parseNgay(String value){if(value==null||value.isBlank())return null;try{return LocalDate.parse(value.trim());}catch(java.time.format.DateTimeParseException e){throw new IllegalArgumentException("Ngày lọc không hợp lệ.");}}

    private Map<String,Object> themTrangThai(Map<String,Object> data,LocalDate homNay) {
        var result=new LinkedHashMap<>(data);
        String ten=QuanLyDotGiamGiaService.tenTrangThai(data,homNay);
        result.put("ten_trang_thai",ten);
        result.put("het_han","Hết hạn".equals(ten));
        result.put("sap_mo","Sắp mở".equals(ten));
        return result;
    }

    public Map<String,Object> lay(int id) {
        var ds = jdbc.queryForList("SELECT * FROM phieu_giam_gia WHERE id=? AND ISNULL(xoa_mem,0)=0", id);
        if (ds.isEmpty()) throw new IllegalArgumentException("Không tìm thấy phiếu giảm giá.");
        return themTrangThai(ds.get(0),LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")));
    }

    @Transactional
    public int luu(Integer id, PhieuGiamGiaForm f) {
        KiemTraUuDai.kiemTra(f.getLoai_phieu_giam_gia(), f.getGia_tri_giam_gia(), f.getNgay_bat_dau(), f.getNgay_ket_thuc());
        if(f.getAp_dung_van_chuyen()==null || f.getAp_dung_van_chuyen()!=0)
            throw new IllegalArgumentException("Chỉ hỗ trợ phiếu giảm tiền hàng.");
        int haNoi=0;
        if (id == null) {
            return jdbc.queryForObject("""
                INSERT INTO phieu_giam_gia (ten_phieu_giam_gia,loai_phieu_giam_gia,gia_tri_giam_gia,
                    so_tien_giam_toi_da,hoa_don_toi_thieu,so_luong_su_dung,ngay_bat_dau,ngay_ket_thuc,trang_thai,mo_ta,ap_dung_van_chuyen,chi_ap_dung_ha_noi)
                OUTPUT INSERTED.id VALUES (?,?,?,?,?,?,?,?,?,?,?,?)
                """, Integer.class, f.getTen_phieu_giam_gia(), f.getLoai_phieu_giam_gia(), f.getGia_tri_giam_gia(),
                    f.getSo_tien_giam_toi_da(), f.getHoa_don_toi_thieu(), f.getSo_luong_su_dung(),
                    f.getNgay_bat_dau(), f.getNgay_ket_thuc(), f.getTrang_thai(), f.getMo_ta(),f.getAp_dung_van_chuyen(),haNoi);
        }
        if (f.getSo_luong_cu() == null) throw new IllegalArgumentException("Vui lòng tải lại phiếu giảm giá trước khi sửa.");
        // Không ghi đè số lượt nếu có khách vừa sử dụng phiếu.
        int dong = jdbc.update("""
                UPDATE phieu_giam_gia SET ten_phieu_giam_gia=?,loai_phieu_giam_gia=?,gia_tri_giam_gia=?,
                    so_tien_giam_toi_da=?,hoa_don_toi_thieu=?,so_luong_su_dung=?,ngay_bat_dau=?,ngay_ket_thuc=?,trang_thai=?,mo_ta=?,ap_dung_van_chuyen=?,chi_ap_dung_ha_noi=?
                WHERE id=? AND ISNULL(xoa_mem,0)=0 AND ISNULL(ap_dung_van_chuyen,0)=0 AND so_luong_su_dung=?
                """, f.getTen_phieu_giam_gia(), f.getLoai_phieu_giam_gia(), f.getGia_tri_giam_gia(),
                    f.getSo_tien_giam_toi_da(), f.getHoa_don_toi_thieu(), f.getSo_luong_su_dung(),
                    f.getNgay_bat_dau(), f.getNgay_ket_thuc(), f.getTrang_thai(), f.getMo_ta(),f.getAp_dung_van_chuyen(),haNoi, id, f.getSo_luong_cu());
        if (dong != 1) throw new IllegalArgumentException("Phiếu hoặc số lượt sử dụng đã thay đổi. Vui lòng tải lại trang.");
        return id;
    }

    public void ngung(int id) {
        if (jdbc.update("UPDATE phieu_giam_gia SET trang_thai=0 WHERE id=? AND ISNULL(xoa_mem,0)=0", id) != 1)
            throw new IllegalArgumentException("Không tìm thấy phiếu giảm giá.");
    }
}
