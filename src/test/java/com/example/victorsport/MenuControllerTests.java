package com.example.victorsport;

import com.example.victorsport.Controller.MenuController;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MenuControllerTests {
    @Test void khongDangNhapDuocChuyenDenTrangDangNhap() throws Exception {
        MockMvcBuilders.standaloneSetup(new MenuController()).build()
                .perform(get("/quan-ly/hoa-don"))
                .andExpect(status().is3xxRedirection()).andExpect(view().name("redirect:/login"));
    }
    @Test void dangNhapMoDuocTrangChucNangPlaceholder() throws Exception {
        var session=new MockHttpSession();session.setAttribute("nguoiDungDangNhap",new NguoiDungDangNhap(4,"nv@example.com","Nhân viên","Nhân viên"));
        MockMvcBuilders.standaloneSetup(new MenuController()).build()
                .perform(get("/quan-ly/hoa-don").session(session))
                .andExpect(status().isOk()).andExpect(view().name("admin/dashboard/placeholder"))
                .andExpect(model().attribute("activeMenu","hoa-don"))
                .andExpect(model().attribute("tenChucNang","Quản lý hóa đơn"));
    }
}
