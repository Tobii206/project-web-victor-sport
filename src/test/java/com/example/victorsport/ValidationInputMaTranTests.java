package com.example.victorsport;

import com.example.victorsport.Service.KiemTraUuDai;
import com.example.victorsport.Service.QuanLyKhachHangService;
import com.example.victorsport.Service.QuanLyNhanVienService;
import com.example.victorsport.Service.QuanLySanPhamService;
import com.example.victorsport.Service.SanPhamOnlineService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

/** Boundary and malformed-input matrix for business validation; every invalid case must stop before persistence. */
class ValidationInputMaTranTests {
    private static Map<String, String> khach(String taiKhoan) {
        return new HashMap<>(Map.of(
                "ten_khach_hang", "Khách kiểm thử",
                "ten_tai_khoan", taiKhoan,
                "mat_khau", "matkhau123",
                "trang_thai", "1"));
    }

    private static Map<String, String> nhanVien() {
        return new HashMap<>(Map.of(
                "ten_nhan_vien", "Nhân viên kiểm thử",
                "email", "nhanvien@gmail.com",
                "mat_khau", "matkhau123",
                "id_quyen_han", "1",
                "trang_thai", "1"));
    }

    static Stream<String> tenTaiKhoanKhachSai() {
        return Stream.of(
                "abc def", "tai khoan", "tài_khoản", "nguyen-văn", "user/name", "user\\name",
                "user#1", "user!1", "user?1", "user:1", "user;1", "user,1", "user=1", "user+1",
                "user[1]", "user(1)", "user{1}", "user*1", "user&1", "user|1");
    }

