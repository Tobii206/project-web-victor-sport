package com.example.victorsport.Controller;

import com.example.victorsport.Dto.PhieuGiamGiaForm;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import com.example.victorsport.Service.QuanLyPhieuGiamGiaService;
import com.example.victorsport.Service.KiemTraForm;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@Controller
@RequestMapping("/quan-ly/phieu-giam-gia")
public class QuanLyPhieuGiamGiaController {
    private final QuanLyPhieuGiamGiaService service;
    public QuanLyPhieuGiamGiaController(QuanLyPhieuGiamGiaService service) { this.service = service; }

    private boolean laFreeship(Map<String,Object> data) {
        Object value=data.get("ap_dung_van_chuyen");
        return Boolean.TRUE.equals(value) || value instanceof Number n && n.intValue()==1;
    }
    private void loaiManHinh(Model model,boolean freeship) {
        model.addAttribute("phieuFreeship",freeship);
        model.addAttribute("tenChucNang",freeship?"Quản lý phiếu giảm giá vận chuyển":"Quản lý phiếu giảm tiền hàng");
        model.addAttribute("duongDanDanhSach","/quan-ly/phieu-giam-gia?loai="+(freeship?"1":"0"));
    }

    private NguoiDungDangNhap xem(HttpSession session, Model model) {
        var user = DangNhapController.layNguoiDungDangNhap(session, model);
        model.addAttribute("chiXem",user != null && !user.isQuanLy());
        model.addAttribute("activeMenu", "phieu-giam-gia");
        model.addAttribute("tenChucNang", "Quản lý phiếu giảm giá");
        return user;
    }

    private NguoiDungDangNhap quanLy(HttpSession session, Model model) {
        var user=xem(session,model);
        if(user!=null&&!user.isQuanLy())throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return user;
    }

    @GetMapping
    public String danhSach(@RequestParam(defaultValue="") String tuKhoa,
                           @RequestParam(defaultValue="") String trangThai,@RequestParam(defaultValue="") String kieuGiam,
                           @RequestParam(defaultValue="") String tuNgay,@RequestParam(defaultValue="") String denNgay,HttpSession session, Model model) {
        if (xem(session, model) == null) return "redirect:/login";
        model.addAttribute("tuKhoa", tuKhoa); model.addAttribute("trangThai", trangThai);model.addAttribute("kieuGiam",kieuGiam);
        model.addAttribute("tuNgay",tuNgay);model.addAttribute("denNgay",denNgay);
        loaiManHinh(model,false);
        try { model.addAttribute("danhSach",service.tim(tuKhoa,trangThai,kieuGiam,tuNgay,denNgay)); }
        catch (IllegalArgumentException e) {model.addAttribute("danhSach",List.of());model.addAttribute("error",e.getMessage());}
        catch (DataAccessException e) { model.addAttribute("error", "Chưa tải được danh sách. Vui lòng thử lại."); }
        return "admin/voucher/show";
    }

    @GetMapping("/them")
    public String them(HttpSession session, Model model) {
        if (quanLy(session, model) == null) return "redirect:/login";
        loaiManHinh(model,false);
        model.addAttribute("duongDanLuu", "/quan-ly/phieu-giam-gia/luu");
        if (!model.containsAttribute("uuDai")) model.addAttribute("uuDai", Map.of("trang_thai", true, "so_luong_su_dung", 0,"loai_phieu_giam_gia",false));
        return "admin/voucher/update";
    }

    @GetMapping("/{id}")
    public String sua(@PathVariable int id, HttpSession session, Model model, RedirectAttributes flash) {
        if (xem(session, model) == null) return "redirect:/login";
        try {
            var data = service.lay(id);
            if(laFreeship(data)) throw new IllegalArgumentException("Phiếu giảm phí vận chuyển đã bị gỡ khỏi hệ thống.");
            loaiManHinh(model,false);
            if (!model.containsAttribute("uuDai")) model.addAttribute("uuDai", data);
            model.addAttribute("idUuDai", id);
            model.addAttribute("duongDanLuu", "/quan-ly/phieu-giam-gia/" + id + "/luu");
            model.addAttribute("maUuDai", data.get("ma_phieu_giam_gia"));
            
            return "admin/voucher/update";
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error", "Chưa tải được chi tiết. Vui lòng thử lại."); }
        return "redirect:/quan-ly/phieu-giam-gia";
    }

    @PostMapping({"/luu", "/{id}/luu"})
    public String luu(@PathVariable(required=false) Integer id,
                      @Valid @ModelAttribute PhieuGiamGiaForm form, BindingResult loiForm,
                      @RequestParam Map<String,String> data, HttpSession session, Model model, RedirectAttributes flash) {
        if (quanLy(session, model) == null) return "redirect:/login";
        if (!data.containsKey("ap_dung_van_chuyen")) form.setAp_dung_van_chuyen(0);
        form.setChi_ap_dung_ha_noi(0);
        try {
            KiemTraForm.kiemTra(loiForm);
            int ketQua = service.luu(id, form);
            flash.addFlashAttribute("success","Đã lưu phiếu giảm tiền hàng.");
            return "redirect:/quan-ly/phieu-giam-gia/" + ketQua;
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error", "Không lưu được phiếu giảm giá. Vui lòng thử lại."); }
        Map<String,Object> nhap = new LinkedHashMap<>(data);
        nhap.put("trang_thai", "1".equals(data.get("trang_thai")));
        nhap.put("loai_phieu_giam_gia", "1".equals(data.get("loai_phieu_giam_gia")));
        nhap.put("ap_dung_van_chuyen", false);
        nhap.put("chi_ap_dung_ha_noi", false);
        flash.addFlashAttribute("uuDai", nhap);
        return "redirect:/quan-ly/phieu-giam-gia/" + (id == null ? "them" : id);
    }

    @PostMapping("/{id}/ngung")
    public String ngung(@PathVariable int id, HttpSession session, Model model, RedirectAttributes flash) {
        if (quanLy(session, model) == null) return "redirect:/login";
        try { service.ngung(id); flash.addFlashAttribute("success", "Đã ngừng áp dụng phiếu."); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error", e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error", "Chưa cập nhật được trạng thái. Vui lòng thử lại."); }
        return "redirect:/quan-ly/phieu-giam-gia";
    }
}
