package com.imipscanning.servermaintenance.common.command;

import com.imipscanning.servermaintenance.common.hub.MaintenanceChatMenu;
import com.imipscanning.servermaintenance.common.hub.MaintenanceHubService;
import com.imipscanning.servermaintenance.common.service.CountdownService;
import com.imipscanning.servermaintenance.common.service.DiscordWebhookService;
import com.imipscanning.servermaintenance.common.service.MaintenanceService;
import com.imipscanning.servermaintenance.common.service.MessageService;
import com.imipscanning.servermaintenance.common.service.PermissionService;
import com.imipscanning.servermaintenance.common.service.ScheduleService;
import com.imipscanning.servermaintenance.common.service.ValidationService;

public record MaintenanceCommandServices(
    MaintenanceService maintenanceService,
    ScheduleService scheduleService,
    CountdownService countdownService,
    MessageService messageService,
    PermissionService permissionService,
    ValidationService validationService,
    DiscordWebhookService discordWebhookService,
    MaintenanceHubService hubService,
    MaintenanceChatMenu chatMenu
) {
}
