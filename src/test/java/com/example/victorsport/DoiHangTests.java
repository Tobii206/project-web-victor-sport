package com.example.victorsport;

import com.example.victorsport.Service.DoiHangService;
import com.example.victorsport.Service.GhnService;
import com.example.victorsport.Service.TraHangService.Quyen;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DoiHangTests {
    private final Quyen customer=new Quyen(7,false,null);
    private Map<String,Object> order(){var m=new HashMap<String,Object>();m.put("id",10);m.put("id_khach_hang",7);m.put("ma_hoa_don","HD000010");m.put("ten_khach_hang","Khách Test");m.put("trang_thai_hien_tai",5);m.put("con_han",1);m.put("loai_don",1);m.put("da_thu",new BigDecimal("2000000"));m.put("tong_tien_sau_giam",new BigDecimal("2000000"));return m;}
    private Map<String,Object> line(){var m=new HashMap<String,Object>();m.put("id",20);m.put("id_hoa_don",10);m.put("id_chi_tiet_san_pham",500);m.put("id_san_pham",50);m.put("so_luong",2);m.put("so_luong_da_tra",0);m.put("con_doi",2);m.put("doi_tuong","NAM");m.put("gia_mau",new BigDecimal("1000000"));m.put("ten_san_pham","Giày test");m.put("ten_mau_sac","Đen");m.put("ten_kich_thuoc","42");return m;}
    private JdbcTemplate base(){var j=mock(JdbcTemplate.class);when(j.queryForList(contains("FROM hoa_don hd"),any(Object[].class))).thenReturn(List.of(order()));when(j.queryForList(contains("FROM hoa_don_chi_tiet hdct"),eq(10))).thenReturn(List.of(line()));when(j.queryForList(contains("WHERE v.id_san_pham=?"),any(Object[].class))).thenReturn(List.of(Map.of("id",501,"so_luong",5,"ten_mau_sac","Đen","ten_kich_thuoc","43")));when(j.queryForList(contains("SELECT v.id FROM chi_tiet_san_pham old"),any(Object[].class))).thenReturn(List.of(Map.of("id",501)));return j;}
    @Test void formDoiHangChiCoBienTheCungMauSanPhamVaGia(){var j=base();var form=new DoiHangService(j).form(10,customer);assertEquals("HD000010",((Map<?,?>)form.get("don")).get("ma_hoa_don"));assertEquals("",form.get("loiDieuKien"));assertEquals(List.of("Sai size","Sai màu"),form.get("lyDoDoi"));var row=(Map<?,?>)((List<?>)form.get("dong")).get(0);var variants=(List<?>)row.get("bienTheDoi");assertEquals(501,((Number)((Map<?,?>)variants.get(0)).get("id")).intValue());verify(j).queryForList(argThat(sql->sql.contains("v.id_san_pham=?")&&!sql.contains("v.doi_tuong=?")&&sql.contains("v.gia_ban=?")&&sql.contains("ISNULL(v.so_luong,0)>=?")),eq(50),eq(500),eq(new BigDecimal("1000000")),eq(2));}
    @Test void khongDuocGuiLoiSanPhamSangLuồngDoiHang(){var j=base();var f=new HashMap<String,String>();f.put("maTao",UUID.randomUUID().toString());f.put("lyDo","Sản phẩm bị lỗi");f.put("hinhThuc","GUI_HANG");assertThrows(IllegalArgumentException.class,()->new DoiHangService(j).tao(10,customer,List.of(20),f));verify(j,never()).update(contains("INSERT INTO yeu_cau_doi_hang"),any(Object[].class));}
    @Test void taoVanDonGhnDoiHangTuThongTinDonVaLuuPhi(){
        var j=mock(JdbcTemplate.class);var hd=order();hd.put("ten_khach_hang","Khách Test");hd.put("so_dien_thoai_khach_hang","0901234567");hd.put("dia_chi_khach_hang","Số 1, Phường A, Hà Nội");
        when(j.queryForList(contains("SELECT id_hoa_don FROM yeu_cau_doi_hang"),eq(17))).thenReturn(List.of(Map.of("id_hoa_don",10)));
        when(j.queryForList(contains("FROM hoa_don hd"),any(Object[].class))).thenReturn(List.of(hd));
        when(j.queryForMap(contains("yeu_cau_doi_hang WITH (UPDLOCK"),eq(17))).thenReturn(Map.of("id",17,"id_hoa_don",10,"trang_thai","DA_XAC_NHAN","hinh_thuc_tra","GUI_HANG"));
        when(j.queryForList(contains("FROM van_don_ghn"),eq(10))).thenReturn(List.of(Map.of("ten_tinh","Hà Nội","ten_xa","Phường A")));
        when(j.queryForList(contains("SELECT so_luong FROM chi_tiet_doi_hang"),eq(17))).thenReturn(List.of(Map.of("so_luong",2)));
        when(j.queryForMap(contains("SELECT hd.id,hd.trang_thai_hien_tai"),eq(17))).thenReturn(Map.of("id",10,"trang_thai_hien_tai",5));
        when(j.update(contains("SET hang_van_chuyen=N'GHN'"),eq("GHNEX123"),eq(new BigDecimal("18000")),eq(17))).thenReturn(1);
        when(j.update(contains("UPDATE yeu_cau_doi_hang SET trang_thai=?"),eq("DANG_GUI_HANG"),eq(17),eq("DA_XAC_NHAN"))).thenReturn(1);
        var gh=mock(GhnService.class);when(gh.sanSang()).thenReturn(true);when(gh.khoTraHangSanSang()).thenReturn(true);when(gh.tenKho()).thenReturn("VictorSport");when(gh.sdtKho()).thenReturn("0900000000");when(gh.diaChiKho()).thenReturn("Kho, Phường B, Hà Nội");when(gh.tinhKho()).thenReturn("Hà Nội");when(gh.xaKho()).thenReturn("Phường B");when(gh.kichThuoc(2)).thenReturn(new int[]{2000,30,20,15});when(gh.taoDonTraHang(anyMap())).thenReturn(Map.of("order_code","GHNEX123"));when(gh.docPhi(anyMap())).thenReturn(new BigDecimal("18000"));
        var service=new DoiHangService(j);ReflectionTestUtils.setField(service,"ghn",gh);
        assertEquals("GHNEX123",service.taoVanDonGhn(17,customer));
        var body=org.mockito.ArgumentCaptor.forClass(Map.class);verify(gh).taoDonTraHang(body.capture());
        assertEquals("Khách Test",body.getValue().get("from_name"));assertEquals("0901234567",body.getValue().get("from_phone"));assertEquals("DH17",body.getValue().get("client_order_code"));assertEquals(1,body.getValue().get("payment_type_id"));
        verify(j).update(contains("phi_gui_tra_ghn"),eq("GHNEX123"),eq(new BigDecimal("18000")),eq(17));
    }
    @Test void taoVanDonDoiHangChiKhiDuocChapNhanVaChuaCoMa(){
        var j=mock(JdbcTemplate.class);when(j.queryForList(contains("SELECT id_hoa_don FROM yeu_cau_doi_hang"),eq(17))).thenReturn(List.of(Map.of("id_hoa_don",10)));
        when(j.queryForList(contains("FROM hoa_don hd"),any(Object[].class))).thenReturn(List.of(order()));
        when(j.queryForMap(contains("yeu_cau_doi_hang WITH (UPDLOCK"),eq(17))).thenReturn(Map.of("id",17,"id_hoa_don",10,"trang_thai","DANG_GUI_HANG","hinh_thuc_tra","GUI_HANG","ma_van_don","OLD123"));
        var gh=mock(GhnService.class);when(gh.sanSang()).thenReturn(true);when(gh.khoTraHangSanSang()).thenReturn(true);var service=new DoiHangService(j);ReflectionTestUtils.setField(service,"ghn",gh);
        assertThrows(IllegalArgumentException.class,()->service.taoVanDonGhn(17,customer));verify(gh,never()).taoDonTraHang(anyMap());verify(gh,never()).docPhi(anyMap());verify(j,never()).update(contains("phi_gui_tra_ghn"),any(Object[].class));
    }
    @Test void taoYeuCauDoiKhongTruTonChoDenKhiCuaHangHoanTat(){var j=base();when(j.queryForObject(contains("INSERT INTO yeu_cau_doi_hang"),eq(Integer.class),any(Object[].class))).thenReturn(17);when(j.queryForMap(contains("SELECT hd.id,hd.trang_thai_hien_tai"),eq(17))).thenReturn(Map.of("id",10,"trang_thai_hien_tai",5));when(j.update(contains("UPDATE yeu_cau_doi_hang SET trang_thai=?"),eq("CHO_XAC_NHAN"),eq(17),eq("CHO_XAC_NHAN"))).thenReturn(1);var f=new HashMap<String,String>();f.put("maTao",UUID.randomUUID().toString());f.put("lyDo","Sai size");f.put("hinhThuc","GUI_HANG");f.put("sl_20","1");f.put("ctsp_20","501");assertEquals(17,new DoiHangService(j).tao(10,customer,List.of(20),f));verify(j).queryForList(argThat(sql->sql.contains("v.id_san_pham=old.id_san_pham")&&!sql.contains("v.doi_tuong=old.doi_tuong")&&sql.contains("ISNULL(v.so_luong,0)>=?")&&sql.chars().filter(c->c=='?').count()==3),eq(500),eq(501),eq(1));verify(j).update(contains("INSERT INTO chi_tiet_doi_hang"),eq(17),eq(20),eq(501),eq(1));verify(j,never()).update(contains("UPDATE chi_tiet_san_pham"),any(Object[].class));}
    @Test void hoanTatDoiHangCapNhatHaiBienTheVaKhoaSoLuongKhoiYeuCauTra(){var j=mock(JdbcTemplate.class);when(j.queryForList(contains("SELECT nv.id FROM nhan_vien"),eq(4))).thenReturn(List.of(Map.of("id",4)));when(j.queryForList(contains("SELECT id_hoa_don FROM yeu_cau_doi_hang"),eq(17))).thenReturn(List.of(Map.of("id_hoa_don",10)));when(j.queryForList(contains("FROM hoa_don hd"),any(Object[].class))).thenReturn(List.of(order()));when(j.queryForMap(contains("yeu_cau_doi_hang WITH (UPDLOCK"),eq(17))).thenReturn(Map.of("id",17,"id_hoa_don",10,"trang_thai","DA_NHAN_HANG"));when(j.queryForList(contains("FROM chi_tiet_doi_hang l JOIN hoa_don_chi_tiet"),eq(17))).thenReturn(List.of(Map.of("so_luong",1,"da_tra",0,"da_mua",2,"id_chi_tiet_san_pham_moi",501,"id_cu",500,"id_hoa_don_chi_tiet",20,"da_giu_ton",true)));when(j.queryForMap(contains("SELECT hd.id,hd.trang_thai_hien_tai"),eq(17))).thenReturn(Map.of("id",10,"trang_thai_hien_tai",5));when(j.update(contains("SET trang_thai=?"),eq("DA_DOI_HANG"),eq(17),eq("DA_NHAN_HANG"))).thenReturn(1);when(j.update(contains("SET so_luong=ISNULL(so_luong,0)+?"),eq(1),eq(500),eq(1))).thenReturn(1);when(j.update(contains("SET so_luong_da_tra=ISNULL(so_luong_da_tra,0)+?"),eq(1),eq(20),eq(1))).thenReturn(1);
        new DoiHangService(j).staffAction(17,new Quyen(null,false,4),"hoan-tat","");verify(j,never()).update(contains("SET so_luong=so_luong-?"),any(Object[].class));verify(j).update(contains("SET so_luong=ISNULL(so_luong,0)+?"),eq(1),eq(500),eq(1));verify(j).update(contains("SET so_luong_da_tra=ISNULL(so_luong_da_tra,0)+?"),eq(1),eq(20),eq(1));}
}
