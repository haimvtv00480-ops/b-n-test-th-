package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG extends BaseServletTestNG {

    private AuthService authService;
    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = Mockito.mock(AuthService.class);
        servlet = new LoginServlet(authService);
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        session = Mockito.mock(HttpSession.class);
        dispatcher = Mockito.mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_01: LoginServlet.doGet khi chưa đăng nhập forward về login.jsp")
    public void testDoGetWithoutSessionForwardsToLogin() throws Exception {
        when(request.getSession(false)).thenReturn(null);

        servlet.doGet(request, response);

        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_NG_02: LoginServlet.doGet khi đã đăng nhập redirect sang /books")
    public void testDoGetWithActiveSessionRedirectsToBooks() throws Exception {
        User user = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(user);

        servlet.doGet(request, response);

        verify(response).sendRedirect("/books");
        verify(dispatcher, never()).forward(request, response);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_03: LoginServlet.doPost xử lý thành công (redirect /books) và thất bại (forward login.jsp)")
    public void testDoPostLoginSuccessAndFailure() throws Exception {
        // Trường hợp thành công
        User user = new User(1, "admin", "admin@library.local", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(request.getSession(true)).thenReturn(session);
        when(authService.login("admin", "Admin123")).thenReturn(user);

        servlet.doPost(request, response);

        verify(session).setAttribute("currentUser", user);
        verify(response).sendRedirect("/books");

        // Trường hợp tài khoản bị khóa
        reset(request, response, dispatcher, authService);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("error"), eq("Tài khoản đã bị khóa"));
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }
}
