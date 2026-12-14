package com.security;

import com.pojo.Myuser;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import jakarta.servlet.*;
import jakarta.servlet.http.*;

/** Server-side guard for the legacy management pages and MVC endpoints. */
public class BackOfficeAccessFilter implements Filter {
    private static final Set<String> ADMIN_ONLY = new HashSet<String>(Arrays.asList(
        "/back/showMyuser.do", "/back/addMyuser.do", "/back/delMyuser.do",
        "/back/toupdateMyuser.do", "/back/updateMyuser.do",
        "/back/myuserList.jsp", "/back/myuserAdd.jsp", "/back/myuserUpdate.jsp",
        "/back/showBaike.do", "/back/addBaike.do", "/back/delBaike.do",
        "/back/toupdateBaike.do", "/back/updateBaike.do",
        "/back/baikeAdd.jsp", "/back/baikeList.jsp", "/back/baikeUpdate.jsp",
        "/back/showHetong.do", "/back/addHetong.do", "/back/delHetong.do",
        "/back/hetongAdd.jsp", "/back/hetongList.jsp",
        "/back/showYuyue.do", "/back/showFangyuan.do", "/back/tongji.jsp",
        "/back/showPinglun.do", "/back/delPinglun.do", "/back/updatePinglun.do",
        "/back/toupdatePinglun.do", "/back/tohuifuPinglun.do", "/back/pinglunList.jsp", "/back/pinglunUpdate.jsp",
        "/back/pinglunHuifu.jsp", "/back/ajaxtongjifangyuanshuliang.do"
    ));

    public void init(FilterConfig config) {}
    public void destroy() {}

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getServletPath();
        if (path == null || !(path.endsWith(".do") || path.endsWith(".jsp"))
                || "/back/login.jsp".equals(path) || "/back/backlogin.do".equals(path)
                || "/back/logout.jsp".equals(path)) {
            chain.doFilter(req, res);
            return;
        }
        HttpSession session = request.getSession(false);
        Myuser user = session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/back/login.jsp");
            return;
        }
        if (!AccountAccess.isBackOfficeRole(user.getRole())
                || (ADMIN_ONLY.contains(path) && !AccountAccess.isAdmin(user))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, res);
    }
}
