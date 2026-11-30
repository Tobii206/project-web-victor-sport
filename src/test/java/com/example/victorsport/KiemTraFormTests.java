package com.example.victorsport;

import com.example.victorsport.Service.KiemTraForm;
import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import static org.junit.jupiter.api.Assertions.*;

class KiemTraFormTests {
    @Test void khongNemLoiKhiFormHopLe() {
        assertDoesNotThrow(()->KiemTraForm.kiemTra(new BeanPropertyBindingResult(new Object(),"form")));
    }
    @Test void hienThongBaoDeHieuChoLoiChuyenDoiTien() {
        var loi=new BeanPropertyBindingResult(new Object(),"form");
        loi.addError(new FieldError("form","gia_ban","khong-phai-so",true,null,null,"typeMismatch"));
        var ex=assertThrows(IllegalArgumentException.class,()->KiemTraForm.kiemTra(loi));
        assertTrue(ex.getMessage().contains("Giá trị tiền phải là số hợp lệ"));
    }
    @Test void giuThongBaoBeanValidationChoLoiNghiepVu() {
        var loi=new BeanPropertyBindingResult(new Object(),"form");
        loi.addError(new FieldError("form","ten","",false,null,null,"Tên không được để trống."));
        var ex=assertThrows(IllegalArgumentException.class,()->KiemTraForm.kiemTra(loi));
        assertEquals("Tên không được để trống.",ex.getMessage());
    }
}
