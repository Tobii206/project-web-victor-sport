package com.example.victorsport.Service;

import com.example.victorsport.Dto.BaoGiaGhn;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Service
public class GiaoHangGhnService {
    private final JdbcTemplate jdbc;
    private final GhnService ghn;
    @org.springframework.beans.factory.annotation.Autowired(required=false)
    private ChuongTrucTuyenService chuongTrucTuyen;
    public GiaoHangGhnService(JdbcTemplate jdbc,GhnService ghn){this.jdbc=jdbc;this.ghn=ghn;}
    public boolean dangBat(){return ghn.dangBat();}

    public record KhuVuc(String tinh, String xa) {}

    public KhuVuc layKhuVuc(int tinh, int xa) {
        return new KhuVuc(timTen(ghn.tinhMoi(), tinh), timTen(ghn.xaMoi(tinh), xa));
    }

    public void capNhatKichThuocKien(int id, long soDoi) {
        if (soDoi < 1 || soDoi > 1000) throw new IllegalArgumentException("Số lượng giao hàng phải từ 1 đến 1.000 đôi.");
        int[] kt = ghn.kichThuoc((int) soDoi);
        jdbc.update("""
            UPDATE van_don_ghn SET khoi_luong=?,dai=?,rong=?,cao=?,ngay_cap_nhat=SYSDATETIME()
            WHERE id_hoa_don=? AND ma_van_don IS NULL
            """, kt[0], kt[1], kt[2], kt[3], id);
    }

