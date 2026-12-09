package com.example.victorsport;

import com.example.victorsport.Service.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class FreeshipNoiThanhTests {
    @Test void chiTraVePhieuGiamTienHangVaSqlLoaiBoGiamVanChuyen() {
        var jdbc=mock(JdbcTemplate.class);var service=new SanPhamOnlineService(jdbc);
        var goods=new HashMap<String,Object>(Map.of("id",1,"ten_phieu_giam_gia","Giảm tiền hàng","ap_dung_van_chuyen",false,"loai_phieu_giam_gia",true,"gia_tri_giam_gia",new BigDecimal("10000")));
        when(jdbc.queryForList(contains("ISNULL(ap_dung_van_chuyen,0)=0"),any(BigDecimal.class))).thenReturn(List.of(goods));
        var list=service.layPhieuKhaDung(new BigDecimal("100000"),true,new BigDecimal("5000"));
        assertEquals(1,list.size());assertFalse((Boolean)list.get(0).get("freeship"));
    }
    @Test void guiTrucTiepPhieuNoiThanhNgoaiHaNoiKhongDuocTruLuotHayTaoHoaDon() {
        var jdbc=mock(JdbcTemplate.class);var service=spy(new SanPhamOnlineService(jdbc));
        var dong=new HashMap<String,Object>();dong.put("id",9);dong.put("so_luong",3);dong.put("so_luong_mua",1);
        dong.put("gia_ban",new BigDecimal("1000000"));dong.put("thanh_tien_goc",new BigDecimal("1000000"));dong.put("thanh_tien",new BigDecimal("1000000"));
        doReturn(List.of(dong)).when(service).layGioHang(anyMap());
        when(jdbc.update(contains("UPDATE chi_tiet_san_pham"),any(),any(),any(),any())).thenReturn(1);
        when(jdbc.queryForList(contains("FROM phieu_giam_gia WITH"),eq(3),any()))
            .thenReturn(List.of(Map.of("ten_phieu_giam_gia","Freeship nội thành","ap_dung_van_chuyen",true,"chi_ap_dung_ha_noi",true,"loai_phieu_giam_gia",true,"gia_tri_giam_gia",new BigDecimal("30000"))));
        var loi=assertThrows(IllegalArgumentException.class,()->service.datHang(Map.of(9,1),null,"An","0900000001","Số 10, Hải Phòng",false,"COD",3,new BigDecimal("1000000")));
        assertTrue(loi.getMessage().contains("không còn được hỗ trợ"));
        verify(jdbc,never()).update(contains("so_luong_su_dung=so_luong_su_dung-1"),anyInt());
        verify(jdbc,never()).queryForObject(contains("INSERT INTO hoa_don"),eq(Integer.class),any(Object[].class));
    }
}
