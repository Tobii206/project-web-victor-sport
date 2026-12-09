package com.example.victorsport.Service;

import com.example.victorsport.Service.TraHangService.Quyen;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Đổi size/màu cho hàng nguyên vẹn; lỗi do cửa hàng tiếp tục xử lý qua luồng trả hàng. */
@Service
public class DoiHangService {
    public static final List<String> LY_DO=List.of("Sai size","Sai màu");
    public static final Map<String,String> TRANG_THAI;
    static {
        var m=new LinkedHashMap<String,String>();
        m.put("CHO_XAC_NHAN","Chờ duyệt yêu cầu");m.put("DA_XAC_NHAN","Đã chấp nhận đổi hàng");
        m.put("DANG_GUI_HANG","Khách đang gửi hàng về");m.put("DA_NHAN_HANG","Cửa hàng đã nhận hàng");
        m.put("DA_DOI_HANG","Đã đổi hàng");m.put("TU_CHOI","Đã từ chối");m.put("DA_HUY","Đã hủy yêu cầu");
        TRANG_THAI=Collections.unmodifiableMap(m);
    }
    private final JdbcTemplate jdbc;
    @org.springframework.beans.factory.annotation.Autowired(required=false) private ChuongTrucTuyenService chuong;
    @org.springframework.beans.factory.annotation.Autowired(required=false) private GhnService ghn;
    public DoiHangService(JdbcTemplate jdbc){this.jdbc=jdbc;}
    private static int n(Object v){return v instanceof Number x?x.intValue():0;}
    private static String text(Object v){return Objects.toString(v,"");}
    private static String clean(String v,int min,int max,String label){v=v==null?"":v.trim();if(v.length()<min||v.length()>max)throw new IllegalArgumentException(label+" phải có từ "+min+" đến "+max+" ký tự.");return v;}
    private void staff(Quyen q){
        if(q==null||q.nhanVien()==null||jdbc.queryForList("""
            SELECT nv.id FROM nhan_vien nv JOIN quyen_han q ON q.id=nv.id_quyen_han
            WHERE nv.id=? AND nv.trang_thai=1 AND ISNULL(nv.xoa_mem,0)=0 AND q.trang_thai=1 AND ISNULL(q.xoa_mem,0)=0
              AND (q.ten_quyen_han=N'Quản trị viên' OR EXISTS (
                SELECT 1 FROM quyen_han_chuc_nang qcn JOIN chuc_nang cn ON cn.id=qcn.id_chuc_nang
                WHERE qcn.id_quyen_han=q.id AND ISNULL(qcn.xoa_mem,0)=0 AND cn.ma_chuc_nang='ORDER_WRITE'
                  AND ISNULL(cn.xoa_mem,0)=0 AND ISNULL(cn.trang_thai,1)=1))
            """,q.nhanVien()).isEmpty())throw new IllegalArgumentException("Bạn không có quyền xử lý đổi hàng.");
    }
    private Map<String,Object> don(int id,Quyen q,boolean lock){
        if(id<=0||q==null)throw new IllegalArgumentException("Không tìm thấy đơn hàng.");
        String scope="";var args=new ArrayList<Object>();args.add(id);
        if(q.nhanVien()!=null)staff(q);
        else if(q.khach()!=null){scope=" AND hd.id_khach_hang=? AND EXISTS(SELECT 1 FROM khach_hang kh WHERE kh.id=hd.id_khach_hang AND ISNULL(kh.xoa_mem,0)=0 AND kh.trang_thai=1)";args.add(q.khach());}
        else if(q.vangLai())scope=" AND hd.id_khach_hang IS NULL AND hd.loai_don IN (1,2)";
        else throw new IllegalArgumentException("Không tìm thấy đơn hàng của bạn.");
        var ds=jdbc.queryForList("""
            SELECT hd.*,pay.da_thu,recv.ngay_nhan,
              CASE WHEN recv.ngay_nhan>=DATEADD(DAY,-15,SYSDATETIME()) AND recv.ngay_nhan<=SYSDATETIME() THEN 1 ELSE 0 END AS con_han
            FROM hoa_don hd
            """+(lock?" WITH (UPDLOCK,HOLDLOCK) ":"")+"""
            OUTER APPLY(SELECT ISNULL(SUM(gd.so_tien),0) da_thu FROM giao_dich_thanh_toan gd WHERE gd.id_hoa_don=hd.id AND gd.trang_thai=N'thanh_cong' AND ISNULL(gd.xoa_mem,0)=0) pay
            OUTER APPLY(SELECT COALESCE((SELECT MIN(ls.thoi_gian) FROM lich_su_hoa_don ls WHERE ls.id_hoa_don=hd.id AND ls.trang_thai=5 AND ISNULL(ls.xoa_mem,0)=0),CASE WHEN hd.loai_don=0 THEN hd.ngay_thanh_toan END) ngay_nhan) recv
            WHERE hd.id=? AND ISNULL(hd.xoa_mem,0)=0
            """+scope,args.toArray());
        if(ds.isEmpty())throw new IllegalArgumentException("Không tìm thấy đơn hàng của bạn.");
        return new HashMap<>(ds.get(0));
    }
    private List<Map<String,Object>> dong(int order){return jdbc.queryForList("""
        SELECT hdct.id,hdct.id_hoa_don,hdct.id_chi_tiet_san_pham,hdct.so_luong,hdct.don_gia,
          ISNULL(hdct.so_luong_da_tra,0) so_luong_da_tra,hdct.so_luong-ISNULL(hdct.so_luong_da_tra,0) con_doi,
          sp.id id_san_pham,sp.ten_san_pham,mau.doi_tuong,mau.gia_ban gia_mau,ms.ten_mau_sac,kt.ten_kich_thuoc
        FROM hoa_don_chi_tiet hdct JOIN chi_tiet_san_pham mau ON mau.id=hdct.id_chi_tiet_san_pham
        JOIN san_pham sp ON sp.id=mau.id_san_pham LEFT JOIN mau_sac ms ON ms.id=mau.id_mau_sac LEFT JOIN kich_thuoc kt ON kt.id=mau.id_kich_thuoc
        WHERE hdct.id_hoa_don=? AND ISNULL(hdct.xoa_mem,0)=0 ORDER BY hdct.id
        """,order);}
    private List<Map<String,Object>> variants(Map<String,Object> row,int quantity){return jdbc.queryForList("""
        SELECT v.id,v.so_luong,ms.ten_mau_sac,kt.ten_kich_thuoc
        FROM chi_tiet_san_pham v LEFT JOIN mau_sac ms ON ms.id=v.id_mau_sac LEFT JOIN kich_thuoc kt ON kt.id=v.id_kich_thuoc
        WHERE v.id_san_pham=? AND v.id<>? AND v.gia_ban=? AND ISNULL(v.so_luong,0)>=?
          AND ISNULL(v.trang_thai,1)=1 AND ISNULL(v.xoa_mem,0)=0
        ORDER BY ms.ten_mau_sac,kt.ten_kich_thuoc
        """,row.get("id_san_pham"),row.get("id_chi_tiet_san_pham"),row.get("gia_mau"),quantity);}
    private void eligibility(Map<String,Object> order){
        if(n(order.get("trang_thai_hien_tai"))!=5)throw new IllegalArgumentException("Chỉ đổi hàng khi đơn đã giao thành công.");
        if(order.get("da_thu") instanceof Number paid&&order.get("tong_tien_sau_giam") instanceof Number total&&paid.doubleValue()<total.doubleValue())throw new IllegalArgumentException("Đơn hàng cần được thanh toán đủ trước khi đổi.");
        if(n(order.get("con_han"))!=1)throw new IllegalArgumentException("Chỉ đổi hàng trong 15 ngày kể từ khi nhận hàng.");
    }
    private boolean activeOrderRequest(int order){return !jdbc.queryForList("SELECT id FROM yeu_cau_doi_hang WHERE id_hoa_don=? AND trang_thai NOT IN ('DA_DOI_HANG','TU_CHOI','DA_HUY')",order).isEmpty();}
    private boolean activeReturn(int order){return !jdbc.queryForList("SELECT id FROM yeu_cau_tra_hang WHERE id_hoa_don=? AND trang_thai NOT IN ('DA_HOAN_TIEN','TU_CHOI','DA_HUY')",order).isEmpty();}
    public Map<String,Object> form(int order,Quyen q){
        var hd=don(order,q,false);var rows=dong(order);String issue="";
        try{eligibility(hd);}catch(IllegalArgumentException ex){issue=ex.getMessage();}
        if(activeOrderRequest(order)||activeReturn(order))issue="Đơn đang có yêu cầu đổi hoặc trả hàng được xử lý.";
        boolean can=false;
        for(var row:rows){int left=n(row.get("con_doi"));row.put("bienTheDoi",left>0?variants(row,left):List.of());can|=left>0&&!((List<?>)row.get("bienTheDoi")).isEmpty();}
        if(!can&&issue.isEmpty())issue="Không còn sản phẩm đủ điều kiện đổi hoặc không có size/màu cùng mức giá đang còn hàng.";
        return Map.of("don",hd,"dong",rows,"loiDieuKien",issue,"lyDoDoi",LY_DO,"cacYeuCauDoi",requests(order));
    }
    private List<Map<String,Object>> requests(int order){var rows=jdbc.queryForList("SELECT * FROM yeu_cau_doi_hang WHERE id_hoa_don=? ORDER BY id DESC",order);for(var r:rows)r.put("ten_trang_thai",TRANG_THAI.get(r.get("trang_thai")));return rows;}
    private void conflicts(int order){if(activeOrderRequest(order))throw new IllegalArgumentException("Đơn đang có yêu cầu đổi hàng được xử lý.");if(activeReturn(order))throw new IllegalArgumentException("Đơn đang có yêu cầu trả hàng được xử lý.");}
    @Transactional public int tao(int order,Quyen q,List<Integer> selected,Map<String,String> f){
        var hd=don(order,q,true);String token=clean(f.get("maTao"),36,36,"Mã tạo yêu cầu");try{UUID.fromString(token);}catch(IllegalArgumentException e){throw new IllegalArgumentException("Mã yêu cầu không hợp lệ.");}
        var duplicate=jdbc.queryForList("SELECT id FROM yeu_cau_doi_hang WHERE id_hoa_don=? AND ma_tao=?",order,token);if(!duplicate.isEmpty())return n(duplicate.get(0).get("id"));
        eligibility(hd);conflicts(order);
        if(selected==null||selected.isEmpty()||selected.size()>50||new HashSet<>(selected).size()!=selected.size())throw new IllegalArgumentException("Chọn ít nhất một sản phẩm cần đổi.");
        String reason=f.get("lyDo");if(!LY_DO.contains(reason))throw new IllegalArgumentException("Chỉ chọn đổi size hoặc đổi màu. Lỗi sản phẩm do cửa hàng được xử lý ở mục trả hàng/hoàn tiền.");
        String ship=f.get("hinhThuc");if(!Set.of("GUI_HANG","TAI_CUA_HANG").contains(ship))throw new IllegalArgumentException("Hình thức gửi hàng không hợp lệ.");
        if(n(hd.get("loai_don"))==0&&!"TAI_CUA_HANG".equals(ship))throw new IllegalArgumentException("Đơn mua tại quầy cần mang hàng đến cửa hàng.");
        String note=clean(f.get("ghiChu"),0,1000,"Ghi chú");var all=dong(order);var byId=new HashMap<Integer,Map<String,Object>>();for(var row:all)byId.put(n(row.get("id")),row);
        var lines=new LinkedHashMap<Integer,Integer>();
        for(int id:selected){var row=byId.get(id);if(row==null)throw new IllegalArgumentException("Sản phẩm đổi không thuộc đơn hàng.");int qty;try{qty=Integer.parseInt(f.get("sl_"+id));}catch(Exception e){throw new IllegalArgumentException("Số lượng đổi không hợp lệ.");}if(qty<1||qty>n(row.get("con_doi")))throw new IllegalArgumentException("Số lượng đổi vượt số lượng còn được đổi.");
            int target;try{target=Integer.parseInt(f.get("ctsp_"+id));}catch(Exception e){throw new IllegalArgumentException("Chọn size/màu muốn đổi.");}
            var chosen=jdbc.queryForList("""
                SELECT v.id FROM chi_tiet_san_pham old JOIN chi_tiet_san_pham v ON v.id_san_pham=old.id_san_pham
                WHERE old.id=? AND v.id=? AND v.id<>old.id AND v.gia_ban=old.gia_ban
                  AND ISNULL(v.so_luong,0)>=? AND ISNULL(v.trang_thai,1)=1 AND ISNULL(v.xoa_mem,0)=0
                  AND ISNULL(old.xoa_mem,0)=0
                """,row.get("id_chi_tiet_san_pham"),target,qty);
            if(chosen.isEmpty())throw new IllegalArgumentException("Size/màu muốn đổi không cùng sản phẩm, cùng giá hoặc không đủ tồn kho.");lines.put(id,target);
        }
        Integer request=jdbc.queryForObject("INSERT INTO yeu_cau_doi_hang(ma_tao,id_hoa_don,ly_do,ghi_chu,hinh_thuc_tra,nguoi_tao_khach,nguoi_tao_nv) OUTPUT INSERTED.id VALUES(?,?,?,?,?,?,?)",Integer.class,token,order,reason,note,ship,q.khach(),q.nhanVien());
        if(request==null)throw new IllegalStateException("Chưa tạo được yêu cầu đổi hàng.");
        for(var e:lines.entrySet())jdbc.update("INSERT INTO chi_tiet_doi_hang(id_yeu_cau,id_hoa_don_chi_tiet,id_chi_tiet_san_pham_moi,so_luong) VALUES(?,?,?,?)",request,e.getKey(),e.getValue(),Integer.parseInt(f.get("sl_"+e.getKey())));
        transition(request,"CHO_XAC_NHAN","CHO_XAC_NHAN","Khách gửi yêu cầu đổi hàng · "+reason,q);return request;
    }
    public int idDon(int request){var r=jdbc.queryForList("SELECT id_hoa_don FROM yeu_cau_doi_hang WHERE id=?",request);if(r.isEmpty())throw new IllegalArgumentException("Không tìm thấy yêu cầu đổi hàng.");return n(r.get(0).get("id_hoa_don"));}
    public Map<String,Object> chiTiet(int request,Quyen q){int order=idDon(request);var hd=don(order,q,false);var req=new HashMap<>(jdbc.queryForMap("SELECT * FROM yeu_cau_doi_hang WHERE id=?",request));req.put("ten_trang_thai",TRANG_THAI.get(req.get("trang_thai")));
        var lines=jdbc.queryForList("""
          SELECT l.*,oldct.so_luong,oldct.so_luong_da_tra,sp.ten_san_pham,oms.ten_mau_sac mau_cu,mkt.ten_kich_thuoc size_cu,
            nms.ten_mau_sac mau_moi,nkt.ten_kich_thuoc size_moi
          FROM chi_tiet_doi_hang l JOIN hoa_don_chi_tiet oldct ON oldct.id=l.id_hoa_don_chi_tiet
          JOIN chi_tiet_san_pham oldv ON oldv.id=oldct.id_chi_tiet_san_pham JOIN san_pham sp ON sp.id=oldv.id_san_pham
          LEFT JOIN mau_sac oms ON oms.id=oldv.id_mau_sac LEFT JOIN kich_thuoc mkt ON mkt.id=oldv.id_kich_thuoc
          JOIN chi_tiet_san_pham newv ON newv.id=l.id_chi_tiet_san_pham_moi LEFT JOIN mau_sac nms ON nms.id=newv.id_mau_sac LEFT JOIN kich_thuoc nkt ON nkt.id=newv.id_kich_thuoc
          WHERE l.id_yeu_cau=? ORDER BY l.id
          """,request);
        var hist=jdbc.queryForList("SELECT s.*,COALESCE(kh.ten_khach_hang,nv.ten_nhan_vien) ten_nguoi_thuc_hien FROM lich_su_doi_hang s LEFT JOIN khach_hang kh ON kh.id=s.id_khach LEFT JOIN nhan_vien nv ON nv.id=s.id_nhan_vien WHERE s.id_yeu_cau=? ORDER BY s.id",request);
        return Map.of("don",hd,"yeuCau",req,"dongDoi",lines,"lichSuDoi",hist);
    }
    private Map<String,Object> locked(int request,Quyen q){don(idDon(request),q,true);return new HashMap<>(jdbc.queryForMap("SELECT * FROM yeu_cau_doi_hang WITH (UPDLOCK,HOLDLOCK) WHERE id=?",request));}
    @Transactional public void khachXuLy(int request,Quyen q,String action,String carrier,String tracking){var r=locked(request,q);String status=text(r.get("trang_thai"));
        if("huy".equals(action)){if(!Set.of("CHO_XAC_NHAN","DA_XAC_NHAN").contains(status))throw new IllegalArgumentException("Chỉ hủy yêu cầu trước khi gửi hoặc bàn giao hàng.");if("DA_XAC_NHAN".equals(status))release(request);transition(request,status,"DA_HUY","Khách đã hủy yêu cầu đổi hàng.",q);}
        else if("gui-hang".equals(action)){if(!"DA_XAC_NHAN".equals(status)||!"GUI_HANG".equals(r.get("hinh_thuc_tra")))throw new IllegalArgumentException("Yêu cầu cần được chấp nhận và chọn gửi hàng về.");carrier=clean(carrier,2,100,"Đơn vị vận chuyển");tracking=clean(tracking,3,100,"Mã vận đơn");if(!tracking.matches("[A-Za-z0-9_-]{3,100}"))throw new IllegalArgumentException("Mã vận đơn không hợp lệ.");jdbc.update("UPDATE yeu_cau_doi_hang SET hang_van_chuyen=?,ma_van_don=? WHERE id=?",carrier,tracking,request);transition(request,status,"DANG_GUI_HANG","Khách đã gửi hàng về · "+carrier+" · "+tracking,q);}
        else throw new IllegalArgumentException("Thao tác không hợp lệ.");
    }
    @Transactional public String taoVanDonGhn(int request,Quyen q){
        if(ghn==null||!ghn.sanSang()||!ghn.khoTraHangSanSang())throw new IllegalStateException("GHN hoặc địa chỉ kho nhận hàng trả chưa được cấu hình. Vui lòng liên hệ cửa hàng.");
        var r=locked(request,q);String status=text(r.get("trang_thai"));
        if(!"DA_XAC_NHAN".equals(status)||!"GUI_HANG".equals(r.get("hinh_thuc_tra")))
            throw new IllegalArgumentException("Chỉ tạo vận đơn GHN cho yêu cầu đổi hàng đã được cửa hàng chấp nhận và chọn gửi hàng về.");
        if(r.get("ma_van_don")!=null)throw new IllegalArgumentException("Yêu cầu này đã có mã vận đơn GHN.");
        int orderId=n(r.get("id_hoa_don"));var hd=don(orderId,q,false);
        String tenNguoiGui=text(hd.get("ten_khach_hang")).trim(),sdtNguoiGui=text(hd.get("so_dien_thoai_khach_hang")).trim();
        String diaChi=text(hd.get("dia_chi_khach_hang")).trim();
        if(tenNguoiGui.isBlank()||!sdtNguoiGui.matches("0[0-9]{9}")||diaChi.isBlank())
            throw new IllegalArgumentException("Đơn hàng thiếu tên, số điện thoại hoặc địa chỉ nhận hợp lệ để tạo vận đơn GHN.");
        String tinh,xa;
        var area=jdbc.queryForList("SELECT ten_tinh,ten_xa FROM van_don_ghn WHERE id_hoa_don=?",orderId);
        if(!area.isEmpty()){
            tinh=text(area.get(0).get("ten_tinh")).trim();xa=text(area.get(0).get("ten_xa")).trim();
        }else{
            String[] parts=Arrays.stream(diaChi.split(",")).map(String::trim).filter(v->!v.isBlank()).toArray(String[]::new);
            if(parts.length<3)throw new IllegalArgumentException("Địa chỉ trong đơn hàng chưa có phường/xã và tỉnh/thành để GHN lấy hàng.");
            tinh=parts[parts.length-1];xa=parts[parts.length-2];diaChi=String.join(", ",Arrays.copyOf(parts,parts.length-2));
        }
        if(tinh.isBlank()||xa.isBlank())throw new IllegalArgumentException("Địa chỉ GHN của đơn hàng chưa đủ tỉnh/thành và phường/xã.");
        String tail=", "+xa+", "+tinh;if(!diaChi.toLowerCase(Locale.ROOT).endsWith(tail.toLowerCase(Locale.ROOT)))diaChi+=tail;
        if(diaChi.length()>255)throw new IllegalArgumentException("Địa chỉ lấy hàng trong đơn vượt quá 255 ký tự GHN cho phép.");
        long quantity=jdbc.queryForList("SELECT so_luong FROM chi_tiet_doi_hang WHERE id_yeu_cau=?",request).stream().mapToLong(row->n(row.get("so_luong"))).sum();
        if(quantity<1||quantity>1000)throw new IllegalArgumentException("Số lượng sản phẩm đổi không hợp lệ để gửi GHN.");
        int[] size=ghn.kichThuoc((int)quantity);var body=new LinkedHashMap<String,Object>();
        body.put("from_name",tenNguoiGui);body.put("from_phone",sdtNguoiGui);body.put("from_address",diaChi);body.put("from_province_name",tinh);body.put("from_ward_name",xa);body.put("is_new_from_address",true);
        body.put("to_name",ghn.tenKho());body.put("to_phone",ghn.sdtKho());body.put("to_address",ghn.diaChiKho());body.put("to_province_name",ghn.tinhKho());body.put("to_ward_name",ghn.xaKho());body.put("is_new_to_address",true);
        body.put("payment_type_id",1); // Người gửi là khách hàng nên khách chịu phí gửi về cửa hàng.
        body.put("required_note","KHONGCHOXEMHANG");body.put("service_type_id",2);body.put("content","Hàng khách gửi đổi VictorSport");
        body.put("weight",size[0]);body.put("length",size[1]);body.put("width",size[2]);body.put("height",size[3]);body.put("insurance_value",0);body.put("cod_amount",0);body.put("client_order_code","DH"+request);
        var data=ghn.taoDonTraHang(body);String tracking=text(data.get("order_code"));
        if(!tracking.matches("[A-Za-z0-9_-]{1,50}"))throw new IllegalStateException("GHN chưa trả mã vận đơn hợp lệ. Vui lòng thử lại với cùng yêu cầu.");
        BigDecimal fee=ghn.docPhi(data);
        if(jdbc.update("UPDATE yeu_cau_doi_hang SET hang_van_chuyen=N'GHN',ma_van_don=?,phi_gui_tra_ghn=?,ngay_cap_nhat=SYSDATETIME() WHERE id=? AND trang_thai='DA_XAC_NHAN' AND ma_van_don IS NULL",tracking,fee,request)!=1)
            throw new IllegalArgumentException("Trạng thái yêu cầu vừa thay đổi. Tải lại trang để kiểm tra mã vận đơn.");
        transition(request,status,"DANG_GUI_HANG","Đã tạo vận đơn GHN chiều khách → cửa hàng: "+tracking+" · khách thanh toán phí gửi "+fee.toPlainString()+" đ.",q);
        return tracking;
    }
    @Transactional public void staffAction(int request,Quyen q,String action,String note){staff(q);var r=locked(request,q);String status=text(r.get("trang_thai"));note=clean(note,0,1000,"Ghi chú xử lý");
        switch(action){
            case "chap-nhan" -> {if(!"CHO_XAC_NHAN".equals(status))throw new IllegalArgumentException("Yêu cầu không còn chờ duyệt.");reserve(request);transition(request,status,"DA_XAC_NHAN",join("Cửa hàng chấp nhận yêu cầu đổi hàng và giữ tồn kho size/màu mới.",note),q);}
            case "tu-choi" -> {if(!Set.of("CHO_XAC_NHAN","DA_NHAN_HANG").contains(status))throw new IllegalArgumentException("Không thể từ chối yêu cầu ở bước này.");note=clean(note,10,1000,"Lý do từ chối");release(request);transition(request,status,"TU_CHOI","Cửa hàng từ chối yêu cầu đổi hàng · "+note,q);}
            case "nhan-hang" -> {if(!"DANG_GUI_HANG".equals(status)&&!("DA_XAC_NHAN".equals(status)&&"TAI_CUA_HANG".equals(r.get("hinh_thuc_tra"))))throw new IllegalArgumentException("Chưa đến bước cửa hàng nhận hàng.");transition(request,status,"DA_NHAN_HANG",join("Cửa hàng đã nhận sản phẩm cần đổi.",note),q);}
            case "hoan-tat" -> {if(!"DA_NHAN_HANG".equals(status))throw new IllegalArgumentException("Cửa hàng cần nhận hàng trước khi hoàn tất đổi.");complete(request,r,q,note);}
            default -> throw new IllegalArgumentException("Thao tác không hợp lệ.");
        }
    }
    private String join(String a,String b){return b.isBlank()?a:a+" · "+b;}
    private void reserve(int request){var lines=jdbc.queryForList("SELECT * FROM chi_tiet_doi_hang WHERE id_yeu_cau=? ORDER BY id",request);if(lines.isEmpty())throw new IllegalArgumentException("Yêu cầu không có sản phẩm cần đổi.");for(var line:lines){if(Boolean.TRUE.equals(line.get("da_giu_ton")))continue;int qty=n(line.get("so_luong"));if(jdbc.update("UPDATE chi_tiet_san_pham SET so_luong=so_luong-? WHERE id=? AND trang_thai=1 AND ISNULL(xoa_mem,0)=0 AND ISNULL(so_luong,0)>=?",qty,line.get("id_chi_tiet_san_pham_moi"),qty)!=1)throw new IllegalArgumentException("Size/màu khách chọn vừa hết tồn kho. Hãy báo khách chọn lại.");if(jdbc.update("UPDATE chi_tiet_doi_hang SET da_giu_ton=1 WHERE id=? AND id_yeu_cau=? AND da_giu_ton=0",line.get("id"),request)!=1)throw new IllegalArgumentException("Không giữ được tồn kho sản phẩm đổi.");}}
    private void release(int request){var lines=jdbc.queryForList("SELECT * FROM chi_tiet_doi_hang WHERE id_yeu_cau=? AND da_giu_ton=1",request);for(var line:lines){int qty=n(line.get("so_luong"));if(jdbc.update("UPDATE chi_tiet_san_pham SET so_luong=ISNULL(so_luong,0)+? WHERE id=? AND ISNULL(so_luong,0)<=2147483647-?",qty,line.get("id_chi_tiet_san_pham_moi"),qty)!=1)throw new IllegalArgumentException("Không thể trả lại tồn kho đã giữ.");jdbc.update("UPDATE chi_tiet_doi_hang SET da_giu_ton=0 WHERE id=? AND id_yeu_cau=? AND da_giu_ton=1",line.get("id"),request);}}
    private void complete(int request,Map<String,Object> r,Quyen q,String note){
        var lines=jdbc.queryForList("SELECT l.*,oldct.id_chi_tiet_san_pham id_cu,ISNULL(oldct.so_luong_da_tra,0) da_tra,oldct.so_luong da_mua FROM chi_tiet_doi_hang l JOIN hoa_don_chi_tiet oldct ON oldct.id=l.id_hoa_don_chi_tiet WHERE l.id_yeu_cau=?",request);
        if(lines.isEmpty())throw new IllegalArgumentException("Yêu cầu không có sản phẩm cần đổi.");
        for(var line:lines){int qty=n(line.get("so_luong"));
            if(!Boolean.TRUE.equals(line.get("da_giu_ton")))throw new IllegalArgumentException("Sản phẩm đổi chưa được giữ tồn kho. Vui lòng kiểm tra lại.");
            if((long)n(line.get("da_tra"))+qty>n(line.get("da_mua")))throw new IllegalArgumentException("Số lượng sản phẩm đã thay đổi. Vui lòng kiểm tra lại.");
            if(jdbc.update("UPDATE chi_tiet_san_pham SET so_luong=ISNULL(so_luong,0)+? WHERE id=? AND ISNULL(so_luong,0)<=2147483647-?",qty,line.get("id_cu"),qty)!=1)throw new IllegalArgumentException("Không thể nhập lại sản phẩm khách gửi.");
            if(jdbc.update("UPDATE hoa_don_chi_tiet SET so_luong_da_tra=ISNULL(so_luong_da_tra,0)+? WHERE id=? AND ISNULL(so_luong_da_tra,0)<=so_luong-?",qty,line.get("id_hoa_don_chi_tiet"),qty)!=1)throw new IllegalArgumentException("Số lượng đổi đã được ghi nhận trước đó.");
        }
        transition(request,"DA_NHAN_HANG","DA_DOI_HANG",join("Đổi hàng thành công. Tồn kho đã được cập nhật.",note),q);
    }
    private void transition(int request,String from,String to,String message,Quyen q){if(jdbc.update("UPDATE yeu_cau_doi_hang SET trang_thai=?,ngay_cap_nhat=SYSDATETIME() WHERE id=? AND trang_thai=?",to,request,from)!=1)throw new IllegalArgumentException("Trạng thái đã thay đổi. Tải lại trang rồi thử lại.");
        jdbc.update("INSERT INTO lich_su_doi_hang(id_yeu_cau,trang_thai,noi_dung,id_khach,id_nhan_vien) VALUES(?,?,?,?,?)",request,to,message,q.khach(),q.nhanVien());
        var order=jdbc.queryForMap("SELECT hd.id,hd.trang_thai_hien_tai FROM yeu_cau_doi_hang r JOIN hoa_don hd ON hd.id=r.id_hoa_don WHERE r.id=?",request);
        Integer actor=q.nhanVien()!=null?q.nhanVien():q.khach();String kind=q.nhanVien()!=null?"nhan_vien":"khach_hang";
        jdbc.update("INSERT INTO lich_su_hoa_don(id_hoa_don,trang_thai,ghi_chu,nguoi_cap_nhat,nguoi_thuc_hien,loai_nguoi_thuc_hien,id_yeu_cau_doi_hang) VALUES(?,?,?,?,?,?,?)",n(order.get("id")),n(order.get("trang_thai_hien_tai")),"Đổi hàng DH"+String.format(Locale.ROOT,"%06d",request)+" · "+message,q.nhanVien(),actor,kind,request);
        if(chuong!=null){chuong.donThayDoi(n(order.get("id")));chuong.duLieuThayDoi("doi-hang,hoa-don,ton-kho");}
    }
    public Map<String,Object> danhSach(Quyen q,String keyword){staff(q);keyword=clean(keyword,0,100,"Từ khóa");var rows=jdbc.queryForList("""
        SELECT TOP 100 r.*,hd.ma_hoa_don,hd.ten_khach_hang FROM yeu_cau_doi_hang r JOIN hoa_don hd ON hd.id=r.id_hoa_don
        WHERE r.ma_yeu_cau LIKE ? OR hd.ma_hoa_don LIKE ? OR hd.so_dien_thoai_khach_hang LIKE ? ORDER BY r.ngay_tao DESC,r.id DESC
        ""","%"+keyword+"%","%"+keyword+"%","%"+keyword+"%");for(var row:rows)row.put("ten_trang_thai",TRANG_THAI.get(row.get("trang_thai")));return Map.of("danhSach",rows,"tuKhoa",keyword);
    }
}
