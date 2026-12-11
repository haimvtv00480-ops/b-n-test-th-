package com.demo.testng;

import com.demo.service.AuthService;
import com.demo.servlet.LogoutServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class LogoutServletTestNG extends BaseServletTestNG {

    private LogoutServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        servlet = new LogoutServlet(Mockito.mock(AuthService.class));
        request = Mockito.mock(HttpServletRequest.class);
        response = Mockito.mock(HttpServletResponse.class);
        session = Mockito.mock(HttpSession.class);
        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_NG_06: LogoutServlet hủy session hiện tại và redirect về /login")
    public void testDoGetAndDoPostInvalidateSessionAndRedirect() throws Exception {
        when(request.getSession(false)).thenReturn(session);

        servlet.doGet(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect("/login");

        // Khi gọi doPost với session == null vẫn redirect /login an toàn
        reset(request, response);
        when(request.getContextPath()).thenReturn("");
        when(request.getSession(false)).thenReturn(null);

        servlet.doPost(request, response);

        verify(response).sendRedirect("/login");
    }
}
