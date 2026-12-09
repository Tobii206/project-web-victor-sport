package com.example.victorsport.Controller;

import com.example.victorsport.Service.DoiHangService;
import com.example.victorsport.Service.TraHangService.Quyen;
import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DoiHangController {
    private final DoiHangService service;
    public DoiHangController(DoiHangService service){this.service=service;}
    private boolean admin(HttpServletRequest r){return r.getRequestURI().substring(r.getContextPath().length()).startsWith("/quan-ly/");}
    private Quyen quyen(int order,boolean isAdmin,HttpSession s,Model m){
        if(isAdmin){var u=DangNhapController.layNguoiDungDangNhap(s,m);if(u==null||!u.isXuLyDonHang())throw new ResponseStatusException(HttpStatus.FORBIDDEN);return new Quyen(null,false,u.getId());}
        Integer customer=s.getAttribute("khachHangOnlineDangNhap") instanceof Integer n?n:null;
        if(customer==null&&!DonVangLaiController.dungPhien(s,order))throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return new Quyen(customer,customer==null&&DonVangLaiController.dungPhien(s,order),null);
    }
    private void model(Model m,HttpSession s,boolean isAdmin){if(s.getAttribute("csrfTraHang")==null)s.setAttribute("csrfTraHang",UUID.randomUUID().toString());m.addAttribute("csrfTraHang",s.getAttribute("csrfTraHang"));m.addAttribute("quanTri",isAdmin);m.addAttribute("activeMenu","doi-hang");m.addAttribute("baseDoi",isAdmin?"/quan-ly/doi-hang":"/doi-hang");m.addAttribute("baseTra",isAdmin?"/quan-ly/tra-hang":"/tra-hang");}
    private void csrf(HttpSession s,String token){if(token==null||token.isBlank()||!token.equals(s.getAttribute("csrfTraHang")))throw new ResponseStatusException(HttpStatus.FORBIDDEN);}
    @GetMapping({"/doi-hang/don/{id}","/quan-ly/doi-hang/don/{id}"})
    public String form(@PathVariable int id,HttpServletRequest r,HttpServletResponse response,HttpSession s,Model m){response.setHeader("Cache-Control","no-store");boolean isAdmin=admin(r);var q=quyen(id,isAdmin,s,m);model(m,s,isAdmin);try{m.addAllAttributes(service.form(id,q));}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());}m.addAttribute("maTao",UUID.randomUUID().toString());return "client/exchange/show";}
    @PostMapping({"/doi-hang/don/{id}","/quan-ly/doi-hang/don/{id}"})
    public String tao(@PathVariable int id,@RequestParam Map<String,String> f,@RequestParam(required=false) List<Integer> dong,HttpServletRequest r,HttpSession s,Model m,RedirectAttributes flash){csrf(s,f.get("csrf"));boolean isAdmin=admin(r);var q=quyen(id,isAdmin,s,m);String base=isAdmin?"/quan-ly/doi-hang":"/doi-hang";try{int request=service.tao(id,q,dong,f);flash.addFlashAttribute("success","Đã gửi yêu cầu đổi hàng.");return "redirect:"+base+"/"+request;}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());flash.addFlashAttribute("formDoiHang",f);flash.addFlashAttribute("dongDaChon",dong==null?List.of():dong);}catch(DataAccessException e){flash.addFlashAttribute("error","Chưa tạo được yêu cầu đổi hàng. Vui lòng tải lại trang và thử lại.");}return "redirect:"+base+"/don/"+id;}
    @GetMapping({"/doi-hang/{id:[0-9]+}","/quan-ly/doi-hang/{id:[0-9]+}"})
    public String detail(@PathVariable int id,HttpServletRequest r,HttpServletResponse response,HttpSession s,Model m){response.setHeader("Cache-Control","no-store");boolean isAdmin=admin(r);try{var q=quyen(service.idDon(id),isAdmin,s,m);model(m,s,isAdmin);m.addAllAttributes(service.chiTiet(id,q));return isAdmin?"admin/exchange/show":"client/exchange/show";}catch(IllegalArgumentException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());}}
    @PostMapping("/doi-hang/{id}/huy")
    public String khachHuy(@PathVariable int id,@RequestParam String csrf,HttpSession s,Model m,RedirectAttributes flash){csrf(s,csrf);try{service.khachXuLy(id,quyen(service.idDon(id),false,s,m),"huy",null,null);flash.addFlashAttribute("success","Đã cập nhật yêu cầu đổi hàng.");}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}catch(DataAccessException e){flash.addFlashAttribute("error","Chưa cập nhật được yêu cầu đổi hàng.");}return "redirect:/doi-hang/"+id;}
    @PostMapping("/doi-hang/{id}/gui-ghn")
    public String taoVanDonGhn(@PathVariable int id,@RequestParam String csrf,HttpSession s,Model m,RedirectAttributes flash){csrf(s,csrf);try{String tracking=service.taoVanDonGhn(id,quyen(service.idDon(id),false,s,m));flash.addFlashAttribute("success","Đã tạo vận đơn GHN "+tracking+" từ thông tin đơn hàng. Khách hàng thanh toán phí gửi.");}catch(IllegalArgumentException|IllegalStateException e){flash.addFlashAttribute("error",e.getMessage());}catch(DataAccessException e){flash.addFlashAttribute("error","Chưa lưu được vận đơn GHN. Vui lòng tải lại để kiểm tra mã vận đơn.");}return "redirect:/doi-hang/"+id;}
    @GetMapping("/quan-ly/doi-hang")
    public String list(@RequestParam(defaultValue="") String tuKhoa,HttpSession s,Model m,HttpServletResponse response){response.setHeader("Cache-Control","no-store");var q=quyen(0,true,s,m);model(m,s,true);try{m.addAllAttributes(service.danhSach(q,tuKhoa));}catch(IllegalArgumentException e){m.addAttribute("error",e.getMessage());}return "admin/exchange/show";}
    @PostMapping("/quan-ly/doi-hang/{id}/xu-ly")
    public String staff(@PathVariable int id,@RequestParam String action,@RequestParam(defaultValue="") String ghiChu,@RequestParam String csrf,HttpSession s,Model m,RedirectAttributes flash){csrf(s,csrf);var q=quyen(0,true,s,m);try{service.staffAction(id,q,action,ghiChu);flash.addFlashAttribute("success","Đã cập nhật yêu cầu đổi hàng.");}catch(IllegalArgumentException e){flash.addFlashAttribute("error",e.getMessage());}catch(DataAccessException e){flash.addFlashAttribute("error","Chưa cập nhật đổi hàng. Giao dịch và tồn kho được giữ nguyên.");}return "redirect:/quan-ly/doi-hang/"+id;}
}
