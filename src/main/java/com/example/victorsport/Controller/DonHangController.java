package com.example.victorsport.Controller;

import com.example.victorsport.Service.HoaDonService;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/don-hang")
public class DonHangController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DonHangController.class);
    private final HoaDonService service;
    public DonHangController(HoaDonService service) { this.service = service; }

    private Integer khachHang(HttpSession session) {
        Object id = session.getAttribute("khachHangOnlineDangNhap");
        if (id instanceof Integer) return (Integer) id;
        return null;
    }

    @GetMapping
    public String danhSach(@RequestParam(defaultValue="") String tuKhoa,HttpSession session,HttpServletResponse response,Model model) {
        response.setHeader("Cache-Control","no-store");
        Integer khach = khachHang(session);
        if (khach == null) return "redirect:/login";
        model.addAttribute("tuKhoa",tuKhoa.trim());
        try { model.addAttribute("donHang",tuKhoa.isBlank()?service.layDonCuaKhach(khach):service.layDonCuaKhach(khach,tuKhoa)); }
        catch (IllegalArgumentException e) { model.addAttribute("error",e.getMessage()); }
        catch (DataAccessException e) { model.addAttribute("error","Chưa tải được đơn hàng. Vui lòng thử lại."); }
        return "client/order/show";
    }

    @GetMapping("/{id}")
    public String chiTiet(@PathVariable int id,HttpSession session,HttpServletResponse response,Model model,RedirectAttributes flash) {
        response.setHeader("Cache-Control","no-store");
        Integer khach = khachHang(session);
        if (khach == null) return "redirect:/login";
        try {
            var don = service.layDonCuaKhach(id,khach);
            if (don == null || don.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Không tìm thấy đơn hàng.");
            model.addAttribute("don",don);
            if (session.getAttribute("csrfSuaNhanHang") == null) {
                session.setAttribute("csrfSuaNhanHang", java.util.UUID.randomUUID().toString());
            }
            model.addAttribute("sanPham",service.laySanPhamTrongHoaDon(id));
            model.addAttribute("sanPhamDaDoi",service.laySanPhamDaDoi(id));
            model.addAttribute("lichSu",service.layLichSu(id));
            boolean coTheSua=service.coTheSuaSanPhamDonChuaThanhToan(id,khach);
            model.addAttribute("coTheSuaSanPhamDon",coTheSua);
            if(coTheSua) {
                var bienThe=service.layMauCoTheChonSuaDon();
                model.addAttribute("mauCoTheChonSua",bienThe);
                model.addAttribute("sanPhamCoTheChonSua",service.nhomSanPhamCoTheChonSuaDon(bienThe));
            }
            return "client/order/detail";
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error","Chưa tải được chi tiết đơn hàng. Vui lòng thử lại."); }
        return "redirect:/don-hang";
    }

    @PostMapping("/{id}/dia-chi")
    public String suaDiaChi(@PathVariable int id, @RequestParam String ten, @RequestParam String sdt,
                            @RequestParam String diaChi, @RequestParam(required = false) Integer tinh,
                            @RequestParam(required = false) Integer xa, @RequestParam(required = false) String csrf,
                            HttpSession session, RedirectAttributes flash) {
        Integer khach = khachHang(session);
        if (khach == null) return "redirect:/login";
        if (csrf == null || !csrf.equals(session.getAttribute("csrfSuaNhanHang"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        try {
            service.suaDiaChiCuaKhach(id, khach, ten, sdt, diaChi, tinh, xa);
            flash.addFlashAttribute("success", "Đã cập nhật thông tin nhận hàng.");
            return "redirect:/don-hang/" + id;
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (IllegalStateException e) {
            flash.addFlashAttribute("error", "Chưa kiểm tra được khu vực giao hàng. Vui lòng thử lại hoặc liên hệ cửa hàng.");
        } catch (DataAccessException e) {
            flash.addFlashAttribute("error", "Chưa lưu được thông tin nhận hàng. Vui lòng thử lại.");
        }
        flash.addFlashAttribute("moSuaNhanHang", true);
        return "redirect:/don-hang/" + id;
    }

    @PostMapping("/{id}/san-pham")
    public String suaSanPham(@PathVariable int id,@RequestParam("idDong") java.util.List<Integer> dongIds,
                             @RequestParam("idMau") java.util.List<Integer> mauIds,
                             @RequestParam("soLuong") java.util.List<Integer> soLuongs,
                             @RequestParam(required=false) String csrf,HttpSession session,RedirectAttributes flash) {
        Integer khach=khachHang(session);
        if(khach==null) return "redirect:/login";
        if(csrf==null || !csrf.equals(session.getAttribute("csrfSuaNhanHang"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        try {
            service.suaSanPhamDonChuaThanhToan(id,khach,null,dongIds,mauIds,soLuongs);
            flash.addFlashAttribute("success","Đã cập nhật sản phẩm, size/màu và số lượng. Mã thanh toán cũ đã được làm mới.");
            try {
                String trangThanhToanMoi=service.duongDanThanhToanMoi(id);
                if(trangThanhToanMoi!=null) return "redirect:"+trangThanhToanMoi;
            } catch (DataAccessException routeError) {
                // The edit has already committed; a failed follow-up lookup must not claim it failed.
                log.warn("Đã sửa đơn {} nhưng không tải được đường dẫn thanh toán mới", id, routeError);
            }
        } catch(IllegalArgumentException | IllegalStateException e) { flash.addFlashAttribute("error",e.getMessage()); }
        catch(DataAccessException e) { log.error("Không sửa được sản phẩm đơn hàng {}", id, e); flash.addFlashAttribute("error","Chưa cập nhật được sản phẩm. Vui lòng tải lại đơn hàng."); }
        return "redirect:/don-hang/"+id;
    }

    @PostMapping("/{id}/da-nhan-hang")
    public String daNhanHang(@PathVariable int id,@RequestParam(defaultValue="chi-tiet") String quayLai,
                             HttpSession session,RedirectAttributes flash) {
        Integer khach = khachHang(session);
        if (khach == null) return "redirect:/login";
        try {
            service.xacNhanDaNhanHang(id,khach);
            flash.addFlashAttribute("success","Đã xác nhận nhận hàng. Cảm ơn bạn đã mua sắm tại VictorSport!");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error","Chưa xác nhận được nhận hàng. Vui lòng thử lại."); }
        if ("danh-sach".equals(quayLai)) return "redirect:/don-hang";
        return "redirect:/don-hang/" + id;
    }

    @PostMapping("/{id}/huy")
    public String huyDon(@PathVariable int id,@RequestParam(defaultValue="chi-tiet") String quayLai,
                         HttpSession session,RedirectAttributes flash) {
        Integer khach = khachHang(session);
        if (khach == null) return "redirect:/login";
        try {
            service.huyDonCuaKhach(id,khach);
            flash.addFlashAttribute("success","Đã hủy đơn hàng.");
        } catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        catch (DataAccessException e) { flash.addFlashAttribute("error","Chưa hủy được đơn hàng. Vui lòng thử lại."); }
        if ("danh-sach".equals(quayLai)) return "redirect:/don-hang";
        return "redirect:/don-hang/" + id;
    }
}
