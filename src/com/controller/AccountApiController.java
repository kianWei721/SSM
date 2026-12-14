package com.controller;

import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class AccountApiController {
    private final AccountService accounts;
    public AccountApiController(AccountService accounts) { this.accounts = accounts; }

    public record LoginInput(String login, String password, String role) {}
    public record RegisterInput(String login, String password, String role, String name, String phone) {}
    public record UserView(Integer id, String login, String name, String role, String phone) {
        static UserView of(Myuser user) {
            return new UserView(user.getUid(), user.getLogin(), user.getName(), user.getRole(), user.getTel());
        }
    }
    public record AgentView(Integer id, String name) {}

    @PostMapping(value="/auth/login", headers="X-Estate-Request=1", consumes="application/json")
    public UserView login(@RequestBody LoginInput input, HttpServletRequest request) {
        Myuser user = accounts.authenticate(input.login(), input.password(), input.role(), false);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        var session = request.getSession();
        request.changeSessionId();
        session.setAttribute("dangqianyonghu", user);
        return UserView.of(user);
    }

    @PostMapping(value="/auth/register", headers="X-Estate-Request=1", consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@RequestBody RegisterInput input) {
        Myuser user = new Myuser();
        user.setLogin(input.login()); user.setPwd(input.password()); user.setRole(input.role());
        user.setName(input.name()); user.setTel(input.phone());
        if (!accounts.register(user, false)) throw new ResponseStatusException(HttpStatus.CONFLICT);
    }

    @GetMapping("/auth/me")
    public UserView me(HttpServletRequest request) {
        var session = request.getSession(false);
        Myuser user = session == null ? null : (Myuser) session.getAttribute("dangqianyonghu");
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return UserView.of(user);
    }

    @PostMapping(value="/auth/logout", headers="X-Estate-Request=1")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        var session = request.getSession(false);
        if (session != null) session.invalidate();
    }

    @GetMapping("/agents")
    public List<AgentView> agents() {
        MyuserQuery query = new MyuserQuery();
        query.createCriteria().andRoleEqualTo("经纪人");
        query.setOrderByClause("uid desc"); query.setPageNo(1); query.setPageSize(100);
        return accounts.list(query).stream().map(u -> new AgentView(u.getUid(), u.getName())).toList();
    }
}
