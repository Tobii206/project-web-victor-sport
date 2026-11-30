package com.example.victorsport;

import com.example.victorsport.Controller.DiaChiGhnController;
import com.example.victorsport.Service.GhnService;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DiaChiGhnControllerTests {
    @Test void traDanhSachTinhVaXaKhongLuuCacheTrinhDuyet() throws Exception {
        var ghn=mock(GhnService.class);when(ghn.tinhMoi()).thenReturn(List.of());when(ghn.xaMoi(1)).thenReturn(List.of());
        var mvc=MockMvcBuilders.standaloneSetup(new DiaChiGhnController(ghn)).build();
        mvc.perform(get("/thanh-toan/ghn/dia-chi")).andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"));
        mvc.perform(get("/thanh-toan/ghn/dia-chi").param("cap","xa").param("tinh","1"))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control","no-store"));
        verify(ghn).tinhMoi();verify(ghn).xaMoi(1);
    }
    @Test void traLoiRiengChoCapSaiVaGhnChuaSanSang() throws Exception {
        var ghn=mock(GhnService.class);when(ghn.tinhMoi()).thenThrow(new IllegalStateException("Chưa cấu hình GHN."));
        var mvc=MockMvcBuilders.standaloneSetup(new DiaChiGhnController(ghn)).build();
        mvc.perform(get("/thanh-toan/ghn/dia-chi").param("cap","huyen"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").exists());
        mvc.perform(get("/thanh-toan/ghn/dia-chi"))
                .andExpect(status().isServiceUnavailable()).andExpect(jsonPath("$.error").value("Chưa cấu hình GHN."));
    }
}
