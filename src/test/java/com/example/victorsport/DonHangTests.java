package com.example.victorsport;

import com.example.victorsport.Controller.*;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import com.example.victorsport.Service.HoaDonService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DonHangTests {
    @Test void khachSuaHangPhaiDungCsrfVaChiSuaDonCuaMinh() throws Exception {
        var service=mock(HoaDonService.class);var mvc=MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();var s=khach();
        mvc.perform(post("/don-hang/10/san-pham").session(s).param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
        s.setAttribute("csrfSuaNhanHang","token");
        mvc.perform(post("/don-hang/10/san-pham").session(s).param("csrf","token").param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(redirectedUrl("/don-hang/10")).andExpect(flash().attributeExists("success"));
        verify(service).suaSanPhamDonChuaThanhToan(10,7,null,List.of(41),List.of(501),List.of(2));
    }

    @Test void suaDonQrMoGiaoDichMoiDeQuetVaChoXacNhanThanhToan() throws Exception {
        var service=mock(HoaDonService.class);
        when(service.duongDanThanhToanMoi(10)).thenReturn("/thanh-toan/qr-demo/10");
        var mvc=MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();var s=khach();
        s.setAttribute("csrfSuaNhanHang","token");
        mvc.perform(post("/don-hang/10/san-pham").session(s).param("csrf","token")
                        .param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(redirectedUrl("/thanh-toan/qr-demo/10"))
                .andExpect(flash().attributeExists("success"));
        verify(service).suaSanPhamDonChuaThanhToan(10,7,null,List.of(41),List.of(501),List.of(2));
        verify(service).duongDanThanhToanMoi(10);
    }

    @Test void loiLayDuongDanQrSauKhiLuuKhongBaoNhamLaLuuDonThatBai() throws Exception {
        var service=mock(HoaDonService.class);
        when(service.duongDanThanhToanMoi(10)).thenThrow(new org.springframework.dao.DataAccessResourceFailureException("lookup failed"));
        var mvc=MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();var s=khach();
        s.setAttribute("csrfSuaNhanHang","token");

        mvc.perform(post("/don-hang/10/san-pham").session(s).param("csrf","token")
                        .param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(redirectedUrl("/don-hang/10"))
                .andExpect(flash().attributeExists("success"))
                .andExpect(flash().attributeCount(1));
        verify(service).suaSanPhamDonChuaThanhToan(10,7,null,List.of(41),List.of(501),List.of(2));
    }

    @Test void nhanVienVaAdminDuocSuaSanPhamDonChuaThanhToan() throws Exception {
        var service=mock(HoaDonService.class);var mvc=MockMvcBuilders.standaloneSetup(new HoaDonController(service)).build();
        var staff=nhanVien("Nhân viên");((NguoiDungDangNhap)staff.getAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP)).themChucNang("ORDER_WRITE");
        mvc.perform(post("/quan-ly/hoa-don/10/san-pham").session(staff).param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(redirectedUrl("/quan-ly/hoa-don/10")).andExpect(flash().attributeExists("success"));
        mvc.perform(post("/quan-ly/hoa-don/10/san-pham").session(nhanVien("Quản trị viên")).param("idDong","41").param("idMau","501").param("soLuong","2"))
                .andExpect(redirectedUrl("/quan-ly/hoa-don/10")).andExpect(flash().attributeExists("success"));
        verify(service,times(2)).suaSanPhamDonChuaThanhToan(10,null,2,List.of(41),List.of(501),List.of(2));
    }

    @Test void suaThongTinNhanHangDungChuDonVaMaPhien() throws Exception {
        var service = mock(HoaDonService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();
        var session = khach();
        session.setAttribute("csrfSuaNhanHang", "ma-dung");
        mvc.perform(post("/don-hang/10/dia-chi").session(session)
                .param("ten", "Người nhận").param("sdt", "0912345678").param("diaChi", "12 Phố Mới"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
        mvc.perform(post("/don-hang/10/dia-chi").session(session).param("csrf", "ma-dung")
                .param("idKhachHang", "99").param("ten", "Người nhận").param("sdt", "0912345678").param("diaChi", "12 Phố Mới"))
                .andExpect(redirectedUrl("/don-hang/10")).andExpect(flash().attributeExists("success"));
        verify(service).suaDiaChiCuaKhach(10, 7, "Người nhận", "0912345678", "12 Phố Mới", null, null);
    }

    @Test void khachDangNhapTimTheoMaVanDonCuaMinh() throws Exception {
        var service=mock(HoaDonService.class);
        MockMvcBuilders.standaloneSetup(new DonHangController(service)).build()
                .perform(get("/don-hang").session(khach()).param("tuKhoa","GHN123").param("idKhachHang","99"))
                .andExpect(view().name("client/order/show")).andExpect(model().attribute("tuKhoa","GHN123"));
        verify(service).layDonCuaKhach(7,"GHN123");
    }
    @Test void truyVanTimDonGiuDieuKienChuDonVaSoDienThoai() {
        var jdbc=mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM khach_hang"),eq(7))).thenReturn(List.of(Map.of("id",7)));
        when(jdbc.queryForList(contains("id_khach_hang IS NULL"),eq("GHN123"),eq("GHN123"),eq("0325327602")))
                .thenReturn(List.of(Map.of("id",10)));
        var service=new HoaDonService(jdbc);
        service.layDonCuaKhach(7," ghn123 ");
        verify(jdbc).queryForList(argThat(sql -> sql.contains("id_khach_hang=?") && sql.contains("loai_don IN (1,2)") && sql.contains("vd.ma_van_don=?") && sql.contains("ISNULL(xoa_mem,0)=0")),eq(7),eq("GHN123"),eq("GHN123"));
        assertEquals(10,service.traCuuDon(" ghn123 ","0325327602"));
        verify(jdbc).queryForList(argThat(sql -> sql.contains("id_khach_hang IS NULL") && sql.contains("so_dien_thoai_khach_hang=?") && sql.contains("vd.ma_van_don=?")),eq("GHN123"),eq("GHN123"),eq("0325327602"));
    }

    @Test void danhSachDonCuaKhachUuTienDonVuaThanhToan() {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM khach_hang"), eq(7))).thenReturn(List.of(Map.of("id", 7)));

        new HoaDonService(jdbc).layDonCuaKhach(7);

        verify(jdbc).queryForList(argThat(sql -> sql.contains("id_khach_hang=? AND loai_don IN (1,2)")
                && sql.endsWith("ORDER BY COALESCE(ngay_thanh_toan, ngay_tao) DESC, id DESC")), eq(7));
    }
    @Test void khachVangLaiNhapMaVanDonCanDungSoDienThoai() throws Exception {
        var service=mock(HoaDonService.class);when(service.traCuuDon("GHN123","0325327602")).thenReturn(10);
        when(service.traCuuDon("GHN123","0912345678")).thenReturn(null);
        var mvc=MockMvcBuilders.standaloneSetup(new DonVangLaiController(service)).build();
        var s=new MockHttpSession();
        mvc.perform(post("/tra-cuu-don-hang").session(s).param("ma","GHN123").param("sdt","0325327602"))
                .andExpect(redirectedUrl("/don-vang-lai/10"));
        assertEquals(true,s.getAttribute("donVangLai_10"));
        var other=new MockHttpSession();
        mvc.perform(post("/tra-cuu-don-hang").session(other).param("ma","GHN123").param("sdt","0912345678"))
                .andExpect(redirectedUrl("/tra-cuu-don-hang")).andExpect(flash().attributeExists("error"));
        assertNull(other.getAttribute("donVangLai_10"));
    }
    @Test void maTraCuuSaiDinhDangKhongTruyVanDatabase() {
        var jdbc=mock(JdbcTemplate.class);var service=new HoaDonService(jdbc);
        assertNull(service.traCuuDon("ma' OR 1=1","0325327602"));
        assertNull(service.traCuuDon("GHN123","123"));
        verifyNoInteractions(jdbc);
    }
    @Test void adminHuyHoaDonNhanVienKhongDuocHuy() throws Exception {
        var service=mock(HoaDonService.class);
        var mvc=MockMvcBuilders.standaloneSetup(new HoaDonController(service)).build();
        mvc.perform(post("/quan-ly/hoa-don/10/huy")).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/quan-ly/hoa-don/10/huy").session(nhanVien("Nhân viên"))).andExpect(status().isForbidden());
        verifyNoInteractions(service);
        mvc.perform(post("/quan-ly/hoa-don/10/huy").session(nhanVien("Quản trị viên")).param("quayLai","danh-sach"))
                .andExpect(redirectedUrl("/quan-ly/hoa-don")).andExpect(flash().attributeExists("success"));
        verify(service).huyHoaDon(10,2);
    }

    @Test void adminKhongHuyDuocHoaDonDaXacNhan() {
        for(int trangThai:new int[]{0,2,3,4,5,6}) {
            var jdbc=mock(JdbcTemplate.class);
            when(jdbc.queryForList(contains("JOIN quyen_han"),eq(2))).thenReturn(List.of(Map.of("id",2)));
            when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10)))
                    .thenReturn(List.of(Map.of("trang_thai_hien_tai",trangThai)));
            assertThrows(IllegalArgumentException.class,()->new HoaDonService(jdbc).huyHoaDon(10,2));
            verify(jdbc,never()).update(anyString(),any(Object[].class));
        }
    }

    @Test void adminHuyDonHoanKhoVaLuuNguoiHuy() {
        var jdbc=mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("JOIN quyen_han"),eq(2))).thenReturn(List.of(Map.of("id",2)));
        when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10)))
                .thenReturn(List.of(Map.of("trang_thai_hien_tai",1)));
        when(jdbc.queryForList(contains("FROM hoa_don_chi_tiet"),eq(10)))
                .thenReturn(List.of(Map.of("id_chi_tiet_san_pham",9,"so_luong",2)));
        when(jdbc.update(contains("UPDATE chi_tiet_san_pham"),eq(2),eq(9))).thenReturn(1);
        when(jdbc.update(contains("UPDATE hoa_don"),eq(2),eq(10))).thenReturn(1);
        new HoaDonService(jdbc).huyHoaDon(10,2);
        verify(jdbc).update(contains("UPDATE chi_tiet_san_pham"),eq(2),eq(9));
        verify(jdbc).update(contains("UPDATE giao_dich_thanh_toan"),eq(10));
        verify(jdbc).update(contains("INSERT INTO lich_su_hoa_don"),eq(10),eq(2),eq(2));
    }

    @Test void huyDonChiDungKhachDangDangNhap() throws Exception {
        var service = mock(HoaDonService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();
        mvc.perform(post("/don-hang/10/huy")).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/don-hang/10/huy").session(nhanVien("Quản trị viên"))).andExpect(redirectedUrl("/login"));
        verifyNoInteractions(service);
        mvc.perform(post("/don-hang/10/huy").session(khach()).param("idKhachHang","999").param("quayLai","danh-sach"))
                .andExpect(redirectedUrl("/don-hang")).andExpect(flash().attribute("success","Đã hủy đơn hàng."));
        verify(service).huyDonCuaKhach(10,7);
    }

    @Test void huyDonLoiKhongBaoThanhCong() throws Exception {
        var service = mock(HoaDonService.class);
        doThrow(new IllegalArgumentException("Chỉ được hủy đơn đang chờ xác nhận.")).when(service).huyDonCuaKhach(10,7);
        MockMvcBuilders.standaloneSetup(new DonHangController(service)).build()
                .perform(post("/don-hang/10/huy").session(khach()))
                .andExpect(redirectedUrl("/don-hang/10")).andExpect(flash().attributeCount(1))
                .andExpect(flash().attribute("error","Chỉ được hủy đơn đang chờ xác nhận."));
    }

    @Test void donKhongThuocKhachKhongDuocHuy() {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM khach_hang"),eq(7))).thenReturn(List.of(Map.of("id",7)));
        assertThrows(IllegalArgumentException.class,()->new HoaDonService(jdbc).huyDonCuaKhach(10,7));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }

    @Test void khongDuocHuyTuLucGuiHang() {
        for (int trangThai : new int[]{0,4,5,6}) {
            var jdbc = mock(JdbcTemplate.class);
            when(jdbc.queryForList(contains("FROM khach_hang"),eq(7))).thenReturn(List.of(Map.of("id",7)));
            when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10),eq(7)))
                    .thenReturn(List.of(Map.of("trang_thai_hien_tai",trangThai)));
            assertThrows(IllegalArgumentException.class,()->new HoaDonService(jdbc).huyDonCuaKhach(10,7));
            verify(jdbc,never()).update(anyString(),any(Object[].class));
        }
    }

    @Test void khachVaKhachVangLaiDuocHuyDenBuocChuanBiChuaThanhToan() {
        for (int trangThai : new int[]{1,2,3}) for (boolean vangLai : new boolean[]{false,true}) {
            var jdbc=mock(JdbcTemplate.class);
            when(jdbc.queryForList(contains("FROM khach_hang"),eq(7))).thenReturn(List.of(Map.of("id",7)));
            var row=List.<Map<String,Object>>of(Map.of("trang_thai_hien_tai",trangThai,"id_phieu_giam_gia",3));
            if(vangLai) when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10))).thenReturn(row);
            else when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10),eq(7))).thenReturn(row);
            when(jdbc.queryForList(contains("FROM hoa_don_chi_tiet"),eq(10))).thenReturn(List.of(Map.of("id_chi_tiet_san_pham",9,"so_luong",2)));
            when(jdbc.update(contains("UPDATE chi_tiet_san_pham"),eq(2),eq(9))).thenReturn(1);
            if(vangLai) when(jdbc.update(contains("UPDATE hoa_don"),eq(10))).thenReturn(1);
            else when(jdbc.update(contains("UPDATE hoa_don"),eq(10),eq(7))).thenReturn(1);
            var service=new HoaDonService(jdbc);
            if(vangLai) service.huyDonVangLai(10,true);else service.huyDonCuaKhach(10,7);
            verify(jdbc).update(contains("UPDATE chi_tiet_san_pham"),eq(2),eq(9));
            verify(jdbc).update(contains("so_luong_su_dung=so_luong_su_dung+1"),eq(3));
            verify(jdbc).update(contains("UPDATE giao_dich_thanh_toan"),eq(10));
            if(vangLai) verify(jdbc).update(contains("trang_thai_hien_tai IN (1,2,3)"),eq(10));
            else verify(jdbc).update(contains("trang_thai_hien_tai IN (1,2,3)"),eq(10),eq(7));
        }
    }

    @Test void donDaCoTienThanhToanKhongTuHuy() {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("FROM khach_hang"),eq(7))).thenReturn(List.of(Map.of("id",7)));
        when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10),eq(7)))
                .thenReturn(List.of(Map.of("trang_thai_hien_tai",1)));
        when(jdbc.queryForList(contains("FROM giao_dich_thanh_toan"),eq(10))).thenReturn(List.of(Map.of("id",1)));
        assertThrows(IllegalArgumentException.class,()->new HoaDonService(jdbc).huyDonCuaKhach(10,7));
        verify(jdbc,never()).update(anyString(),any(Object[].class));
    }

    @Test void nhanVienXuLyDonDuocXacNhanVaChuanBi() throws Exception {
        var service=mock(HoaDonService.class);var mvc=MockMvcBuilders.standaloneSetup(new HoaDonController(service)).build();
        var nv=new NguoiDungDangNhap(3,"nv@local","Nhân viên","Nhân viên");nv.themChucNang("ORDER_WRITE");
        var session=new MockHttpSession();session.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP,nv);
        mvc.perform(post("/quan-ly/hoa-don/10/xac-nhan-don-cod").session(session)).andExpect(status().is3xxRedirection());
        mvc.perform(post("/quan-ly/hoa-don/10/chuan-bi").session(session)).andExpect(status().is3xxRedirection());
        mvc.perform(post("/quan-ly/hoa-don/10/gui-hang").session(session)).andExpect(status().is3xxRedirection());
        verify(service).xacNhanDonCod(10,3);verify(service).batDauChuanBi(10,3);verify(service).banGiaoShipper(10,3);
    }
    private MockHttpSession nhanVien(String quyen) {
        var s = new MockHttpSession();
        s.setAttribute(DangNhapController.KHOA_NGUOI_DUNG_DANG_NHAP,new NguoiDungDangNhap(2,"admin@gmail.com","Quản lý",quyen));
        return s;
    }
    private MockHttpSession khach() {
        var s = new MockHttpSession();s.setAttribute("khachHangOnlineDangNhap",7);return s;
    }

    @Test void chiAdminDuocXacNhanThanhToan() throws Exception {
        var service = mock(HoaDonService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new HoaDonController(service)).build();
        mvc.perform(post("/quan-ly/hoa-don/10/xac-nhan-thanh-toan")).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/quan-ly/hoa-don/10/xac-nhan-thanh-toan").session(nhanVien("Nhân viên"))).andExpect(status().isForbidden());
        verifyNoInteractions(service);
        mvc.perform(post("/quan-ly/hoa-don/10/xac-nhan-thanh-toan").session(nhanVien("Quản trị viên")))
                .andExpect(redirectedUrl("/quan-ly/hoa-don/10")).andExpect(flash().attributeExists("success"));
        verify(service).xacNhanThanhToan(10,2);
    }

    @Test void khachChiDuocXacNhanBangIdTrongPhien() throws Exception {
        var service = mock(HoaDonService.class);
        var mvc = MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();
        mvc.perform(post("/don-hang/10/da-nhan-hang")).andExpect(redirectedUrl("/login"));
        mvc.perform(post("/don-hang/10/da-nhan-hang").session(nhanVien("Quản trị viên"))).andExpect(redirectedUrl("/login"));
        verifyNoInteractions(service);
        mvc.perform(post("/don-hang/10/da-nhan-hang").session(khach()).param("idKhachHang","999"))
                .andExpect(redirectedUrl("/don-hang/10")).andExpect(flash().attributeExists("success"));
        verify(service).xacNhanDaNhanHang(10,7);
    }

    @Test void khongDuocXemSanPhamVaLichSuCuaDonKhac() throws Exception {
        var service = mock(HoaDonService.class);
        MockMvcBuilders.standaloneSetup(new DonHangController(service)).build()
                .perform(get("/don-hang/10").session(khach())).andExpect(status().isNotFound());
        verify(service).layDonCuaKhach(10,7);
        verify(service,never()).laySanPhamTrongHoaDon(anyInt());
        verify(service,never()).layLichSu(anyInt());
    }

    @Test void danhSachVaChiTietDocDungTaiKhoan() throws Exception {
        var service = mock(HoaDonService.class);var s = khach();
        when(service.layDonCuaKhach(10,7)).thenReturn(Map.of("id",10));
        var mvc = MockMvcBuilders.standaloneSetup(new DonHangController(service)).build();
        mvc.perform(get("/don-hang").session(s)).andExpect(view().name("client/order/show"))
                .andExpect(header().string("Cache-Control","no-store"));
        mvc.perform(get("/don-hang/10").session(s)).andExpect(view().name("client/order/detail"));
        verify(service).layDonCuaKhach(7);verify(service).layDonCuaKhach(10,7);
    }

    @Test void loiNhanHangHienThongBaoVaKhongBaoThanhCong() throws Exception {
        var service = mock(HoaDonService.class);
        doThrow(new IllegalArgumentException("Đơn không đang vận chuyển.")).when(service).xacNhanDaNhanHang(10,7);
        MockMvcBuilders.standaloneSetup(new DonHangController(service)).build()
                .perform(post("/don-hang/10/da-nhan-hang").session(khach()).param("quayLai","danh-sach"))
                .andExpect(redirectedUrl("/don-hang")).andExpect(flash().attribute("error","Đơn không đang vận chuyển."))
                .andExpect(flash().attributeCount(1));
    }

    @Test void donDaNhanHoacDangVanChuyenKhongDuocAdminXacNhanLai() {
        for (int trangThai : new int[]{4,5,6,0}) {
            var jdbc = mock(JdbcTemplate.class);
            when(jdbc.queryForList(contains("JOIN quyen_han"),eq(2))).thenReturn(List.of(Map.of("id",2)));
            when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10)))
                    .thenReturn(List.of(Map.of("trang_thai_hien_tai",trangThai)));
            assertThrows(IllegalArgumentException.class,()->new HoaDonService(jdbc).xacNhanThanhToan(10,2));
            verify(jdbc,never()).update(anyString(),any(Object[].class));
        }
    }

    @Test void daThanhToanDuKhongTaoGiaoDichTrung() {
        var jdbc = mock(JdbcTemplate.class);
        when(jdbc.queryForList(contains("SELECT TOP 1 pt.nha_cung_cap"),eq(10))).thenReturn(List.of(Map.of("nha_cung_cap","VietQR")));
        when(jdbc.queryForList(contains("JOIN quyen_han"),eq(2))).thenReturn(List.of(Map.of("id",2)));
        when(jdbc.queryForList(contains("WITH (UPDLOCK,HOLDLOCK)"),eq(10)))
                .thenReturn(List.of(Map.of("trang_thai_hien_tai",1,"tong_tien_sau_giam",new BigDecimal("100000"))));
        when(jdbc.queryForList(contains("FROM hoa_don_chi_tiet"),eq(10))).thenReturn(List.of(Map.of("id",1)));
        when(jdbc.queryForObject(contains("SUM(so_tien)"),eq(BigDecimal.class),eq(10))).thenReturn(new BigDecimal("100000"));
        when(jdbc.update(contains("UPDATE hoa_don"),eq(2),eq(10))).thenReturn(1);
        new HoaDonService(jdbc).xacNhanThanhToan(10,2);
        verify(jdbc,never()).update(contains("INSERT INTO giao_dich_thanh_toan"),any(Object[].class));
        verify(jdbc).update(contains("INSERT INTO lich_su_hoa_don"),eq(10),eq(2),eq(2));
    }
}
