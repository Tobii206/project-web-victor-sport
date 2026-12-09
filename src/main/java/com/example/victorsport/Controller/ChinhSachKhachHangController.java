package com.example.victorsport.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ChinhSachKhachHangController {
    @GetMapping("/chinh-sach-doi-tra")
    public String chinhSachDoiTra() {
        return "client/policy/returns";
    }
}
