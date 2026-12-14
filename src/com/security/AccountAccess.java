package com.security;

import com.pojo.Myuser;

/** Shared role and ownership rules for account operations. */
public final class AccountAccess {
    private AccountAccess() {}

    public static boolean isOwner(Myuser user, Integer uid) {
        return user != null && uid != null && uid.equals(user.getUid());
    }

    public static boolean isRegistrationRole(String role) {
        return "普通用户".equals(role) || "经纪人".equals(role);
    }

    public static boolean isBackOfficeRole(String role) {
        return "管理员".equals(role) || "经纪人".equals(role);
    }

    public static boolean isAdmin(Myuser user) {
        return user != null && "管理员".equals(user.getRole());
    }
}