    @ParameterizedTest(name = "Tài khoản khách không hợp lệ #{index}: {0}")
    @MethodSource("tenTaiKhoanKhachSai")
    void tuChoiTaiKhoanKhachCoKyTuKhongHoTro(String taiKhoan) {
        var jdbc = mock(JdbcTemplate.class);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, khach(taiKhoan), 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> emailKhachSai() {
        return Stream.of(
                "khach@yahoo.com", "khach@outlook.com", "khach@hotmail.com", "khach@gmail", "@gmail.com",
                "khach@gmail.com.", "khach..01@gmail.com", ".khach@gmail.com", "khach.@gmail.com",
                "khach+@gmail.com", "khach name@gmail.com", "khach@gmail.com.vn", "khach@sub.gmail.com",
                "khach@gmail.con", "khách@gmail.com");
    }

    @ParameterizedTest(name = "Email khách không hợp lệ #{index}: {0}")
    @MethodSource("emailKhachSai")
    void tuChoiEmailKhachSaiDinhDang(String email) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("email", email);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> sdtKhachSai() {
        return Stream.of(
                "1234567890", "012345678", "01234567890", "01234abcde", "+84123456789",
                "01234567a9", "012345678_", "01 23456789", "00a2345678", "1123456789",
                "9999999999", "abcdefghij", "012345678-", "012345678", "0-12345678");
    }

    @ParameterizedTest(name = "Số điện thoại khách không hợp lệ #{index}: {0}")
    @MethodSource("sdtKhachSai")
    void tuChoiSoDienThoaiKhachSaiDinhDang(String sdt) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("so_dien_thoai", sdt);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> matKhauKhachSai() {
        return Stream.of("", " ", "12345", "abcde", "      ", "a".repeat(73), "é".repeat(37),
                "🔒".repeat(19), "ab\n ", "1234\t");
    }

    @ParameterizedTest(name = "Mật khẩu khách không hợp lệ #{index}")
    @MethodSource("matKhauKhachSai")
    void tuChoiMatKhauKhachQuaNganTrongHoacVuot72Byte(String matKhau) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("mat_khau", matKhau);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> ngaySinhKhachSai() {
        return Stream.of("01/01/2000", "2020/01/01", "2020-13-01", "2020-02-30", "not-a-date",
                LocalDate.now().plusDays(1).toString(), LocalDate.now().plusDays(2).toString(),
                LocalDate.now().plusDays(7).toString(), LocalDate.now().plusMonths(1).toString(),
                LocalDate.now().plusYears(1).toString());
    }

    @ParameterizedTest(name = "Ngày sinh khách không hợp lệ #{index}: {0}")
    @MethodSource("ngaySinhKhachSai")
    void tuChoiNgaySinhKhachSaiHoacTrongTuongLai(String ngaySinh) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("ngay_sinh", ngaySinh);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<Arguments> gioiTinhVaTrangThaiKhachSai() {
        return Stream.of(
                Arguments.of("gioi_tinh", "-1"), Arguments.of("gioi_tinh", "2"),
                Arguments.of("gioi_tinh", "nam"), Arguments.of("gioi_tinh", "false"),
                Arguments.of("gioi_tinh", "Nữ "), Arguments.of("trang_thai", "-1"),
                Arguments.of("trang_thai", "2"), Arguments.of("trang_thai", "active"),
                Arguments.of("trang_thai", ""), Arguments.of("trang_thai", "01"));
    }

    @ParameterizedTest(name = "Khách có {0}={1} phải bị từ chối")
    @MethodSource("gioiTinhVaTrangThaiKhachSai")
    void tuChoiGioiTinhVaTrangThaiKhachNgoaiTapGiaTri(String field, String value) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put(field, value);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> sdtNhanVienSai() {
        return Stream.of(
                "1234567890", "012345678", "01234567890", "01234abcde", "+84123456789",
                "01234567a9", "012345678_", "01 23456789", "00a2345678", "1123456789",
                "9999999999", "abcdefghij", "012345678-", "012345678", "0-12345678");
    }

    @ParameterizedTest(name = "Số điện thoại nhân viên không hợp lệ #{index}: {0}")
    @MethodSource("sdtNhanVienSai")
    void tuChoiSoDienThoaiNhanVienSaiDinhDang(String sdt) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("so_dien_thoai", sdt);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> emailNhanVienSai() {
        return Stream.of(
                "nhanvien@yahoo.com", "nv@outlook.com", "nv@hotmail.com", "nv@gmail", "@gmail.com",
                "nv@gmail.com.", "nv..01@gmail.com", ".nv@gmail.com", "nv.@gmail.com", "nv+@gmail.com",
                "nv ten@gmail.com", "nv@gmail.com.vn", "nv@sub.gmail.com", "nv@gmail.con", "nhânviên@gmail.com",
                "nv_@gmail.com", "nv.-x@gmail.com", "nv--x@gmail.com", "nv..x@gmail.com", "nv@gmail..com");
    }

    @ParameterizedTest(name = "Email nhân viên không hợp lệ #{index}: {0}")
    @MethodSource("emailNhanVienSai")
    void tuChoiEmailNhanVienKhongTheoDinhDangGmail(String email) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("email", email);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> matKhauNhanVienSai() {
        return Stream.of("", " ", "12345", "abcde", "      ", "a".repeat(73), "é".repeat(37), "🔒".repeat(19));
    }

    @ParameterizedTest(name = "Mật khẩu nhân viên không hợp lệ #{index}")
    @MethodSource("matKhauNhanVienSai")
    void tuChoiMatKhauNhanVienQuaNganTrongHoacQua72Byte(String matKhau) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("mat_khau", matKhau);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> ngaySinhNhanVienSai() {
        return Stream.of("01/01/2000", "2020/01/01", "2020-13-01", "2020-02-30",
                LocalDate.now().plusDays(1).toString(), LocalDate.now().plusDays(2).toString(),
                LocalDate.now().plusMonths(1).toString(), LocalDate.now().plusYears(1).toString());
    }

    @ParameterizedTest(name = "Ngày sinh nhân viên không hợp lệ #{index}: {0}")
    @MethodSource("ngaySinhNhanVienSai")
    void tuChoiNgaySinhNhanVienSaiHoacTuongLai(String ngaySinh) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("ngay_sinh", ngaySinh);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<Arguments> quyenNhanVienSai() {
        return Stream.of("", "0", "-1", "abc", "1.0", "999999999999999999999", " ", "1abc", "0.5", "null")
                .map(value -> Arguments.of("id_quyen_han", value));
    }

    @ParameterizedTest(name = "Giá trị quyền nhân viên {1} phải bị từ chối")
    @MethodSource("quyenNhanVienSai")
    void tuChoiMaQuyenNhanVienKhongPhaiSoNguyenDuong(String field, String value) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put(field, value);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> trangThaiNhanVienSai() {
        return Stream.of("", "-1", "2", "3", "active", "true", "01", "0.0", "  ", "yes");
    }

    @ParameterizedTest(name = "Trạng thái nhân viên không hợp lệ #{index}: {0}")
    @MethodSource("trangThaiNhanVienSai")
    void tuChoiTrangThaiNhanVienNgoaiTapGiaTri(String status) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("trang_thai", status);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> tenNhanVienSai() {
        return Stream.of("", " ", "\t", "\n", "a".repeat(101), "b".repeat(102), "c".repeat(103),
                "d".repeat(104), "e".repeat(105));
    }

    @ParameterizedTest(name = "Tên nhân viên không hợp lệ #{index}")
    @MethodSource("tenNhanVienSai")
    void tuChoiTenNhanVienTrongHoacVuot100KyTu(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("ten_nhan_vien", name);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> tenKhachSai() {
        return Stream.of("", " ", "\t", "\n", "x".repeat(101), "x".repeat(102), "x".repeat(103),
                "x".repeat(104), "x".repeat(105), "x".repeat(110));
    }

    @ParameterizedTest(name = "Tên khách không hợp lệ #{index}")
    @MethodSource("tenKhachSai")
    void tuChoiTenKhachTrongHoacVuot100KyTu(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("ten_khach_hang", name);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> taiKhoanNhanVienEmailGmailSai() {
        return Stream.of("aa@outlook.com", "aa@yahoo.com", "aa@gmail", "aa@sub.gmail.com",
                "aa..bb@gmail.com", "aa.@gmail.com", "aa+@gmail.com", "aa@gmail.con", "aa gmail@gmail.com", "@gmail.com");
    }

    @ParameterizedTest(name = "Email nhân viên sai #{index}: {0}")
    @MethodSource("taiKhoanNhanVienEmailGmailSai")
    void emailNhanVienChiChapNhanMauHopLe(String value) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("email", value);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<Arguments> gioiTinhKhachSaiThem() {
        return Stream.of("2", "-1", "nam", "false", "Nữ ").map(v -> Arguments.of(v));
    }

    @ParameterizedTest(name = "Giới tính khách sai #{index}")
    @MethodSource("gioiTinhKhachSaiThem")
    void gioiTinhKhachChiNhan0Hoac1(String value) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("gioi_tinh", value);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> trangThaiKhachSaiThem() {
        return Stream.of("2", "-1", "active", "true", "01", "", " ", "yes", "0.0", "3");
    }

    @ParameterizedTest(name = "Trạng thái khách sai #{index}: {0}")
    @MethodSource("trangThaiKhachSaiThem")
    void trangThaiKhachChiNhan0Hoac1(String value) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("trang_thai", value);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> taiKhoanKhachGmailSai() {
        return Stream.of("a@outlook.com", "a@yahoo.com", "a@hotmail.com", "a@gmail", "@gmail.com",
                "a..b@gmail.com", "a.@gmail.com", "a@gmail.com.", "a gmail@gmail.com", "a@gmail.con");
    }

    @ParameterizedTest(name = "Tài khoản dạng email sai #{index}")
    @MethodSource("taiKhoanKhachGmailSai")
    void taiKhoanKhachCoAtPhaiLaGmailDungDinhDang(String value) {
        var jdbc = mock(JdbcTemplate.class);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, khach(value), 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> emailQua100KyTu() {
        return Stream.of("a".repeat(92) + "@gmail.com", "b".repeat(93) + "@gmail.com", "c".repeat(94) + "@gmail.com",
                "d".repeat(95) + "@gmail.com", "e".repeat(96) + "@gmail.com", "f".repeat(97) + "@gmail.com",
                "g".repeat(98) + "@gmail.com", "h".repeat(99) + "@gmail.com", "i".repeat(100) + "@gmail.com", "j".repeat(101) + "@gmail.com");
    }

    @ParameterizedTest(name = "Email nhân viên vượt độ dài #{index}")
    @MethodSource("emailQua100KyTu")
    void tuChoiEmailNhanVienDaiHon100KyTu(String email) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("email", email);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> moTaNhanVienQua255KyTu() {
        return Stream.of("x".repeat(256), "x".repeat(257), "x".repeat(258), "x".repeat(259), "x".repeat(260),
                "x".repeat(270), "x".repeat(280), "x".repeat(300), "x".repeat(512), "x".repeat(1024));
    }

    @ParameterizedTest(name = "Ghi chú nhân viên vượt giới hạn #{index}")
    @MethodSource("moTaNhanVienQua255KyTu")
    void tuChoiGhiChuNhanVienQua255KyTu(String note) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("ghi_chu", note);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> emailKhachQua100KyTu() {
        return emailQua100KyTu();
    }

    @ParameterizedTest(name = "Email khách vượt độ dài #{index}")
    @MethodSource("emailKhachQua100KyTu")
    void tuChoiEmailKhachDaiHon100KyTu(String email) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("email", email);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> diaChiKhachQua255KyTu() {
        return Stream.of("x".repeat(256), "x".repeat(257), "x".repeat(258), "x".repeat(259), "x".repeat(260),
                "x".repeat(270), "x".repeat(280), "x".repeat(300), "x".repeat(512), "x".repeat(1024));
    }

    @ParameterizedTest(name = "Địa chỉ khách vượt giới hạn #{index}")
    @MethodSource("diaChiKhachQua255KyTu")
    void tuChoiDiaChiKhachQua255KyTu(String address) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("dia_chi_cu_the", address);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> hoTenNhanVienQua100KyTu() {
        return Stream.of("x".repeat(101), "x".repeat(102), "x".repeat(103), "x".repeat(104), "x".repeat(105),
                "x".repeat(110), "x".repeat(120), "x".repeat(150), "x".repeat(200), "x".repeat(255));
    }

    @ParameterizedTest(name = "Họ tên nhân viên vượt giới hạn #{index}")
    @MethodSource("hoTenNhanVienQua100KyTu")
    void tuChoiHoTenNhanVienQua100KyTu(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("ten_nhan_vien", name);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> ghiChuNhanVienKyTuTrang() {
        return Stream.of("\t", "\n", "\r", " \t ", "\n\t\r", "\t\t", "\n\n", "\r\r", " \n ", " \r ");
    }

    @ParameterizedTest(name = "Họ tên nhân viên toàn ký tự trắng #{index}")
    @MethodSource("ghiChuNhanVienKyTuTrang")
    void tuChoiHoTenNhanVienChiCoKyTuTrang(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = nhanVien();
        data.put("ten_nhan_vien", name);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyNhanVienService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> tenTaiKhoanKhachQua50KyTu() {
        return Stream.of("a".repeat(51), "a".repeat(52), "a".repeat(53), "a".repeat(54), "a".repeat(55),
                "a".repeat(60), "a".repeat(75), "a".repeat(100), "a".repeat(150), "a".repeat(255));
    }

    @ParameterizedTest(name = "Tên tài khoản khách vượt giới hạn #{index}")
    @MethodSource("tenTaiKhoanKhachQua50KyTu")
    void tuChoiTenTaiKhoanKhachQua50KyTu(String account) {
        var jdbc = mock(JdbcTemplate.class);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, khach(account), 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> tenKhachKyTuTrang() {
        return Stream.of("\t", "\n", "\r", " \t ", "\n\t\r", "\t\t", "\n\n", "\r\r", " \n ", " \r ");
    }

    @ParameterizedTest(name = "Họ tên khách toàn ký tự trắng #{index}")
    @MethodSource("tenKhachKyTuTrang")
    void tuChoiHoTenKhachChiCoKyTuTrang(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = khach("khach01");
        data.put("ten_khach_hang", name);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLyKhachHangService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> tenSanPhamKhongHopLe() {
        return Stream.of("", " ", "\t", "\n", "x".repeat(256), "x".repeat(257), "x".repeat(300),
                "x".repeat(500), "x".repeat(1000), "x".repeat(2000), "x".repeat(5000));
    }

    @ParameterizedTest(name = "Tên sản phẩm rỗng hoặc vượt 255 ký tự #{index}")
    @MethodSource("tenSanPhamKhongHopLe")
    void tuChoiTenSanPhamRongHoacQuaDai(String name) {
        var jdbc = mock(JdbcTemplate.class);
        var data = new HashMap<String, String>();
        data.put("ten_san_pham", name);
        data.put("gia_ban", "100000");
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLySanPhamService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<String> giaSanPhamKhongHopLe() {
        return Stream.of("", " ", "-1", "-0.01", "1.001", "1.999", "abc", "NaN",
                "10000000000000000", "9999999999999999.999");
    }

    @ParameterizedTest(name = "Giá sản phẩm không hợp lệ #{index}: {0}")
    @MethodSource("giaSanPhamKhongHopLe")
    void tuChoiGiaSanPhamAmSaiDinhDangHoacQuaGioiHan(String price) {
        var jdbc = mock(JdbcTemplate.class);
        var data = new HashMap<String, String>();
        data.put("ten_san_pham", "Giày kiểm thử");
        data.put("gia_ban", price);
        assertThrows(IllegalArgumentException.class,
                () -> new QuanLySanPhamService(jdbc).luu(null, data, 7));
        verifyNoInteractions(jdbc);
    }

    static Stream<Integer> soLuongGioHangKhongHopLe() {
        return Stream.of(0, -1, -2, -10, -100, 5, 6, 10, 100, Integer.MAX_VALUE);
    }

    @ParameterizedTest(name = "Giỏ hàng từ chối số lượng {0} khi tồn kho là 4")
    @MethodSource("soLuongGioHangKhongHopLe")
    void tuChoiMoiBienTheSoLuongKhongHopLe(Integer quantity) {
        var service = new SanPhamOnlineService(mock(JdbcTemplate.class));
        var variant = Map.<String, Object>of("so_luong", 4);
        assertThrows(IllegalArgumentException.class, () -> service.kiemTraSoLuong(variant, quantity));
    }
}
