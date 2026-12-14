package com.security;
import com.pojo.Myuser;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
public class AccountAccessTest {
    @Test public void registrationCannotGrantAdmin() {
        assertTrue(AccountAccess.isRegistrationRole("普通用户"));
        assertTrue(AccountAccess.isRegistrationRole("经纪人"));
        assertFalse(AccountAccess.isRegistrationRole("管理员"));
        assertFalse(AccountAccess.isRegistrationRole(null));
    }
    @Test public void ownershipRequiresMatchingIdAndSession() {
        Myuser u = new Myuser(); u.setUid(10);
        assertTrue(AccountAccess.isOwner(u, 10)); assertFalse(AccountAccess.isOwner(u, 11));
        assertFalse(AccountAccess.isOwner(u, null)); assertFalse(AccountAccess.isOwner(null, 10));
    }
    @Test public void onlyStaffCanLogIntoBackOffice() {
        assertTrue(AccountAccess.isBackOfficeRole("管理员"));
        assertTrue(AccountAccess.isBackOfficeRole("经纪人"));
        assertFalse(AccountAccess.isBackOfficeRole("普通用户"));
    }
}
