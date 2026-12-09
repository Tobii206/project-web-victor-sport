package com.example.victorsport;

import com.example.victorsport.Controller.*;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import com.example.victorsport.Service.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.time.LocalDate;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ThongKeVanChuyenTests {
    @Test void chiSoTrungBinhVaTyLeHuyDungVaLocKenhNhatQuan() {
        var jdbc=mock(JdbcTemplate.class);var ngay=LocalDate.of(2026,10,29);
        when(jdbc.queryForMap(contains("SELECT COUNT(*) AS so_don"),any(Object[].class)))
            .thenReturn(Map.of("so_don",10,"hoan_tat",3,"da_huy",2,"doanh_thu",new BigDecimal("300000")));
        var kq=new ThongKeService(jdbc).thongKe(ngay,ngay,"online");
        var tong=(Map<?,?>)kq.get("tongQuan");
        assertEquals(new BigDecimal("100000"),tong.get("trung_binh_don"));
        assertEquals(new BigDecimal("20.0"),tong.get("ty_le_huy"));
        verify(jdbc).queryForMap(argThat(sql -> sql.contains("hd.tong_tien_sau_giam,0)-ISNULL(hd.phi_van_chuyen,0)-ISNULL(hd.tong_tien_da_hoan,0)")),any(Object[].class));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("GROUP BY CASE WHEN hd.loai_don") && sql.contains("hd.loai_don=1") && sql.contains("hd.trang_thai_hien_tai=5")),eq(ngay.atStartOfDay()),eq(ngay.plusDays(1).atStartOfDay()));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("GROUP BY CASE WHEN hd.loai_don") && sql.contains("ISNULL(hd.phi_van_chuyen,0)")),eq(ngay.atStartOfDay()),eq(ngay.plusDays(1).atStartOfDay()));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("JOIN khach_hang") && sql.contains("AS chi_tieu") && sql.contains("ISNULL(hd.phi_van_chuyen,0)")),eq(ngay.atStartOfDay()),eq(ngay.plusDays(1).atStartOfDay()));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("CAST(hd.ngay_tao AS DATE)") && sql.contains("ISNULL(hd.phi_van_chuyen,0)")),eq(ngay.atStartOfDay()),eq(ngay.plusDays(1).atStartOfDay()));
        verify(jdbc).queryForMap(argThat(sql -> sql.contains("AS da_thu") && sql.contains("gd.trang_thai=N'thanh_cong'") && sql.contains("hd.trang_thai_hien_tai=5")),eq(ngay.atStartOfDay()),eq(ngay.plusDays(1).atStartOfDay()));
    }

    @Test void kyKhongCoDonKhongChiaChoKhong() {
        var jdbc=mock(JdbcTemplate.class);var ngay=LocalDate.of(2026,10,29);
        when(jdbc.queryForMap(contains("SELECT COUNT(*) AS so_don"),any(Object[].class)))
            .thenReturn(Map.of("so_don",0,"hoan_tat",0,"da_huy",0,"doanh_thu",BigDecimal.ZERO));
        var tong=(Map<?,?>)new ThongKeService(jdbc).thongKe(ngay,ngay,"tat-ca").get("tongQuan");
        assertEquals(BigDecimal.ZERO,tong.get("trung_binh_don"));
        assertEquals(BigDecimal.ZERO,tong.get("ty_le_huy"));
    }

    @Test void thongKeKenhQuayCoCanhBaoTonVaDanhSachSanPhamTiemNang() {
        var jdbc=mock(JdbcTemplate.class);var ngay=LocalDate.of(2026,10,29);
        when(jdbc.queryForMap(anyString(),any(Object[].class)))
                .thenReturn(Map.of("so_don",0,"hoan_tat",0,"da_huy",0,"doanh_thu",new BigDecimal("100000")))
                .thenReturn(Map.of("so_doi",0,"khach_mua",0,"phi_ship",0,"uu_dai",0,"da_thu",0,"phi_gui_tra",new BigDecimal("18000")))
                .thenReturn(Map.of("so_mau",0,"so_doi",0,"het_hang",0,"sap_het",0));
        when(jdbc.queryForList(anyString(),any(Object[].class))).thenReturn(List.of());

        var ketQua=new ThongKeService(jdbc).thongKe(ngay,ngay,"quay");

        assertTrue(ketQua.containsKey("canhBaoTonKho"));
        assertTrue(ketQua.containsKey("sanPhamTiemNang"));
        assertEquals(new BigDecimal("82000"),((Map<?,?>)ketQua.get("tongQuan")).get("doanh_thu_sau_chi_phi_gui_tra"));
        verify(jdbc).queryForMap(argThat(sql -> sql.contains("giao_dich_hoan_tien gt") && !sql.contains("yeu_cau_doi_hang dh")),any(Object[].class));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("hd.loai_don IN (0,2)") && sql.contains("GROUP BY sp.id")
                && sql.contains("so_luong_ky_truoc")),any(Object[].class));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("ct.so_luong") && sql.contains("<=5")
                && sql.contains("ten_kich_thuoc") && sql.contains("CASE ct.doi_tuong")
                && sql.contains("N'Nam'") && sql.contains("N'Nữ'") && sql.contains("N'Unisex'")));
    }

    MockHttpSession phien(String quyen) {
        var session=new MockHttpSession();
        session.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP,new NguoiDungDangNhap(2,"test@gmail.com","Kiểm tra",quyen));
        return session;
    }
    @Test void trangVaApiChiChoQuanTriVien() throws Exception {
        var tk=mock(ThongKeService.class); var vc=mock(VanChuyenService.class); var ghn=mock(GhnService.class);
        var mvc=MockMvcBuilders.standaloneSetup(new ThongKeController(tk),new VanChuyenController(vc,ghn,mock(com.example.victorsport.Service.HoaDonService.class))).build();
        for(String path:List.of("/quan-ly/thong-ke","/quan-ly/van-chuyen")) {
            mvc.perform(get(path)).andExpect(redirectedUrl("/login"));
            mvc.perform(get(path).session(phien("Nhân viên"))).andExpect(status().isForbidden());
        }
        mvc.perform(get("/quan-ly/van-chuyen/ghn/dia-chi").session(phien("Nhân viên"))).andExpect(status().isForbidden());
        mvc.perform(post("/quan-ly/van-chuyen/ghn/tinh-phi").session(phien("Nhân viên"))).andExpect(status().isForbidden());
        verifyNoInteractions(tk,vc,ghn);
    }

    @Test void chinhSachDoiTraMoDuocKhongCanDangNhap() throws Exception {
        var mvc=MockMvcBuilders.standaloneSetup(new ChinhSachKhachHangController()).build();
        mvc.perform(get("/chinh-sach-doi-tra")).andExpect(status().isOk()).andExpect(view().name("client/policy/returns"));
    }
    @Test void validatePhiTruocKhiGoiGhn() throws Exception {
        var ghn=mock(GhnService.class);
        var mvc=MockMvcBuilders.standaloneSetup(new VanChuyenController(mock(VanChuyenService.class),ghn,mock(com.example.victorsport.Service.HoaDonService.class))).build();
        mvc.perform(post("/quan-ly/van-chuyen/ghn/tinh-phi").session(phien("Quản trị viên"))
                .param("tinh","201").param("huyen","1444").param("xa","00123").param("khoiLuong","-1")
                .param("dai","35").param("rong","25").param("cao","15").param("giaTriHang","0"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        verifyNoInteractions(ghn);
    }
    @Test void chuaCoTokenApiBaoLoiKhongTraPhiBangKhong() throws Exception {
        var ghn=mock(GhnService.class); when(ghn.tinh()).thenThrow(new IllegalStateException("Chưa cấu hình GHN thử nghiệm."));
        var mvc=MockMvcBuilders.standaloneSetup(new VanChuyenController(mock(VanChuyenService.class),ghn,mock(com.example.victorsport.Service.HoaDonService.class))).build();
        mvc.perform(get("/quan-ly/van-chuyen/ghn/dia-chi").session(phien("Quản trị viên")))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.error").exists())
                .andExpect(header().string("Cache-Control","no-store"));
    }
    @Test void locNgayVaKenhKhongHopLeKhongTruyVanDatabase() {
        var jdbc=mock(JdbcTemplate.class); var service=new ThongKeService(jdbc); var ngay=LocalDate.of(2026,10,18);
        assertThrows(IllegalArgumentException.class,()->service.thongKe(ngay,ngay.minusDays(1),"tat-ca"));
        assertThrows(IllegalArgumentException.class,()->service.thongKe(ngay.minusDays(366),ngay,"tat-ca"));
        assertThrows(IllegalArgumentException.class,()->service.thongKe(ngay,ngay,"loai-khong-hop-le"));
        verifyNoInteractions(jdbc);
    }
    @Test void bieuDoCoCaNgayKhongPhatSinhHoaDon() {
        var jdbc=mock(JdbcTemplate.class); var ngay=LocalDate.of(2026,10,18);
        when(jdbc.queryForMap(anyString(),any(Object[].class))).thenReturn(Map.of("doanh_thu",new BigDecimal("200000")));
        when(jdbc.queryForList(contains("GROUP BY CAST"),any(Object[].class)))
                .thenReturn(List.of(Map.of("ngay",java.sql.Date.valueOf(ngay),"doanh_thu",new BigDecimal("200000"),"so_don",1)));
        var ketQua=new ThongKeService(jdbc).thongKe(ngay.minusDays(1),ngay,"tat-ca");
        var bieuDo=(List<?>)ketQua.get("bieuDo"); assertEquals(2,bieuDo.size());
        assertEquals(BigDecimal.ZERO,((Map<?,?>)bieuDo.get(0)).get("doanh_thu"));
        assertEquals(new BigDecimal("100.00"),((Map<?,?>)bieuDo.get(1)).get("cao"));
    }
    @Test void khongChapNhanLocVanChuyenSai() {
        var jdbc=mock(JdbcTemplate.class); var service=new VanChuyenService(jdbc);
        assertThrows(IllegalArgumentException.class,()->service.danhSach("",9,1));
        assertThrows(IllegalArgumentException.class,()->service.danhSach("",null,0));
        assertThrows(IllegalArgumentException.class,()->service.danhSach("a".repeat(101),null,1));
        verifyNoInteractions(jdbc);
    }
}
