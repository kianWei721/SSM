package com;

import com.dao.MyuserDao;
import com.pojo.Myuser;
import com.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:accounts;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "app.storage.root=target/test-uploads"
})
class AccountServiceIntegrationTest {
    @Autowired AccountService accounts;
    @Autowired MyuserDao dao;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach void fixture() {
        jdbc.execute("create table if not exists myuser (uid int auto_increment primary key, name varchar(100), sex varchar(10), tel varchar(30), pic varchar(255), login varchar(100), pwd varchar(255), role varchar(30), unique(login,role))");
        jdbc.update("delete from myuser");
    }

    private Myuser input(String login, String password, String role) {
        Myuser user = new Myuser();
        user.setLogin(login); user.setPwd(password); user.setRole(role);
        return user;
    }

    @Test void registrationAndAuthenticationNeverExposePassword() {
        assertTrue(accounts.register(input("alice", "password123", "普通用户"), false));
        String stored = jdbc.queryForObject("select pwd from myuser where login='alice'", String.class);
        assertTrue(stored.startsWith("$2"));
        Myuser actor = accounts.authenticate("alice", "password123", "普通用户", false);
        assertNotNull(actor); assertNull(actor.getPwd());
        assertNull(accounts.authenticate("alice", "wrong", "普通用户", false));
        assertNull(accounts.authenticate("alice", "password123", "普通用户", true));
        assertThrows(ResponseStatusException.class, () -> accounts.register(input("alice", "password123", "普通用户"), false));
        assertThrows(ResponseStatusException.class, () -> accounts.register(input("attacker", "password123", "管理员"), false));
    }

    @Test void passwordChangeAndProfileUpdatesEnforceOwnershipAndFieldBoundaries() {
        assertTrue(accounts.register(input("bob", "password123", "普通用户"), false));
        Myuser actor = accounts.authenticate("bob", "password123", "普通用户", false);
        Myuser update = input("bob", "malicious123", "管理员");
        update.setUid(actor.getUid()); update.setName("Bob");
        assertTrue(accounts.updateProfile(actor, update));
        assertEquals("普通用户", accounts.get(actor.getUid()).getRole());
        assertNull(accounts.get(actor.getUid()).getPwd());
        assertThrows(ResponseStatusException.class, () -> accounts.changePassword(actor, -1, "password123", "new-password"));
        assertFalse(accounts.changePassword(actor, actor.getUid(), "wrong", "new-password"));
        assertTrue(accounts.changePassword(actor, actor.getUid(), "password123", "new-password"));
        assertNull(accounts.authenticate("bob", "password123", "普通用户", false));
        assertNotNull(accounts.authenticate("bob", "new-password", "普通用户", false));
    }

    @Test void legacyLoginIsDisabledByDefaultAndOptInUpgradesStoredPassword() {
        jdbc.update("insert into myuser(login,pwd,role) values (?,?,?)", "legacy", "old-pass", "经纪人");
        assertNull(accounts.authenticate("legacy", "old-pass", "经纪人", true));
        AccountService migration = new AccountService(dao, true);
        assertNotNull(migration.authenticate("legacy", "old-pass", "经纪人", true));
        assertTrue(jdbc.queryForObject("select pwd from myuser where login='legacy'", String.class).startsWith("$2"));
        assertNotNull(accounts.authenticate("legacy", "old-pass", "经纪人", true));
    }
}
