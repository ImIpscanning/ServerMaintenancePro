package com.imipscanning.servermaintenance.common.hub;

import com.imipscanning.servermaintenance.common.model.HubButton;
import net.kyori.adventure.text.Component;

import java.util.Collection;
import java.util.function.Predicate;

public interface HubRenderer {
    Collection<Component> render(Collection<HubButton> buttons, Predicate<String> permissionChecker);
}