    public BaoGiaGhn baoGia(Map<Integer,Integer> gio,String ten,String sdt,String diaChi,String phuongThuc,
                            BigDecimal tienHang,int tinh,int xa) {
        var khuVuc = layKhuVuc(tinh, xa);
        String tenTinh=khuVuc.tinh(),tenXa=khuVuc.xa();
        long soDoi=gio.values().stream().mapToLong(Integer::longValue).sum();
        if(soDoi<1 || soDoi>1000) throw new IllegalArgumentException("Số lượng giao hàng không hợp lệ.");
        int[] kt=ghn.kichThuoc((int)soDoi);
        diaChi=diaChi.trim()+", "+tenXa+", "+tenTinh;
        if(diaChi.length()>255) throw new IllegalArgumentException("Tổng địa chỉ giao hàng tối đa 255 ký tự.");
        var body=body(ten,sdt,diaChi,tenTinh,tenXa,kt[0],kt[1],kt[2],kt[3],tienHang,
                "COD".equals(phuongThuc)?tienHang:BigDecimal.ZERO);
        var data=ghn.xemTruoc(body);
        return new BaoGiaGhn(gio,ten,sdt,diaChi,phuongThuc,tienHang,ghn.docPhi(data),tinh,xa,tenTinh,tenXa,
                kt[0],kt[1],kt[2],kt[3],Instant.now().plusSeconds(300));
    }
    private String timTen(List<Map<String,Object>> ds,int id) {
        return ds.stream().filter(r->String.valueOf(id).equals(r.get("id"))).map(r->r.get("ten").toString()).findFirst()
                .orElseThrow(()->new IllegalArgumentException("Địa chỉ GHN không khớp. Vui lòng chọn lại tỉnh và phường/xã."));
    }
    private Map<String,Object> body(String ten,String sdt,String diaChi,String tinh,String xa,
                                    int nang,int dai,int rong,int cao,BigDecimal giaTri,BigDecimal cod) {
        if(cod.signum()<0 || cod.compareTo(new BigDecimal("50000000"))>0)
            throw new IllegalArgumentException("Số tiền thu hộ GHN vượt giới hạn 50 triệu đồng.");
        var body=new LinkedHashMap<String,Object>();
        body.put("to_name",ten);body.put("to_phone",sdt);body.put("to_address",diaChi);
        body.put("to_province_name",tinh);body.put("to_ward_name",xa);body.put("is_new_to_address",true);
        body.put("payment_type_id",1);body.put("required_note","CHOXEMHANGKHONGTHU");body.put("service_type_id",2);
        body.put("content","Giày thể thao VictorSport");body.put("weight",nang);body.put("length",dai);body.put("width",rong);body.put("height",cao);
        body.put("insurance_value",giaTri.min(new BigDecimal("5000000")).intValueExact());body.put("cod_amount",cod.intValueExact());
        return body;
    }
    // Gọi trong cùng giao dịch tạo hóa đơn, chưa gửi yêu cầu tạo đơn cho GHN.
    public void luu(int id,BaoGiaGhn q) {
        jdbc.update("""
            INSERT INTO van_don_ghn(id_hoa_don,ma_don_shop,ten_tinh,ten_xa,khoi_luong,dai,rong,cao,phi_bao_gia)
            VALUES (?,?,?,?,?,?,?,?,?)
            """,id,"VS-"+id+"-"+UUID.randomUUID().toString().substring(0,12),q.tenTinh(),q.tenXa(),q.khoiLuong(),q.dai(),q.rong(),q.cao(),q.phi());
    }
    @Transactional
    public String taoVanDon(int id) {
        // Khóa cả hóa đơn và vận đơn để hai lần bấm không tạo hai vận đơn.
        var hd=jdbc.queryForList("SELECT * FROM hoa_don WITH (UPDLOCK,HOLDLOCK) WHERE id=? AND loai_don IN (1,2) AND ISNULL(xoa_mem,0)=0",id);
        if(hd.isEmpty()) throw new IllegalArgumentException("Không tìm thấy đơn online.");
        var dong=hd.get(0);
        var ds=jdbc.queryForList("SELECT * FROM van_don_ghn WITH (UPDLOCK,HOLDLOCK) WHERE id_hoa_don=?",id);
        if(ds.isEmpty()) throw new IllegalArgumentException("Đơn này chưa có địa chỉ và báo giá GHN. Chỉ đơn đặt qua luồng GHN mới tạo được vận đơn.");
        var vd=ds.get(0);
        int trangThai=((Number)dong.get("trang_thai_hien_tai")).intValue();
        if(trangThai==4 && vd.get("ma_van_don")!=null) return vd.get("ma_van_don").toString();
        if(trangThai!=3) throw new IllegalArgumentException("Chỉ tạo vận đơn khi đơn đang chuẩn bị hàng.");
        if(vd.get("ma_van_don")!=null) return vd.get("ma_van_don").toString();
        var thu=jdbc.queryForObject("SELECT ISNULL(SUM(so_tien),0) FROM giao_dich_thanh_toan WHERE id_hoa_don=? AND trang_thai=N'thanh_cong' AND ISNULL(xoa_mem,0)=0",BigDecimal.class,id);
        BigDecimal tong=(BigDecimal)dong.get("tong_tien_sau_giam"),conLai=tong.subtract(thu==null?BigDecimal.ZERO:thu).max(BigDecimal.ZERO);
        var pt=jdbc.queryForList("""
            SELECT TOP 1 pt.nha_cung_cap FROM giao_dich_thanh_toan gd JOIN phuong_thuc_thanh_toan pt ON pt.id=gd.id_phuong_thuc_thanh_toan
            WHERE gd.id_hoa_don=? AND gd.trang_thai<>N'da_huy' AND ISNULL(gd.xoa_mem,0)=0 ORDER BY gd.id DESC
            """,id);
        boolean cod=!pt.isEmpty() && "COD".equals(pt.get(0).get("nha_cung_cap"));
        if(!cod && conLai.signum()>0) throw new IllegalArgumentException("Đơn QR chưa được xác nhận thanh toán đủ.");
        var body=body(dong.get("ten_khach_hang").toString(),dong.get("so_dien_thoai_khach_hang").toString(),dong.get("dia_chi_khach_hang").toString(),
                vd.get("ten_tinh").toString(),vd.get("ten_xa").toString(),((Number)vd.get("khoi_luong")).intValue(),((Number)vd.get("dai")).intValue(),
                ((Number)vd.get("rong")).intValue(),((Number)vd.get("cao")).intValue(),(BigDecimal)dong.get("tong_tien"),cod?conLai:BigDecimal.ZERO);
        body.put("client_order_code",vd.get("ma_don_shop"));
        var data=ghn.taoDon(body);
        String ma=Objects.toString(data.get("order_code"),"");
        if(!ma.matches("[a-zA-Z0-9_-]{1,50}")) throw new IllegalStateException("GHN chưa trả mã vận đơn hợp lệ. Bạn có thể thử lại với cùng mã đơn shop.");
        jdbc.update("UPDATE van_don_ghn SET ma_van_don=?,trang_thai='ready_to_pick',phi_thuc_te=?,ngay_cap_nhat=SYSDATETIME() WHERE id_hoa_don=?",ma,ghn.docPhi(data),id);
        return ma;
    }
    @Transactional
    public void dongBo(int id) {
        var ds=jdbc.queryForList("SELECT ma_van_don,trang_thai FROM van_don_ghn WITH (UPDLOCK,HOLDLOCK) WHERE id_hoa_don=?",id);
        if(ds.isEmpty() || ds.get(0).get("ma_van_don")==null) throw new IllegalArgumentException("Đơn chưa có mã vận đơn GHN.");
        String ma=ds.get(0).get("ma_van_don").toString();
        String trangThaiCu=Objects.toString(ds.get(0).get("trang_thai"),"");
        var data=ghn.chiTietDon(ma);
        if(!ma.equals(data.get("order_code"))) throw new IllegalStateException("GHN trả thông tin không khớp vận đơn.");
        String trangThai=Objects.toString(data.get("status"),"");
        if(!trangThai.matches("[a-z_]{1,60}")) throw new IllegalStateException("Trạng thái GHN không hợp lệ.");
        jdbc.update("UPDATE van_don_ghn SET trang_thai=?,ngay_cap_nhat=SYSDATETIME() WHERE id_hoa_don=?",trangThai,id);
        if("delivered".equalsIgnoreCase(trangThai)) hoanTatDonDaGiao(id,"GHN xác nhận đã giao hàng thành công.");
        else if(laTrangThaiTraVe(trangThai) && !laTrangThaiTraVe(trangThaiCu)) {
            jdbc.update("INSERT INTO lich_su_hoa_don(id_hoa_don,trang_thai,ghi_chu,loai_nguoi_thuc_hien) VALUES(?,4,?,'he_thong')",
                    id,"GHN cập nhật: kiện hàng đang trả về cửa hàng ("+trangThai+"). Chờ admin xác nhận đã nhận hàng.");
            if(chuongTrucTuyen!=null) chuongTrucTuyen.donThayDoi(id);
        }
    }

