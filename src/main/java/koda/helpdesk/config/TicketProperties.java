package koda.helpdesk.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.ticket")
public record TicketProperties(
    String codePrefix,
    int defaultPageSize,
    int maxPageSize) {

}
