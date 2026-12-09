package org.utils;

/**
 * Holds information about the currently logged-in user.
 * Replaces the former public static fields in LoginController.
 */
public final class UserSession {

    /** Department worker - sees only tasks of their own department. */
    public static final int ACCESS_WORKER = 1;
    /** Manager (production coordinator) - everything except user management. */
    public static final int ACCESS_MANAGER = 2;
    /** Administrator - full access. */
    public static final int ACCESS_ADMIN = 3;

    private static volatile int accessLevel;
    private static volatile String departmentName;
    private static volatile String username;

    private UserSession() {
    }

    public static void login(String user, int level, String department) {
        username = user;
        accessLevel = level;
        departmentName = department;
    }

    public static void logout() {
        username = null;
        accessLevel = 0;
        departmentName = null;
    }

    public static int getAccessLevel() {
        return accessLevel;
    }

    public static String getDepartmentName() {
        return departmentName;
    }

    public static String getUsername() {
        return username;
    }

    /** True for workers and for any unknown access level (most restricted view). */
    public static boolean isWorker() {
        return accessLevel != ACCESS_ADMIN && accessLevel != ACCESS_MANAGER;
    }
}
