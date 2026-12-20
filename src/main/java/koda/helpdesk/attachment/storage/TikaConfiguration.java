package koda.helpdesk.attachment.storage;

import org.apache.tika.Tika;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TikaConfiguration {

  @Bean
  public Tika tika() {
    return new Tika();
  }
}