    public static boolean laTrangThaiTraVe(String status) {
        return Set.of("waiting_to_return","return","return_transporting","return_sorting","returning","returned")
                .contains(Objects.toString(status,"").toLowerCase(Locale.ROOT));
    }

    @Transactional
    public void xacNhanNhanHangHoan(int idHoaDon,int idAdmin) {
        var rows=jdbc.queryForList("""
            SELECT hd.trang_thai_hien_tai,vd.trang_thai AS ghn_trang_thai,vd.da_nhan_hang_hoan
            FROM hoa_don hd WITH (UPDLOCK,HOLDLOCK)
            JOIN van_don_ghn vd WITH (UPDLOCK,HOLDLOCK) ON vd.id_hoa_don=hd.id
            WHERE hd.id=? AND hd.loai_don IN (1,2) AND hd.trang_thai_hien_tai=4
              AND vd.ma_van_don IS NOT NULL AND ISNULL(hd.xoa_mem,0)=0
            """,idHoaDon);
        if(rows.isEmpty()) throw new IllegalArgumentException("Không tìm thấy đơn đang vận chuyển có mã GHN hợp lệ.");
        var vanDon=rows.get(0);
        if(!"returned".equalsIgnoreCase(Objects.toString(vanDon.get("ghn_trang_thai"),"")))
            throw new IllegalArgumentException("Chỉ xác nhận nhận hàng sau khi GHN báo kiện hàng đã hoàn về cửa hàng.");
        Object daNhan=vanDon.get("da_nhan_hang_hoan");
        if(Boolean.TRUE.equals(daNhan) || "1".equals(Objects.toString(daNhan,"")))
            throw new IllegalArgumentException("Hàng hoàn của đơn này đã được nhận và cộng kho trước đó.");

        var items=jdbc.queryForList("""
            SELECT id_chi_tiet_san_pham,so_luong FROM hoa_don_chi_tiet
            WHERE id_hoa_don=? AND ISNULL(xoa_mem,0)=0 ORDER BY id_chi_tiet_san_pham,id
            """,idHoaDon);
        if(items.isEmpty()) throw new IllegalArgumentException("Đơn không có sản phẩm để nhập lại kho.");
        for(var item:items) {
            int qty=((Number)item.get("so_luong")).intValue();
            if(qty<1) throw new IllegalStateException("Số lượng sản phẩm trong đơn không hợp lệ.");
            int updated=jdbc.update("UPDATE chi_tiet_san_pham SET so_luong=ISNULL(so_luong,0)+? WHERE id=? AND ISNULL(so_luong,0)<=2147483647-?",qty,item.get("id_chi_tiet_san_pham"),qty);
            if(updated!=1) throw new IllegalStateException("Chưa thể cộng lại tồn kho cho toàn bộ sản phẩm. Không ghi nhận đã nhận hàng hoàn.");
        }
        int marked=jdbc.update("""
            UPDATE van_don_ghn SET da_nhan_hang_hoan=1,ngay_nhan_hang_hoan=SYSDATETIME(),nguoi_nhan_hang_hoan=?,ngay_cap_nhat=SYSDATETIME()
            WHERE id_hoa_don=? AND ISNULL(da_nhan_hang_hoan,0)=0
            """,idAdmin,idHoaDon);
        if(marked!=1) throw new IllegalArgumentException("Hàng hoàn đã được ghi nhận bởi người khác. Tải lại trang.");
        int canceled=jdbc.update("UPDATE hoa_don SET trang_thai_hien_tai=6,ngay_cap_nhat=SYSDATETIME(),nguoi_cap_nhat=? WHERE id=? AND trang_thai_hien_tai=4",idAdmin,idHoaDon);
        if(canceled!=1) throw new IllegalArgumentException("Trạng thái đơn đã thay đổi. Tải lại trang để kiểm tra.");
        jdbc.update("""
            INSERT INTO lich_su_hoa_don(id_hoa_don,trang_thai,ghi_chu,nguoi_cap_nhat,nguoi_thuc_hien,loai_nguoi_thuc_hien)
            VALUES (?,6,N'GHN hoàn hàng về cửa hàng; admin xác nhận đã nhận và hệ thống đã cộng lại tồn kho.',?,?,'nhan_vien')
            """,idHoaDon,idAdmin,idAdmin);
        if(chuongTrucTuyen!=null) chuongTrucTuyen.donThayDoi(idHoaDon);
    }

