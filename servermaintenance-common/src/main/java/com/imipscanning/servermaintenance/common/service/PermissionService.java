package com.imipscanning.servermaintenance.common.service;

import java.util.function.Predicate;

public final class PermissionService {
    public static final String ADMIN = "servermaintenance.admin";
    public static final String BYPASS_GLOBAL = "servermaintenance.bypass.global";
    public static final String BYPASS_SERVER = "servermaintenance.bypass.server";
    public static final String COMMAND_USE = "servermaintenance.command.use";
    public static final String COMMAND_RELOAD = "servermaintenance.command.reload";
    public static final String COMMAND_SCHEDULE = "servermaintenance.command.schedule";
    public static final String COMMAND_CANCEL = "servermaintenance.command.cancel";
    public static final String COMMAND_STATUS = "servermaintenance.command.status";
    public static final String COMMAND_KICK = "servermaintenance.command.kick";
    public static final String COMMAND_DISCORD = "servermaintenance.command.discord";
    public static final String COMMAND_GUI = "servermaintenance.command.gui";
    public static final String COMMAND_HUB = "servermaintenance.command.hub";

    public boolean hasAdmin(Predicate<String> permissionChecker) {
        return permissionChecker.test(ADMIN);
    }

    public boolean canBypassGlobal(Predicate<String> permissionChecker) {
        return hasAdmin(permissionChecker) || permissionChecker.test(BYPASS_GLOBAL);
    }

    public boolean canBypassServer(Predicate<String> permissionChecker) {
        return hasAdmin(permissionChecker) || permissionChecker.test(BYPASS_SERVER);
    }

    public boolean has(Predicate<String> permissionChecker, String permission) {
        return permission == null || permission.isBlank() || hasAdmin(permissionChecker) || permissionChecker.test(permission);
    }
}
