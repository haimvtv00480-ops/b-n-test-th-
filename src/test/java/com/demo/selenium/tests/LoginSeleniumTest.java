package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Login & Logout Flow")
class LoginSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với admin và đăng xuất quay về /login")
    void testLoginSuccessAndLogout() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");

        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isLoaded(), "Phải chuyển hướng sang /books");
        assertTrue(booksPage.getWelcomeText().contains("admin"));

        LoginPage afterLogout = booksPage.logout();
        assertTrue(afterLogout.isAtLoginPage(), "Sau khi đăng xuất phải quay về /login");
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập với tài khoản bị khóa hiển thị thông báo lỗi")
    void testLoginLockedAccountShowsError() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("locked", "Locked123");

        assertTrue(loginPage.isAtLoginPage(), "Phải ở lại trang /login");
        assertTrue(loginPage.isErrorDisplayed(), "Phải hiển thị #error-msg");
        assertTrue(loginPage.getErrorMessage().contains("Tài khoản đã bị khóa"));
    }
}
