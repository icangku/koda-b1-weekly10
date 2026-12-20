package koda.helpdesk.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfiguration {

  @Bean
  public OpenAPI kodaDeskOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("KodaDesk Helpdesk Management API")
            .description("REST API for Helpdesk Ticket, Category, Attachment, and CSV Reporting")
            .version("1.0.0"));
  }
}
