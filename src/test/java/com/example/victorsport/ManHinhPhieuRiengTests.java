package com.example.victorsport;

import com.example.victorsport.Controller.*;
import com.example.victorsport.Dto.*;
import com.example.victorsport.Service.QuanLyPhieuGiamGiaService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.Map;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ManHinhPhieuRiengTests {
    MockHttpSession session(String role) {
        var s=new MockHttpSession();s.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP,new NguoiDungDangNhap(2,"a@gmail.com","A",role));return s;
    }
    @Test void manHinhThemChiConPhieuGiamTienHang() throws Exception {
        var service=mock(QuanLyPhieuGiamGiaService.class);var mvc=MockMvcBuilders.standaloneSetup(new QuanLyPhieuGiamGiaController(service)).build();
        mvc.perform(get("/quan-ly/phieu-giam-gia/them").session(session("Quản trị viên")))
                .andExpect(model().attribute("phieuFreeship",false)).andExpect(model().attribute("duongDanLuu","/quan-ly/phieu-giam-gia/luu"));
        verifyNoInteractions(service);
    }
    @Test void suaPhieuGiamTienHangVaChanSuaPhieuVanChuyenCu() throws Exception {
        var service=mock(QuanLyPhieuGiamGiaService.class);var mvc=MockMvcBuilders.standaloneSetup(new QuanLyPhieuGiamGiaController(service)).build();
        when(service.lay(8)).thenReturn(Map.of("ap_dung_van_chuyen",false));
        mvc.perform(get("/quan-ly/phieu-giam-gia/8").session(session("Quản trị viên")))
                .andExpect(model().attribute("duongDanLuu","/quan-ly/phieu-giam-gia/8/luu"));
        when(service.lay(9)).thenReturn(Map.of("ap_dung_van_chuyen",true));
        mvc.perform(get("/quan-ly/phieu-giam-gia/9").session(session("Quản trị viên")))
                .andExpect(redirectedUrl("/quan-ly/phieu-giam-gia")).andExpect(flash().attributeExists("error"));
    }
    @Test void luuMoiLuonGhiPhieuGiamTienHang() throws Exception {
        var service=mock(QuanLyPhieuGiamGiaService.class);when(service.luu(isNull(),any())).thenReturn(9);
        MockMvcBuilders.standaloneSetup(new QuanLyPhieuGiamGiaController(service)).build()
                .perform(post("/quan-ly/phieu-giam-gia/luu").session(session("Quản trị viên"))
                        .param("ap_dung_van_chuyen","0").param("chi_ap_dung_ha_noi","1")
                        .param("ten_phieu_giam_gia","Phiếu A").param("loai_phieu_giam_gia","1").param("gia_tri_giam_gia","30000")
                        .param("ngay_bat_dau","2026-11-01").param("ngay_ket_thuc","2026-12-31").param("so_luong_su_dung","10").param("trang_thai","1"))
                .andExpect(redirectedUrl("/quan-ly/phieu-giam-gia/9"));
        var form=org.mockito.ArgumentCaptor.forClass(PhieuGiamGiaForm.class);verify(service).luu(isNull(),form.capture());
        org.junit.jupiter.api.Assertions.assertEquals(0,form.getValue().getAp_dung_van_chuyen());org.junit.jupiter.api.Assertions.assertEquals(0,form.getValue().getChi_ap_dung_ha_noi());
    }
    @Test void nhanVienKhongDuocTaoPhieu() throws Exception {
        var service=mock(QuanLyPhieuGiamGiaService.class);
        MockMvcBuilders.standaloneSetup(new QuanLyPhieuGiamGiaController(service)).build()
                .perform(get("/quan-ly/phieu-giam-gia/them").session(session("Nhân viên"))).andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }
}