    @Transactional
    public void giaLapGiaoThanhCong(int id) {
        var don=jdbc.queryForList("""
            SELECT hd.trang_thai_hien_tai,vd.ma_van_don
            FROM hoa_don hd WITH (UPDLOCK,HOLDLOCK)
            JOIN van_don_ghn vd WITH (UPDLOCK,HOLDLOCK) ON vd.id_hoa_don=hd.id
            WHERE hd.id=? AND hd.loai_don IN (1,2) AND ISNULL(hd.xoa_mem,0)=0
            """,id);
        if(don.isEmpty()) throw new IllegalArgumentException("Không tìm thấy đơn online có vận đơn GHN.");
        if(((Number)don.get(0).get("trang_thai_hien_tai")).intValue()!=4)
            throw new IllegalArgumentException("Chỉ xác nhận đã giao cho đơn đang vận chuyển.");
        if(don.get(0).get("ma_van_don")==null)
            throw new IllegalArgumentException("Đơn chưa có mã vận đơn GHN.");

        jdbc.update("UPDATE van_don_ghn SET trang_thai='delivered',ngay_cap_nhat=SYSDATETIME() WHERE id_hoa_don=?",id);
        hoanTatDonDaGiao(id,"Cửa hàng xác nhận đơn đã giao thành công.");
    }

