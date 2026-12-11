package com.demo.testng;

import com.demo.model.Book;
import com.demo.model.User;
import com.demo.service.BookService;
import com.demo.servlet.BookServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class BookServletTestNG extends BaseServletTestNG {

    private BookService bookService;
    private BookServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private User activeUser;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        bookService = Mockito.mock(BookService.class);
        servlet = new BookServlet(bookService);
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        session = Mockito.mock(HttpSession.class);
        dispatcher = Mockito.mock(RequestDispatcher.class);
        activeUser = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_07: BookServlet.doGet khi chưa đăng nhập phải redirect /login")
    public void testDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(bookService);
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_08: BookServlet.doGet khi đã đăng nhập tìm kiếm theo keyword và forward books.jsp")
    public void testDoGetAuthenticatedSearchesBooks() throws Exception {
        List<Book> found = List.of(new Book(1, "BK-001", "Clean Code", 15000, 10, "Software Engineering"));
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(activeUser);
        when(request.getParameter("keyword")).thenReturn("Clean");
        when(bookService.search("Clean")).thenReturn(found);

        servlet.doGet(request, response);

        verify(bookService).search("Clean");
        verify(request).setAttribute("books", found);
        verify(request).setAttribute("keyword", "Clean");
        verify(request).getRequestDispatcher("/WEB-INF/views/books.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_09: BookServlet.doPost khi chưa đăng nhập phải redirect /login và không thay đổi dữ liệu (BR-BOOK-01)")
    public void testDoPostUnauthenticatedMustRedirectToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login");
        verifyNoInteractions(bookService);
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_10: BookServlet.doPost khi đã đăng nhập thực hiện tạo, cập nhật và xóa sách")
    public void testDoPostAuthenticatedCreateUpdateDelete() throws Exception {
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(activeUser);
        when(bookService.findAll()).thenReturn(List.of());

        // 1. Create
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("");
        when(request.getParameter("code")).thenReturn("BK-100");
        when(request.getParameter("title")).thenReturn("Clean Architecture");
        when(request.getParameter("price")).thenReturn("25000");
        when(request.getParameter("copies")).thenReturn("4");
        when(request.getParameter("category")).thenReturn("Architecture");

        servlet.doPost(request, response);
        verify(bookService).create("BK-100", "Clean Architecture", 25000.0, 4, "Architecture");
        verify(request).setAttribute(eq("success"), anyString());
        verify(dispatcher).forward(request, response);

        // 2. Update
        reset(request, response, dispatcher, bookService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("action")).thenReturn("save");
        when(request.getParameter("id")).thenReturn("1");
        when(request.getParameter("code")).thenReturn("BK-001");
        when(request.getParameter("title")).thenReturn("Clean Code 2");
        when(request.getParameter("price")).thenReturn("18000");
        when(request.getParameter("copies")).thenReturn("9");
        when(request.getParameter("category")).thenReturn("Software");
        when(bookService.findAll()).thenReturn(List.of());

        servlet.doPost(request, response);
        verify(bookService).update(1, "BK-001", "Clean Code 2", 18000.0, 9, "Software");
        verify(request).setAttribute(eq("success"), anyString());

        // 3. Delete
        reset(request, response, dispatcher, bookService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("action")).thenReturn("delete");
        when(request.getParameter("id")).thenReturn("1");
        when(bookService.findAll()).thenReturn(List.of());

        servlet.doPost(request, response);
        verify(bookService).delete(1);
        verify(request).setAttribute(eq("success"), anyString());
    }
}
