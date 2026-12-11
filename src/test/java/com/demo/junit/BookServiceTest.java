package com.demo.junit;

import com.demo.model.Book;
import com.demo.repository.DataStore;
import com.demo.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BookService Unit Tests")
class BookServiceTest {

    private BookService bookService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        bookService = new BookService();
    }

    @Test
    @DisplayName("TC_JU_06: Tạo sách mới thành công và chuẩn hóa mã sách in hoa")
    void testCreateBookSuccess() {
        Book created = bookService.create("  bk-099 ", "  Domain-Driven Design  ", 25000.0, 0, "  Architecture ");
        assertNotNull(created);
        assertTrue(created.getId() > 5);
        assertEquals("BK-099", created.getCode());
        assertEquals("Domain-Driven Design", created.getTitle());
        assertEquals(25000.0, created.getPrice());
        assertEquals(0, created.getCopies());
        assertEquals("Architecture", created.getCategory());

        Book found = bookService.findById(created.getId());
        assertNotNull(found);
        assertEquals("BK-099", found.getCode());
    }

    @Test
    @DisplayName("TC_JU_07: Tạo sách thất bại khi vi phạm giá trị biên hoặc trùng mã")
    void testCreateBookValidationFailures() {
        assertAll(
                // Mã trùng (không phân biệt hoa/thường)
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("bk-001", "Clean Code 2", 15000, 5, "Software")),
                // Mã < 3 hoặc > 15 ký tự hoặc ký tự không hợp lệ
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK", "Valid Title", 15000, 5, "Software")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-1234567890123", "Valid Title", 15000, 5, "Software")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK_010", "Valid Title", 15000, 5, "Software")),
                // Title < 2 hoặc > 100 ký tự
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-010", "A", 15000, 5, "Software")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-011", "T".repeat(101), 15000, 5, "Software")),
                // Price <= 0 hoặc > 1_000_000
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-012", "Valid Title", 0, 5, "Software")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-013", "Valid Title", 1_000_001, 5, "Software")),
                // Copies < 0 hoặc > 1_000
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-014", "Valid Title", 15000, -1, "Software")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-015", "Valid Title", 15000, 1001, "Software")),
                // Category < 2 hoặc > 50 ký tự
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-016", "Valid Title", 15000, 5, "A")),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> bookService.create("BK-017", "Valid Title", 15000, 5, "C".repeat(51)))
        );

        // Biên hợp lệ tối đa
        Book maxBook = bookService.create("BK-999", "T".repeat(100), 1_000_000.0, 1000, "C".repeat(50));
        assertNotNull(maxBook);
    }

    @Test
    @DisplayName("TC_JU_08: Cập nhật và xóa sách theo ID (bao gồm lỗi ID không tồn tại)")
    void testUpdateAndDeleteBook() {
        Book updated = bookService.update(1, "bk-001", "Clean Code 2nd Ed", 20000.0, 12, "Software Engineering");
        assertEquals(1, updated.getId());
        assertEquals("BK-001", updated.getCode());
        assertEquals("Clean Code 2nd Ed", updated.getTitle());

        // Không cho phép đổi code trùng sách khác
        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(1, "BK-002", "Clean Code 2nd Ed", 20000.0, 12, "Software"));

        // ID không tồn tại
        assertThrows(IllegalArgumentException.class,
                () -> bookService.update(999, "BK-999", "Ghost Book", 10000.0, 1, "Fiction"));

        // Xóa thành công sách biên copies = 0 (BK-004, id=4)
        bookService.delete(4);
        assertNull(bookService.findById(4));
        assertThrows(IllegalArgumentException.class, () -> bookService.delete(4));
    }

    @Test
    @DisplayName("TC_JU_09: Tìm kiếm sách với từ khóa rỗng và không phân biệt hoa/thường")
    void testSearchBooks() {
        assertEquals(5, bookService.search(null).size());
        assertEquals(5, bookService.search("   ").size());

        List<Book> byCode = bookService.search("bk-002");
        assertEquals(1, byCode.size());
        assertEquals("Effective Java", byCode.get(0).getTitle());

        List<Book> byTitle = bookService.search("CLEAN");
        assertEquals(1, byTitle.size());
        assertEquals("BK-001", byTitle.get(0).getCode());

        List<Book> byCategory = bookService.search("software engineering");
        assertEquals(2, byCategory.size());
    }
}