    private void hoanTatDonDaGiao(int id,String ghiChu) {
        var don=jdbc.queryForList("""
            SELECT trang_thai_hien_tai,tong_tien_sau_giam FROM hoa_don WITH (UPDLOCK,HOLDLOCK)
            WHERE id=? AND loai_don IN (1,2) AND ISNULL(xoa_mem,0)=0
            """,id);
        if(don.isEmpty() || ((Number)don.get(0).get("trang_thai_hien_tai")).intValue()!=4) return;

        int capNhat=jdbc.update("""
            UPDATE hoa_don SET trang_thai_hien_tai=5,ngay_cap_nhat=SYSDATETIME()
            WHERE id=? AND loai_don IN (1,2) AND trang_thai_hien_tai=4 AND ISNULL(xoa_mem,0)=0
            """,id);
        if(capNhat!=1) return;

        boolean thuCod=ghiNhanCodKhiGhnGiao(id,(BigDecimal)don.get(0).get("tong_tien_sau_giam"));
        jdbc.update("""
            INSERT INTO lich_su_hoa_don(id_hoa_don,trang_thai,ghi_chu,loai_nguoi_thuc_hien)
            VALUES (?,5,?,'he_thong')
            """,id,ghiChu+(thuCod?" Đã ghi nhận tiền COD.":""));
        if(chuongTrucTuyen!=null) chuongTrucTuyen.donThayDoi(id);
    }

    private boolean ghiNhanCodKhiGhnGiao(int id,BigDecimal tongTien) {
        var ptDon=jdbc.queryForList("""
            SELECT TOP 1 pt.nha_cung_cap FROM giao_dich_thanh_toan gd
            JOIN phuong_thuc_thanh_toan pt ON pt.id=gd.id_phuong_thuc_thanh_toan
            WHERE gd.id_hoa_don=? AND gd.trang_thai<>N'da_huy' AND ISNULL(gd.xoa_mem,0)=0 ORDER BY gd.id DESC
            """,id);
        if(ptDon.isEmpty() || !"COD".equals(ptDon.get(0).get("nha_cung_cap"))) return false;
        BigDecimal daThu=jdbc.queryForObject("""
            SELECT ISNULL(SUM(so_tien),0) FROM giao_dich_thanh_toan
            WHERE id_hoa_don=? AND trang_thai=N'thanh_cong' AND ISNULL(xoa_mem,0)=0
            """,BigDecimal.class,id);
        BigDecimal conLai=tongTien.subtract(daThu==null?BigDecimal.ZERO:daThu).max(BigDecimal.ZERO);
        if(conLai.signum()==0) return false;
        var ptCod=jdbc.queryForList("""
            SELECT TOP 1 id FROM phuong_thuc_thanh_toan
            WHERE nha_cung_cap=N'COD' AND trang_thai=1 AND ISNULL(xoa_mem,0)=0 ORDER BY id
            """);
        if(ptCod.isEmpty()) throw new IllegalStateException("Không tìm thấy phương thức COD để ghi nhận tiền thu hộ.");
        jdbc.update("""
            UPDATE giao_dich_thanh_toan SET trang_thai=N'da_huy',thoi_gian_cap_nhat=SYSDATETIME(),
                ghi_chu=N'GHN xác nhận giao hàng và thu hộ COD'
            WHERE id_hoa_don=? AND trang_thai=N'cho_thanh_toan' AND ISNULL(xoa_mem,0)=0
            """,id);
        jdbc.update("""
            INSERT INTO giao_dich_thanh_toan(id_hoa_don,id_phuong_thuc_thanh_toan,so_tien,trang_thai,ghi_chu)
            VALUES (?,?,?,N'thanh_cong',N'GHN xác nhận đã giao hàng và thu tiền COD')
            """,id,ptCod.get(0).get("id"),conLai);
        jdbc.update("UPDATE hoa_don SET ngay_thanh_toan=COALESCE(ngay_thanh_toan,SYSDATETIME()),ngay_cap_nhat=SYSDATETIME() WHERE id=?",id);
        return true;
    }
}
