package com.example.victorsport.Controller;

import com.example.victorsport.Service.QuanLySanPhamService;
import com.example.victorsport.Dto.NguoiDungDangNhap;
import com.example.victorsport.Dto.SanPhamForm;
import com.example.victorsport.Dto.MauGiayForm;
import com.example.victorsport.Service.KiemTraForm;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.dao.DataAccessException;
import java.util.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import java.io.IOException;

@Controller
@RequestMapping("/quan-ly/san-pham")
public class QuanLySanPhamController {
    private final QuanLySanPhamService service;
    public QuanLySanPhamController(QuanLySanPhamService service) {this.service=service;}

    @ModelAttribute("cacDoiTuong")
    public List<Map<String, String>> cacDoiTuong() {
        return QuanLySanPhamService.DOI_TUONG;
    }
    @ExceptionHandler(org.springframework.web.multipart.MaxUploadSizeExceededException.class)
    public String anhQuaLon(jakarta.servlet.http.HttpServletRequest request,RedirectAttributes flash) {
        flash.addFlashAttribute("error","Ảnh vượt quá dung lượng cho phép. Vui lòng chọn ảnh tối đa 5 MB.");
        String[] muc=request.getRequestURI().split("/");
        if(muc.length>3 && muc[3].matches("[0-9]+")) return "redirect:/quan-ly/san-pham/"+muc[3]+"#anh-san-pham";
        return "redirect:/quan-ly/san-pham";
    }
    private NguoiDungDangNhap nguoiDung(HttpSession session,Model model) {
        model.addAttribute("activeMenu","san-pham");
        return DangNhapController.layNguoiDungDangNhap(session,model);
    }
    @GetMapping
    public String danhSach(@RequestParam Map<String,String> loc,HttpSession session,Model model) {
        if (nguoiDung(session,model)==null) return "redirect:/login";
        model.addAttribute("loc",loc);
        try {model.addAttribute("danhMuc",service.danhMuc());model.addAttribute("sanPham",service.tim(loc));}
        catch(IllegalArgumentException e) {model.addAttribute("error",e.getMessage());model.addAttribute("sanPham",List.of());}
        catch(DataAccessException e) {model.addAttribute("error","Chưa tải được sản phẩm. Vui lòng thử lại.");model.addAttribute("sanPham",List.of());}
        return "admin/product/show";
    }
    @GetMapping("/them")
    public String them(HttpSession session,Model model) {
        if (nguoiDung(session,model)==null) return "redirect:/login";
        model.addAttribute("danhMuc",service.danhMuc());
        if (!model.containsAttribute("sanPham")) model.addAttribute("sanPham",Map.of("trang_thai_kinh_doanh",true));
        return "admin/product/update";
    }
    @GetMapping("/{id}")
    public String chiTiet(@PathVariable int id,@RequestParam(required=false) Integer mau,HttpSession session,Model model,RedirectAttributes flash) {
        if (nguoiDung(session,model)==null) return "redirect:/login";
        try {
            var sp=service.lay(id);
            if (!model.containsAttribute("sanPham")) model.addAttribute("sanPham",sp);
            model.addAttribute("idSanPham",id);model.addAttribute("maSanPham",sp.get("ma_san_pham"));
            model.addAttribute("danhMuc",service.danhMuc());
            var cacMau=service.layMau(id);var cacAnh=service.layAnh(id);model.addAttribute("cacMau",cacMau);model.addAttribute("cacAnh",cacAnh);
            model.addAttribute("nhomMau",QuanLySanPhamService.nhomTheoMau(cacMau,cacAnh));
            if(!model.containsAttribute("mauAnhDangChon") && !cacMau.isEmpty()) model.addAttribute("mauAnhDangChon",mau==null?cacMau.get(0).get("id"):mau);
            if (!model.containsAttribute("mauForm")) {
                Map<String,Object> mauForm=new LinkedHashMap<>(Map.of("trang_thai",true,"so_luong",0));
                if (mau!=null) {
                    boolean timThay=false;
                    for(var pb:cacMau) if(((Number)pb.get("id")).intValue()==mau) {mauForm=pb;timThay=true;break;}
                    if(!timThay)throw new IllegalArgumentException("Không tìm thấy mẫu giày.");
                } else if (!cacMau.isEmpty()) {
                    // Dùng ghi chú của mẫu đầu tiên cho mẫu mới; giá lấy từ sản phẩm khi lưu.
                    // Lấy mẫu được tạo đầu tiên (ID nhỏ nhất), không phụ thuộc thứ tự hiển thị danh sách.
                    Map<String,Object> mauDauTien=cacMau.stream()
                            .min(Comparator.comparingInt(pb -> ((Number)pb.get("id")).intValue()))
                            .orElseThrow();
                    mauForm.put("ghi_chu",mauDauTien.get("ghi_chu"));
                }
                model.addAttribute("mauForm",mauForm);
            }
            return "admin/product/update";
        } catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());return "redirect:/quan-ly/san-pham";}
    }
    @PostMapping({"/luu","/{id}/luu"})
    public String luu(@PathVariable(required=false) Integer id,@Valid @ModelAttribute SanPhamForm duLieu,BindingResult loiForm,@RequestParam Map<String,String> data,HttpSession session,Model model,RedirectAttributes flash) {
        var user=nguoiDung(session,model);if(user==null)return "redirect:/login";
        try {KiemTraForm.kiemTra(loiForm);int ketQua=service.luu(id,data,user.getId());flash.addFlashAttribute("success","Đã lưu sản phẩm. Bạn có thể thêm các mẫu size, màu và ảnh bên dưới.");return "redirect:/quan-ly/san-pham/"+ketQua;}
        catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());}
        catch(DataAccessException e) {flash.addFlashAttribute("error","Không lưu được sản phẩm. Vui lòng thử lại.");}
        // Giữ dữ liệu vừa nhập để người dùng sửa lỗi.
        Map<String,Object> form=new LinkedHashMap<>(data);form.put("trang_thai_kinh_doanh","1".equals(data.get("trang_thai_kinh_doanh")));
        flash.addFlashAttribute("sanPham",form);
        return "redirect:/quan-ly/san-pham/"+(id==null?"them":id);
    }
    @PostMapping("/{id}/xoa")
    public String xoa(@PathVariable int id,HttpSession session,Model model,RedirectAttributes flash) {
        var user=nguoiDung(session,model);if(user==null)return "redirect:/login";
        try {service.xoa(id,user.getId());flash.addFlashAttribute("success","Đã xóa sản phẩm khỏi danh sách bán. Dữ liệu hóa đơn được giữ lại.");}
        catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/quan-ly/san-pham";
    }
    @PostMapping("/{id}/mau/{mau}/bo-sung")
    public String boSungTonKho(@PathVariable int id,@PathVariable int mau,@RequestParam int soLuong,
                               @RequestParam(required=false) String csrfBoSungKho,
                               @RequestParam(defaultValue="") String tuNgay,@RequestParam(defaultValue="") String denNgay,
                               @RequestParam(defaultValue="tat-ca") String kenh,@RequestParam(required=false) Integer trangThai,
                               @RequestParam(defaultValue="") String thanhToan,HttpSession session,Model model,RedirectAttributes flash) {
        var user=nguoiDung(session,model);if(user==null)return "redirect:/login";
        if(!user.isSuaSanPham()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        if(csrfBoSungKho==null || !csrfBoSungKho.equals(session.getAttribute("csrfBoSungKho")))
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        try {
            service.boSungTonKho(id,mau,soLuong,user.getId());
            flash.addFlashAttribute("success","Đã bổ sung "+soLuong+" đôi vào tồn kho.");
        } catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());}
        catch(DataAccessException e) {flash.addFlashAttribute("error","Chưa bổ sung được hàng vào kho. Vui lòng thử lại.");}
        flash.addAttribute("tuNgay",tuNgay);flash.addAttribute("denNgay",denNgay);flash.addAttribute("kenh",kenh);
        if(trangThai!=null) flash.addAttribute("trangThai",trangThai);
        flash.addAttribute("thanhToan",thanhToan);
        return "redirect:/quan-ly/thong-ke";
    }
    @PostMapping("/{id}/mau/luu")
    public String luuMau(@PathVariable int id,@RequestParam(required=false) Integer idMau,@Valid @ModelAttribute MauGiayForm duLieu,BindingResult loiForm,@RequestParam Map<String,String> data,HttpSession session,Model model,RedirectAttributes flash) {
        var user=nguoiDung(session,model);if(user==null)return "redirect:/login";
        try {KiemTraForm.kiemTra(loiForm);service.luuMau(id,idMau,data,user.getId());flash.addFlashAttribute("success","Đã lưu mẫu giày và tồn kho.");}
        catch(IllegalArgumentException | DataAccessException e) {
            flash.addFlashAttribute("error",e instanceof IllegalArgumentException?e.getMessage():"Không lưu được mẫu giày. Vui lòng thử lại.");
            Map<String,Object> form=new LinkedHashMap<>(data);if(idMau!=null)form.put("id",idMau);
            form.put("trang_thai","1".equals(data.get("trang_thai")));flash.addFlashAttribute("mauForm",form);
        }
        return "redirect:/quan-ly/san-pham/"+id+"#mau-giay";
    }
    @PostMapping("/{id}/mau/{mau}/xoa")
    public String xoaMau(@PathVariable int id,@PathVariable int mau,HttpSession session,Model model,RedirectAttributes flash) {
        var user=nguoiDung(session,model);if(user==null)return "redirect:/login";
        try {service.xoaMau(id,mau,user.getId());flash.addFlashAttribute("success","Đã xóa mẫu giày khỏi danh sách bán.");}
        catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/quan-ly/san-pham/"+id+"#mau-giay";
    }
    @PostMapping("/{id}/mau/them-nhanh")
    public String themNhanhMau(@PathVariable int id, @RequestParam(required = false) List<Integer> sizes,
                              @RequestParam Map<String, String> duLieu, HttpSession session,
                              Model model, RedirectAttributes flash) {
        var user = nguoiDung(session, model);
        if (user == null) return "redirect:/login";
        if (!user.isSuaSanPham()) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        try {
            int soMau = service.themNhanhMau(id, sizes, duLieu, user.getId());
            flash.addFlashAttribute("success", "Đã thêm " + soMau + " mẫu giày.");
        } catch (IllegalArgumentException e) {
            flash.addFlashAttribute("error", e.getMessage());
        } catch (DataAccessException e) {
            flash.addFlashAttribute("error", "Chưa thêm được các mẫu. Vui lòng thử lại.");
        }
        return "redirect:/quan-ly/san-pham/" + id + "#mau-giay";
    }

    @PostMapping("/{id}/anh/them")
    public synchronized String themAnh(@PathVariable int id,@RequestParam int idMau,@RequestParam MultipartFile tepAnh,HttpSession session,Model model,RedirectAttributes flash) {
        if(nguoiDung(session,model)==null)return "redirect:/login";
        flash.addFlashAttribute("mauAnhDangChon",idMau);
        Path tep=null;
        try {
            if(tepAnh.isEmpty() || tepAnh.getSize()>5*1024*1024)throw new IllegalArgumentException("Chọn ảnh JPG hoặc PNG, dung lượng tối đa 5 MB.");
            String tenGoc=tepAnh.getOriginalFilename()==null?"":tepAnh.getOriginalFilename().toLowerCase(Locale.ROOT);
            if(!tenGoc.endsWith(".jpg") && !tenGoc.endsWith(".jpeg") && !tenGoc.endsWith(".png"))
                throw new IllegalArgumentException("Chỉ hỗ trợ ảnh JPG hoặc PNG.");
            java.awt.image.BufferedImage anh;
            try(var luong=tepAnh.getInputStream()) {anh=ImageIO.read(luong);}
            if(anh==null)throw new IllegalArgumentException("Tệp không phải ảnh JPG hoặc PNG hợp lệ.");
            Path thuMuc=Path.of("image").toAbsolutePath();Files.createDirectories(thuMuc);
            Path anhDaCo=timAnhDaCo(thuMuc,anh);
            if(anhDaCo==null) {
                tep=thuMuc.resolve(UUID.randomUUID()+".png");
                ImageIO.write(anh,"png",tep.toFile());
                anhDaCo=tep;
            }
            service.themAnh(id,idMau,"/image/"+anhDaCo.getFileName());
            flash.addFlashAttribute("mauAnhDangChon",idMau);
            flash.addFlashAttribute("success",tep==null?"Đã dùng lại ảnh có sẵn cho tất cả size cùng màu.":"Đã thêm ảnh vào bộ ảnh của màu.");
        } catch(IllegalArgumentException | IOException | DataAccessException e) {
            if(tep!=null)try {Files.deleteIfExists(tep);} catch(IOException boQua) { }
            flash.addFlashAttribute("error",e instanceof IllegalArgumentException?e.getMessage():"Không lưu được ảnh. Vui lòng thử lại.");
        }
        return "redirect:/quan-ly/san-pham/"+id+"#anh-san-pham";
    }
    private Path timAnhDaCo(Path thuMuc,java.awt.image.BufferedImage anh) throws IOException {
        try(var cacTep=Files.list(thuMuc)) {
            for(Path tep:cacTep.toList()) {
                String ten=tep.getFileName().toString().toLowerCase(Locale.ROOT);
                if(!Files.isRegularFile(tep,LinkOption.NOFOLLOW_LINKS) ||
                        !(ten.endsWith(".png") || ten.endsWith(".jpg") || ten.endsWith(".jpeg"))) continue;
                java.awt.image.BufferedImage anhCu;
                try {anhCu=ImageIO.read(tep.toFile());} catch(IOException loiAnhCu) {continue;}
                if(anhCu==null || anhCu.getWidth()!=anh.getWidth() || anhCu.getHeight()!=anh.getHeight()) continue;
                boolean giongNhau=true;
                for(int y=0;y<anh.getHeight();y++) {
                    if(!Arrays.equals(anh.getRGB(0,y,anh.getWidth(),1,null,0,anh.getWidth()),
                            anhCu.getRGB(0,y,anhCu.getWidth(),1,null,0,anhCu.getWidth()))) {
                        giongNhau=false;break;
                    }
                }
                if(giongNhau)return tep;
            }
        }
        return null;
    }
    @PostMapping("/{id}/anh/{anh}/{thaoTac}")
    public String suaAnh(@PathVariable int id,@PathVariable int anh,@PathVariable String thaoTac,@RequestParam(required=false) Integer idMau,HttpSession session,Model model,RedirectAttributes flash) {
        if(nguoiDung(session,model)==null)return "redirect:/login";
        if(idMau!=null)flash.addFlashAttribute("mauAnhDangChon",idMau);
        try {
            if(!thaoTac.equals("xoa") && !thaoTac.equals("dai-dien"))throw new IllegalArgumentException("Thao tác ảnh không hợp lệ.");
            service.suaAnh(id,anh,thaoTac.equals("xoa"));flash.addFlashAttribute("success","Đã cập nhật ảnh sản phẩm.");
        }catch(IllegalArgumentException e) {flash.addFlashAttribute("error",e.getMessage());}
        return "redirect:/quan-ly/san-pham/"+id+"#anh-san-pham";
    }
}
