package com.demo.testng;

public abstract class BaseServletTestNG {
    static {
        // Cho phép Mockito/ByteBuddy hoạt động ổn định trên các phiên bản JDK mới (ví dụ JDK 25)
        System.setProperty("net.bytebuddy.experimental", "true");
    }
}
