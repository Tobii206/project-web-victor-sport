package com.example.victorsport;

import com.example.victorsport.Controller.BanHangTaiQuayController;
import com.example.victorsport.Controller.DangNhapController;
import com.example.victorsport.Controller.QrDemoController;
import com.example.victorsport.Dto.GioHangTaiQuay;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import com.example.victorsport.Dto.SanPhamTrongGio;
import com.example.victorsport.Service.BanHangTaiQuayService;
import com.example.victorsport.Service.QrDemoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BanHangTaiQuayCartControllerTests {
    private BanHangTaiQuayService service;
    private MockMvc mvc;

    @BeforeEach void setUp() {
        service=mock(BanHangTaiQuayService.class);
        mvc=MockMvcBuilders.standaloneSetup(new BanHangTaiQuayController(service,mock(QrDemoService.class),mock(QrDemoController.class))).build();
    }

    private MockHttpSession session() {
        var session=new MockHttpSession();
        session.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP,new NguoiDungDangNhap(2,"nv@test.local","Nhân viên","Bán hàng"));
        return session;
    }
    private SanPhamTrongGio product(int quantity,int stock) {
        return new SanPhamTrongGio(1,"SP00001","Giày kiểm thử","Đen","40",quantity,stock,new BigDecimal("500000"));
    }

    @Test void themSanPhamTaiQuayVaTuChoiKhiChuaDangNhap() throws Exception {
        mvc.perform(post("/pos/cart/add").param("detailId","1"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
        var session=session();when(service.taoSanPhamTrongGio(1,2)).thenReturn(product(2,5));
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","1").param("quantity","2"))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/pos")).andExpect(flash().attributeExists("success"));
        var cart=(GioHangTaiQuay)session.getAttribute("gioHangTaiQuay");
        assertEquals(2,cart.timSanPham(1).getSoLuongMua());
        assertEquals(new BigDecimal("1000000.00"),cart.getTamTinh());
    }

    @Test void themSanPhamChanSoLuongKhongHopLeVaVuotTon() throws Exception {
        var session=session();
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","1").param("quantity","0"))
                .andExpect(flash().attributeExists("error"));
        verifyNoInteractions(service);

        when(service.taoSanPhamTrongGio(1,1)).thenReturn(product(1,1));
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","1").param("quantity","1"));
        when(service.taoSanPhamTrongGio(1,2)).thenReturn(product(2,2));
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","1").param("quantity","2"))
                .andExpect(flash().attributeExists("error"));
        var cart=(GioHangTaiQuay)session.getAttribute("gioHangTaiQuay");
        assertEquals(1,cart.timSanPham(1).getSoLuongMua());
    }

    @Test void themSanPhamKhongTonTaiVaHetHangKhongGhiVaoGio() throws Exception {
        var session=session();
        when(service.taoSanPhamTrongGio(1,1)).thenReturn(null);
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","1"))
                .andExpect(flash().attributeExists("error"));
        when(service.taoSanPhamTrongGio(2,1)).thenReturn(new SanPhamTrongGio(2,"SP2","Giày","Đen","41",1,0,BigDecimal.TEN));
        mvc.perform(post("/pos/cart/add").session(session).param("detailId","2"))
                .andExpect(flash().attributeExists("error"));
        assertNull(session.getAttribute("gioHangTaiQuay"));
    }

    @Test void capNhatSoLuongTuXoaDenSoLuongTonHienTai() throws Exception {
        var session=session();var cart=new GioHangTaiQuay();cart.themHoacCapNhat(product(1,5));
        session.setAttribute("gioHangTaiQuay",cart);
        when(service.taoSanPhamTrongGio(1,3)).thenReturn(product(3,3));
        mvc.perform(post("/pos/cart/update").session(session).param("detailId","1").param("quantity","3"))
                .andExpect(flash().attributeExists("success"));
        assertEquals(3,cart.timSanPham(1).getSoLuongMua());

        when(service.taoSanPhamTrongGio(1,4)).thenReturn(product(4,3));
        mvc.perform(post("/pos/cart/update").session(session).param("detailId","1").param("quantity","4"))
                .andExpect(flash().attributeExists("error"));
        assertEquals(3,cart.timSanPham(1).getSoLuongMua());

        mvc.perform(post("/pos/cart/update").session(session).param("detailId","1").param("quantity","0"))
                .andExpect(flash().attributeExists("success"));
        assertTrue(cart.isRong());
    }

    @Test void xoaMotSanPhamVaLamMoiGioThiXoaThongTinDonDangChon() throws Exception {
        var session=session();var cart=new GioHangTaiQuay();cart.themHoacCapNhat(product(1,5));
        cart.themHoacCapNhat(new SanPhamTrongGio(2,"SP2","Giày 2","Trắng","41",1,4,BigDecimal.TEN));
        session.setAttribute("gioHangTaiQuay",cart);session.setAttribute("idDonChoTaiQuay",20);
        session.setAttribute("idKhachHangTaiQuay",7);session.setAttribute("idPhieuGiamGiaTaiQuay",8);
        session.setAttribute("baoGiaGhnTaiQuay",new Object());
        mvc.perform(post("/pos/cart/remove").session(session).param("detailId","1"))
                .andExpect(flash().attributeExists("success"));
        assertNull(cart.timSanPham(1));assertNotNull(cart.timSanPham(2));

        mvc.perform(post("/pos/cart/clear").session(session)).andExpect(flash().attributeExists("success"));
        assertTrue(cart.isRong());
        assertNull(session.getAttribute("idDonChoTaiQuay"));assertNull(session.getAttribute("idKhachHangTaiQuay"));
        assertNull(session.getAttribute("idPhieuGiamGiaTaiQuay"));assertNull(session.getAttribute("baoGiaGhnTaiQuay"));
    }
}
