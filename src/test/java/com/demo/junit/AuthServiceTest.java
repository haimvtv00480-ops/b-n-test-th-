package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("TC_JU_01: Đăng nhập thành công với tài khoản hợp lệ (không phân biệt hoa/thường username)")
    void testLoginSuccess() {
        User admin = authService.login("  ADMIN  ", "Admin123");
        assertNotNull(admin);
        assertEquals("admin", admin.getUsername());
        assertEquals("ADMIN", admin.getRole());
        assertTrue(admin.isActive());

        User student = authService.login("student", "Student123");
        assertNotNull(student);
        assertEquals("USER", student.getRole());
    }

    @ParameterizedTest(name = "TC_JU_02: Login thất bại với username=\"{0}\", password=\"{1}\"")
    @CsvSource({
            "admin, WrongPass1",
            "admin, admin123",
            "unknownUser, Admin123",
            "'', Admin123",
            "'   ', Admin123",
            "admin, ''"
    })
    @DisplayName("TC_JU_02: Đăng nhập thất bại trả về null khi sai mật khẩu, không tồn tại hoặc rỗng")
    void testLoginFailureReturnsNull(String username, String password) {
        assertNull(authService.login(username, password));
        assertNull(authService.login(null, "Admin123"));
        assertNull(authService.login("admin", null));
    }

    @Test
    @DisplayName("TC_JU_03: Đăng nhập tài khoản bị khóa ném IllegalStateException")
    void testLoginLockedAccountThrowsException() {
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> authService.login("locked", "Locked123")
        );
        assertEquals("Tài khoản đã bị khóa", ex.getMessage());
    }

    @ParameterizedTest(name = "TC_JU_04: Mật khẩu không hợp lệ \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {
            "Ab123",          // 5 ký tự (< 6)
            "Abcdefghijklmnopqrstuvwxyz1234567", // 33 ký tự (> 32)
            "Abc 123",        // chứa khoảng trắng
            "Abcdefgh",       // thiếu chữ số
            "12345678",       // thiếu chữ cái
            "      "          // chỉ khoảng trắng
    })
    @DisplayName("TC_JU_04: Kiểm tra chính sách mật khẩu hợp lệ và không hợp lệ (biên 6-32 ký tự)")
    void testPasswordPolicyValidation(String invalidPassword) {
        assertFalse(authService.isValidPassword(invalidPassword));

        // Biên hợp lệ: 6 ký tự và 32 ký tự
        assertTrue(authService.isValidPassword("Abc123"));
        assertTrue(authService.isValidPassword("A".repeat(31) + "1"));
        assertTrue(authService.isValidPassword("Pass@123"));
    }

    @Test
    @DisplayName("TC_JU_05: Đăng ký tài khoản mới thành công và kiểm tra lỗi đầu vào")
    void testRegisterSuccessAndValidationErrors() {
        User created = authService.register("  new_user01 ", "NewUser01@example.com", "Pass123", "Pass123");
        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());

        // Trùng username (không phân biệt hoa/thường)
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("NEW_USER01", "other@example.com", "Pass123", "Pass123"));

        // Trùng email (không phân biệt hoa/thường)
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("user02", "newuser01@example.com", "Pass123", "Pass123"));

        // Username sai định dạng (< 3 ký tự hoặc ký tự đặc biệt)
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ab", "u2@example.com", "Pass123", "Pass123"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("user-02", "u2@example.com", "Pass123", "Pass123"));

        // Email sai định dạng
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("user03", "invalid-email", "Pass123", "Pass123"));

        // Confirm password không khớp hoặc null
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("user04", "u4@example.com", "Pass123", "Pass124"));
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("user05", "u5@example.com", "Pass123", null));
    }
}
