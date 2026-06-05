package com.imipscanning.servermaintenance.common.hub;

import com.imipscanning.servermaintenance.common.model.HubButton;
import com.imipscanning.servermaintenance.common.model.HubCategory;
import com.imipscanning.servermaintenance.common.service.PermissionService;

import java.util.List;
import java.util.function.Predicate;

public final class MaintenanceHubService {
    private static final HubCategory MAIN = new HubCategory("main", "Principal", 0);
    private static final HubCategory ADMIN = new HubCategory("admin", "Admin", 10);

    private final PermissionService permissionService;

    public MaintenanceHubService(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    public List<HubButton> buttons(Predicate<String> permissionChecker, boolean showOnlyAllowed) {
        return defaultButtons().stream()
            .filter(button -> !showOnlyAllowed || permissionService.has(permissionChecker, button.permission()))
            .toList();
    }

    public List<HubButton> defaultButtons() {
        return List.of(
            new HubButton("status", MAIN, "Estado", "Ver estado actual del mantenimiento", "/maint status", null, PermissionService.COMMAND_STATUS),
            new HubButton("global_on", MAIN, "Global ON", "Activa mantenimiento global", null, "/maint on global ", PermissionService.ADMIN),
            new HubButton("global_off", MAIN, "Global OFF", "Desactiva mantenimiento global", "/maint off global", null, PermissionService.ADMIN),
            new HubButton("schedule", MAIN, "Programar", "Programa mantenimiento", null, "/maint schedule ", PermissionService.COMMAND_SCHEDULE),
            new HubButton("servers", MAIN, "Servidores", "Lista servidores en mantenimiento", "/maint list", null, PermissionService.COMMAND_STATUS),
            new HubButton("discord", ADMIN, "Discord", "Probar webhook de Discord", "/maint discord test", null, PermissionService.COMMAND_DISCORD),
            new HubButton("reload", ADMIN, "Reload", "Recargar configuracion", "/maint reload", null, PermissionService.COMMAND_RELOAD)
        );
    }
}
