package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG extends BaseServletTestNG {

    private AuthService authService;
    private RegisterServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        authService = Mockito.mock(AuthService.class);
        servlet = new RegisterServlet(authService);
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        dispatcher = Mockito.mock(RequestDispatcher.class);

        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_04: RegisterServlet.doPost thành công gán success và forward về login.jsp")
    public void testDoPostRegisterSuccess() throws Exception {
        when(request.getParameter("username")).thenReturn("student02");
        when(request.getParameter("email")).thenReturn("student02@library.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("student02", "student02@library.local", "Pass123", "Pass123"))
                .thenReturn(new User(4, "student02", "student02@library.local", "Pass123", "USER", true));

        servlet.doPost(request, response);

        verify(request).setAttribute(eq("success"), anyString());
        verify(request).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"},
            description = "TC_NG_05: RegisterServlet.doPost thất bại gán error, giữ username/email và forward register.jsp")
    public void testDoPostRegisterValidationError() throws Exception {
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("email")).thenReturn("new@library.local");
        when(request.getParameter("password")).thenReturn("Pass123");
        when(request.getParameter("confirmPassword")).thenReturn("Pass123");
        when(authService.register("admin", "new@library.local", "Pass123", "Pass123"))
                .thenThrow(new IllegalArgumentException("Tên đăng nhập đã tồn tại"));

        servlet.doPost(request, response);

        verify(request).setAttribute("error", "Tên đăng nhập đã tồn tại");
        verify(request).setAttribute("username", "admin");
        verify(request).setAttribute("email", "new@library.local");
        verify(request).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(request, response);
    }
}
