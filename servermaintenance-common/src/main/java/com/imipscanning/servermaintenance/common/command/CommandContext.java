package com.imipscanning.servermaintenance.common.command;

import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class CommandContext {
    private final String label;
    private final String senderName;
    private final List<String> arguments;
    private final Predicate<String> permissionChecker;
    private final Consumer<Component> responder;
    private final CommandPlatform platform;
    private final Object nativeSender;

    public CommandContext(
        String label,
        String senderName,
        List<String> arguments,
        Predicate<String> permissionChecker,
        Consumer<Component> responder,
        CommandPlatform platform,
        Object nativeSender
    ) {
        this.label = label == null || label.isBlank() ? "maint" : label;
        this.senderName = senderName == null || senderName.isBlank() ? "console" : senderName;
        this.arguments = List.copyOf(arguments == null ? List.of() : arguments);
        this.permissionChecker = Objects.requireNonNull(permissionChecker, "permissionChecker");
        this.responder = Objects.requireNonNull(responder, "responder");
        this.platform = Objects.requireNonNull(platform, "platform");
        this.nativeSender = nativeSender;
    }

    public CommandContext withArguments(List<String> nextArguments) {
        return new CommandContext(label, senderName, nextArguments, permissionChecker, responder, platform, nativeSender);
    }

    public String label() {
        return label;
    }

    public String senderName() {
        return senderName;
    }

    public List<String> arguments() {
        return arguments;
    }

    public int size() {
        return arguments.size();
    }

    public String arg(int index) {
        if (index < 0 || index >= arguments.size()) {
            return "";
        }
        return arguments.get(index);
    }

    public String remainingFrom(int index) {
        if (index >= arguments.size()) {
            return "";
        }
        return String.join(" ", arguments.subList(index, arguments.size())).trim();
    }

    public boolean hasPermission(String permission) {
        return permission == null || permission.isBlank() || permissionChecker.test(permission);
    }

    public Predicate<String> permissionChecker() {
        return permissionChecker;
    }

    public void reply(Component component) {
        responder.accept(component);
    }

    public void replyAll(Collection<Component> components) {
        components.forEach(this::reply);
    }

    public CommandPlatform platform() {
        return platform;
    }

    public Object nativeSender() {
        return nativeSender;
    }

    public List<String> mutableArgs() {
        return new ArrayList<>(arguments);
    }
}
