package com.imipscanning.servermaintenance.common.service;

import com.imipscanning.servermaintenance.common.util.PlaceholderFormatter;

import java.util.Map;

public final class PlaceholderService {
    public String apply(String input, Map<String, ?> placeholders) {
        return PlaceholderFormatter.format(input, placeholders);
    }
}
