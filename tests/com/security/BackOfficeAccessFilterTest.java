package com.security;

import com.pojo.Myuser;
import java.lang.reflect.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BackOfficeAccessFilterTest {
    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }

    private int invoke(final String path, String role) throws Exception {
        final int[] status = {0};
        final Myuser user = role == null ? null : new Myuser();
        if (user != null) user.setRole(role);
        final HttpSession session = proxy(HttpSession.class, new InvocationHandler() {
            public Object invoke(Object p, Method m, Object[] a) {
                return "getAttribute".equals(m.getName()) ? user : null;
            }
        });
        HttpServletRequest request = proxy(HttpServletRequest.class, new InvocationHandler() {
            public Object invoke(Object p, Method m, Object[] a) {
                if ("getServletPath".equals(m.getName())) return path;
                if ("getContextPath".equals(m.getName())) return "";
                if ("getSession".equals(m.getName())) return user == null ? null : session;
                return null;
            }
        });
        HttpServletResponse response = proxy(HttpServletResponse.class, new InvocationHandler() {
            public Object invoke(Object p, Method m, Object[] a) {
                if ("sendRedirect".equals(m.getName())) status[0] = 302;
                if ("sendError".equals(m.getName())) status[0] = (Integer) a[0];
                return null;
            }
        });
        new BackOfficeAccessFilter().doFilter(request, response, new FilterChain() {
            public void doFilter(ServletRequest r, ServletResponse s) { status[0] = 200; }
        });
        return status[0];
    }

    @Test public void anonymousLoginAllowedButManagementRedirects() throws Exception {
        assertEquals(200, invoke("/back/login.jsp", null));
        assertEquals(302, invoke("/back/index.jsp", null));
    }

    @Test public void enforcesRoleForUserAdministration() throws Exception {
        assertEquals(403, invoke("/back/showMyuser.do", "普通用户"));
        assertEquals(403, invoke("/back/showMyuser.do", "经纪人"));
        assertEquals(200, invoke("/back/showMyuser.do", "管理员"));
        assertEquals(200, invoke("/back/showmyFangyuan.do", "经纪人"));
    }
}
