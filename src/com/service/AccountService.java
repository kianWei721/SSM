package com.service;

import com.dao.MyuserDao;
import com.pojo.Myuser;
import com.pojo.MyuserQuery;
import com.security.AccountAccess;
import com.security.Passwords;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.Arrays;
import java.util.List;

/** Account use cases. Legacy JSP controllers are transport adapters, not security boundaries. */
@Service
public class AccountService {
    private final MyuserDao users;
    private final Passwords passwords = new Passwords();
    private final boolean allowLegacy;

    public AccountService(MyuserDao users, @Value("${app.auth.allow-legacy-plaintext:false}") boolean allowLegacy) {
        this.users = users;
        this.allowLegacy = allowLegacy;
    }

    @Transactional
    public Myuser authenticate(String login, String raw, String role, boolean backOffice) {
        if (login == null || login.isBlank() || raw == null || !validRole(role)
                || (backOffice && !AccountAccess.isBackOfficeRole(role))) return null;
        MyuserQuery query = new MyuserQuery();
        query.createCriteria().andLoginEqualTo(login).andRoleEqualTo(role);
        List<Myuser> candidates = users.selectByExample(query);
        if (candidates == null || candidates.size() != 1) return null;
        Myuser user = candidates.get(0);
        String stored = user.getPwd();
        if (!passwords.matches(raw, stored, allowLegacy)) return null;
        if (!passwords.isEncoded(stored)
                && users.compareAndSetPassword(user.getUid(), stored, passwords.encode(raw)) != 1) return null;
        return withoutPassword(user);
    }

    @Transactional
    public boolean register(Myuser input, boolean administrator) {
        if (!(administrator ? validRole(input.getRole()) : AccountAccess.isRegistrationRole(input.getRole()))) {
            throw forbidden();
        }
        validateLogin(input.getLogin());
        validateNewPassword(input.getPwd());
        ensureUniqueLogin(input.getLogin(), input.getRole(), null);
        Myuser record = profileFields(input);
        record.setUid(null);
        record.setRole(input.getRole());
        record.setPwd(passwords.encode(input.getPwd()));
        return users.insertSelective(record) == 1;
    }

    @Transactional
    public boolean changePassword(Myuser actor, Integer uid, String oldPassword, String newPassword) {
        requireOwner(actor, uid);
        validateNewPassword(newPassword);
        Myuser current = users.selectByPrimaryKey(uid);
        if (current == null || !passwords.matches(oldPassword, current.getPwd(), allowLegacy)) return false;
        return users.compareAndSetPassword(uid, current.getPwd(), passwords.encode(newPassword)) == 1;
    }

    @Transactional
    public boolean updateProfile(Myuser actor, Myuser input) {
        requireOwner(actor, input.getUid());
        Myuser existing = requireAccount(input.getUid());
        if (input.getLogin() != null) {
            validateLogin(input.getLogin());
            ensureUniqueLogin(input.getLogin(), existing.getRole(), existing.getUid());
        }
        Myuser record = profileFields(input);
        // Password and role are intentionally not copied.
        return users.updateByPrimaryKeySelective(record) == 1;
    }

    @Transactional
    public boolean adminUpdate(Myuser actor, Myuser input) {
        requireAdmin(actor);
        Myuser existing = requireAccount(input.getUid());
        String role = input.getRole() == null ? existing.getRole() : input.getRole();
        if (!validRole(role) || (AccountAccess.isOwner(actor, existing.getUid()) && !AccountAccess.isBackOfficeRole(role))
                || (AccountAccess.isOwner(actor, existing.getUid()) && !"管理员".equals(role))) throw forbidden();
        String login = input.getLogin() == null ? existing.getLogin() : input.getLogin();
        validateLogin(login);
        ensureUniqueLogin(login, role, existing.getUid());
        Myuser record = profileFields(input);
        // This form does not upload images; never trust a client-supplied path.
        record.setPic(null);
        record.setRole(role);
        if (input.getPwd() != null && !input.getPwd().isEmpty()) {
            validateNewPassword(input.getPwd());
            record.setPwd(passwords.encode(input.getPwd()));
        }
        return users.updateByPrimaryKeySelective(record) == 1;
    }

    @Transactional
    public int deleteAccounts(Myuser actor, Integer[] ids) {
        requireAdmin(actor);
        if (ids == null || ids.length == 0 || Arrays.asList(ids).contains(null)) return 0;
        if (Arrays.asList(ids).contains(actor.getUid())) throw forbidden();
        MyuserQuery query = new MyuserQuery();
        query.createCriteria().andUidIn(Arrays.asList(ids));
        return users.deleteByExample(query);
    }

    public Myuser get(Integer uid) { return withoutPassword(requireAccount(uid)); }

    public List<Myuser> list(MyuserQuery query) {
        return users.selectByExample(query).stream().map(AccountService::withoutPassword).toList();
    }

    public int count(MyuserQuery query) { return users.countByExample(query); }

    private Myuser requireAccount(Integer uid) {
        if (uid == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing account id");
        Myuser user = users.selectByPrimaryKey(uid);
        if (user == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found");
        return user;
    }

    private void ensureUniqueLogin(String login, String role, Integer excludeUid) {
        MyuserQuery query = new MyuserQuery();
        var criteria = query.createCriteria().andLoginEqualTo(login).andRoleEqualTo(role);
        if (excludeUid != null) criteria.andUidNotEqualTo(excludeUid);
        if (users.countByExample(query) > 0) throw new ResponseStatusException(HttpStatus.CONFLICT, "Login already exists");
        // A database UNIQUE constraint on (login, role) is still required for concurrent writes.
    }

    private static void validateLogin(String login) {
        if (login == null || login.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Login required");
    }

    private void validateNewPassword(String raw) {
        if (!passwords.validNew(raw)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password: at least 8 characters, at most 72 UTF-8 bytes");
    }

    private static boolean validRole(String role) { return AccountAccess.isRegistrationRole(role) || "管理员".equals(role); }
    public static void requireOwner(Myuser actor, Integer uid) {
        if (!AccountAccess.isOwner(actor, uid)) throw forbidden();
    }
    public static void requireAdmin(Myuser actor) {
        if (!AccountAccess.isAdmin(actor)) throw forbidden();
    }
    private static ResponseStatusException forbidden() { return new ResponseStatusException(HttpStatus.FORBIDDEN); }

    private static Myuser profileFields(Myuser source) {
        Myuser result = new Myuser();
        result.setUid(source.getUid());
        result.setName(source.getName());
        result.setSex(source.getSex());
        result.setTel(source.getTel());
        result.setPic(source.getPic());
        result.setLogin(source.getLogin());
        return result;
    }
    private static Myuser withoutPassword(Myuser source) {
        Myuser result = profileFields(source);
        result.setRole(source.getRole());
        return result;
    }
}
