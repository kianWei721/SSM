package com.controller;

import com.dao.GuanzhuDao;
import com.pojo.Guanzhu;
import com.pojo.GuanzhuQuery;
import com.pojo.Myuser;
import com.service.ResourceHubService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class GuanZhuController {
    private final GuanzhuDao favorites;
    private final ResourceHubService hub;
    public GuanZhuController(GuanzhuDao favorites, ResourceHubService hub) { this.favorites = favorites; this.hub = hub; }
    @GetMapping("showMyguanzhu.do")
    public String list(HttpServletRequest request) {
        Myuser user = actor(request);
        if (user == null) return "login.jsp";
        GuanzhuQuery query = new GuanzhuQuery();
        query.createCriteria().andUidEqualTo(user.getUid());
        request.setAttribute("list", favorites.selectByExample(query));
        return "guanzhuList.jsp";
    }
    @PostMapping("guanzhuadd.do")
    public String add(Guanzhu input, HttpServletRequest request) {
        hub.favorite(actor(request), input.getFid());
        return "redirect:toshowFangyuan.do?fid=" + input.getFid();
    }
    @PostMapping("delGuanzhu.do")
    public String delete(Integer gid, HttpServletRequest request) {
        hub.removeFavoriteById(actor(request), gid);
        return "redirect:showMyguanzhu.do";
    }
    private Myuser actor(HttpServletRequest request) {
        var session = request.getSession(false);
        return session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
    }
}
