package com.controller;

import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.service.AccountService;
import com.service.FileStorage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;

/** Legacy page and AJAX adapter for the account application service. */
@Controller
public class MyUserController {
    private final AccountService accounts;
    private final FileStorage storage;

    public MyUserController(AccountService accounts, FileStorage storage) {
        this.accounts = accounts;
        this.storage = storage;
    }

    @PostMapping("frontLogin.do")
    public String frontlogin(Myuser input, HttpServletRequest request) {
        return login(input, request, false);
    }

    @PostMapping("back/backlogin.do")
    public String login(Myuser input, HttpServletRequest request) {
        return login(input, request, true);
    }

    private String login(Myuser input, HttpServletRequest request, boolean backOffice) {
        Myuser user = accounts.authenticate(input.getLogin(), input.getPwd(), input.getRole(), backOffice);
        if (user == null) {
            request.setAttribute("message", "<script>alert('登录失败!')</script>");
            return backOffice ? "login.jsp" : "/login.jsp";
        }
        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("dangqianyonghu", user);
        return backOffice ? "redirect:/back/index.jsp" : "redirect:/index.do";
    }

    @PostMapping("loginaddMyuser.do")
    public String register(@RequestParam(value="file", required=false) MultipartFile file, Myuser input, HttpServletRequest request) {
        if (!com.security.AccountAccess.isRegistrationRole(input.getRole())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN);
        }
        setUploadedPicture(input, file);
        boolean ok = accounts.register(input, false);
        request.setAttribute("message", ok ? "<script>alert('操作成功!')</script>" : "<script>alert('操作失败!')</script>");
        return "login.jsp";
    }

    @GetMapping("showfrontMyuser.do")
    public String showfrontMyuser(Integer uid, HttpServletRequest request) {
        AccountService.requireOwner(currentUser(request), uid);
        request.setAttribute("g", accounts.get(uid));
        return "user.jsp";
    }

    @GetMapping("showfrontpwdMyuser.do")
    public String showfrontpwdMyuser(Integer uid, HttpServletRequest request) {
        AccountService.requireOwner(currentUser(request), uid);
        request.setAttribute("g", accounts.get(uid));
        return "user_pwd.jsp";
    }

    @PostMapping("updatefrontpwdMyuser.do")
    public String updatefrontpwdMyuser(Myuser input, @RequestParam("oldPwd") String oldPwd, HttpServletRequest request) {
        if (!accounts.changePassword(currentUser(request), input.getUid(), oldPwd, input.getPwd())) {
            throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Incorrect current password");
        }
        request.getSession().invalidate();
        return "redirect:/login.jsp";
    }

    @PostMapping("updatefrontMyuser.do")
    public String updatefrontMyuser(@RequestParam(value="file", required=false) MultipartFile file, Myuser input, HttpServletRequest request) {
        AccountService.requireOwner(currentUser(request), input.getUid());
        setUploadedPicture(input, file);
        if (accounts.updateProfile(currentUser(request), input)) {
            request.getSession().setAttribute("dangqianyonghu", accounts.get(input.getUid()));
        }
        return "redirect:/showfrontMyuser.do?uid=" + input.getUid();
    }

    @GetMapping("showfrontjingjiren.do")
    public String showfrontjingji(HttpServletRequest request) {
        MyuserQuery query = new MyuserQuery();
        query.createCriteria().andRoleEqualTo("经纪人");
        request.setAttribute("list", accounts.list(query));
        return "user_jingji.jsp";
    }

    @RequestMapping("back/showMyuser.do")
    public String showEmployee(Myuser input, HttpServletRequest request) {
        AccountService.requireAdmin(currentUser(request));
        MyuserQuery query = new MyuserQuery();
        var criteria = query.createCriteria();
        if (input.getName() != null && !input.getName().isBlank()) criteria.andNameLike("%" + input.getName() + "%");
        if (input.getRole() != null && !input.getRole().isBlank()) criteria.andRoleEqualTo(input.getRole());
        query.setPageNo(input.getCurrentPage());
        query.setPageSize(input.getSize());
        query.setOrderByClause("uid desc");
        input.setTotalCount(accounts.count(query));
        input.setPwd(null);
        request.setAttribute("pager", input);
        request.setAttribute("list", accounts.list(query));
        return "myuserList.jsp";
    }

    @PostMapping(value="back/addMyuser.do", produces="application/json")
    @ResponseBody
    public Map<String, Object> addMyuser(@RequestParam(value="file", required=false) MultipartFile file, Myuser input, HttpServletRequest request) {
        AccountService.requireAdmin(currentUser(request));
        setUploadedPicture(input, file);
        return result(accounts.register(input, true));
    }

    @PostMapping(value="back/delMyuser.do", produces="application/json")
    @ResponseBody
    public Map<String, Object> delMyuser(Integer[] ids, HttpServletRequest request) {
        return result(accounts.deleteAccounts(currentUser(request), ids) > 0);
    }

    @GetMapping("back/toupdateMyuser.do")
    public String showOneMyuser(Integer uid, HttpServletRequest request) {
        AccountService.requireAdmin(currentUser(request));
        request.setAttribute("g", accounts.get(uid));
        return "myuserUpdate.jsp";
    }

    @PostMapping(value="back/updateMyuser.do", produces="application/json")
    @ResponseBody
    public Map<String, Object> updateMyuser(Myuser input, HttpServletRequest request) {
        Myuser actor = currentUser(request);
        boolean ok = accounts.adminUpdate(actor, input);
        if (ok && actor.getUid().equals(input.getUid())) {
            if (input.getPwd() != null && !input.getPwd().isEmpty()) request.getSession().invalidate();
            else request.getSession().setAttribute("dangqianyonghu", accounts.get(actor.getUid()));
        }
        return result(ok);
    }

    @PostMapping(value="back/updatepwd.do", produces="application/json")
    @ResponseBody
    public Map<String, Object> updatepwd(Myuser input, @RequestParam("oldPwd") String oldPwd, HttpServletRequest request) {
        boolean ok = accounts.changePassword(currentUser(request), input.getUid(), oldPwd, input.getPwd());
        if (ok) request.getSession().invalidate();
        return result(ok);
    }

    @GetMapping("back/topwdMyuser.do")
    public String showMyuser(Integer uid, HttpServletRequest request) {
        AccountService.requireOwner(currentUser(request), uid);
        request.setAttribute("g", accounts.get(uid));
        return "myuserpwdUpdate.jsp";
    }

    private void setUploadedPicture(Myuser input, MultipartFile file) {
        input.setPic(file == null || file.isEmpty() ? null : "uploadimg/" + storage.storeImage(file));
    }

    private Myuser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }

    private Map<String, Object> result(boolean ok) {
        return Map.of("success", ok ? "success" : "error", "msg", ok ? "操作成功" : "操作失败");
    }
}
