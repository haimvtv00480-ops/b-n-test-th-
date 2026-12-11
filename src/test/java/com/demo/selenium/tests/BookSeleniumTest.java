package com.demo.selenium.tests;

import com.demo.selenium.pages.BooksPage;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.utils.BaseSeleniumTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Selenium E2E - Books CRUD & Search Flow")
class BookSeleniumTest extends BaseSeleniumTest {

    private BooksPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver).open(baseUrl);
        loginPage.login("admin", "Admin123");
        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isLoaded());
        return booksPage;
    }

    @Test
    @DisplayName("TC_SE_05: Chưa đăng nhập truy cập /books bị redirect /login; đăng nhập xong tìm kiếm sách")
    void testAuthGuardAndSearchBooks() {
        driver.get(baseUrl + "/books");
        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.isAtLoginPage(), "Chưa đăng nhập phải bị chuyển hướng về /login");

        loginPage.login("admin", "Admin123");
        BooksPage booksPage = new BooksPage(driver);
        assertTrue(booksPage.isLoaded());

        booksPage.search("Clean");
        assertTrue(booksPage.hasBookCode("BK-001"), "Phải tìm thấy BK-001 (Clean Code)");
        assertFalse(booksPage.hasBookCode("BK-002"), "Không được hiển thị BK-002 khi lọc 'Clean'");
    }

    @Test
    @DisplayName("TC_SE_06: Thêm sách mới thành công trên giao diện với mã sách động")
    void testCreateBookSuccess() {
        BooksPage booksPage = loginAsAdmin();
        String code = uniqueBookCode();

        booksPage.saveBook(code, "Test Driven Development", "21000", "7", "Testing");

        assertTrue(booksPage.isSuccessDisplayed(), "Phải hiển thị #success-msg");
        assertTrue(booksPage.hasBookCode(code), "Bảng sách phải có dòng chứa mã sách mới " + code);
    }

    @Test
    @DisplayName("TC_SE_07: Cập nhật sách trên giao diện qua nút Sửa (#btn-edit-{id}) theo BR-BOOK-04")
    void testUpdateBookViaEditButton() {
        BooksPage booksPage = loginAsAdmin();
        String code = uniqueBookCode();

        booksPage.saveBook(code, "Original Selenium Title", "19000", "5", "Testing");
        assertTrue(booksPage.hasBookCode(code));

        String bookId = booksPage.getBookIdByCode(code);
        booksPage.clickEditById(bookId);

        String updatedTitle = "Updated Selenium Title";
        booksPage.updateTitleAndSave(updatedTitle);

        assertTrue(booksPage.isSuccessDisplayed(),
                "Phải hiển thị #success-msg khi cập nhật sách (lỗi hiện tại: " + booksPage.getErrorMessage() + ")");
        assertTrue(booksPage.getBookTitleByCode(code).contains(updatedTitle),
                "Tên sách trên bảng phải được cập nhật thành " + updatedTitle);
    }

    @Test
    @DisplayName("TC_SE_08: Xóa sách trên giao diện qua nút Xóa (#btn-delete-{id})")
    void testDeleteBookViaDeleteButton() {
        BooksPage booksPage = loginAsAdmin();
        String code = uniqueBookCode();

        booksPage.saveBook(code, "Book To Delete", "15000", "3", "Testing");
        assertTrue(booksPage.hasBookCode(code));

        String bookId = booksPage.getBookIdByCode(code);
        booksPage.clickDeleteById(bookId);

        assertTrue(booksPage.isSuccessDisplayed(), "Phải hiển thị #success-msg sau khi xóa");
        assertFalse(booksPage.hasBookCode(code), "Dòng sách vừa xóa phải biến mất khỏi #book-table");
    }
}
