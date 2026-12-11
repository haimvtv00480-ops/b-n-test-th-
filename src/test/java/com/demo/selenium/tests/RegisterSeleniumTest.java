package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Register Flow")
class RegisterSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công và đăng nhập lại được")
    void testRegisterSuccessAndLogin() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.isSuccessDisplayed(), "Phải hiển thị thông báo đăng ký thành công");
        assertTrue(loginPage.getSuccessMessage().contains("Đăng ký thành công"));

        loginPage.login(username, "Pass123");
        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isLoaded(), "Phải chuyển sang trang /books sau khi đăng nhập");
        assertTrue(booksPage.getWelcomeText().contains(username));
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi xác nhận mật khẩu không khớp (giữ lại username/email)")
    void testRegisterPasswordMismatchShowsError() {
        String username = uniqueUsername();
        String email = username + "@library.local";

        RegisterPage registerPage = new RegisterPage(driver).open(baseUrl);
        registerPage.register(username, email, "Pass123", "WrongPass1");

        assertTrue(registerPage.isAtRegisterPage(), "Phải ở lại trang đăng ký khi lỗi");
        assertTrue(registerPage.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(registerPage.getErrorMessage().contains("Xác nhận mật khẩu không khớp"));
        assertEquals(username, registerPage.getUsernameValue());
        assertEquals(email, registerPage.getEmailValue());
    }
}
