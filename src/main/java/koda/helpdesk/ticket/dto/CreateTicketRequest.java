package koda.helpdesk.ticket.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import koda.helpdesk.ticket.model.TicketPriority;

public record CreateTicketRequest(
                @NotBlank(message = "Title is required") @Size(min = 5, max = 150, message = "Title must be between 5 and 150 characters") String title,

                @NotBlank(message = "Description is required") @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters") String description,

                @NotBlank(message = "Reporter name is required") @Size(min = 2, max = 100, message = "Reporter name must be between 2 and 100 characters") String reporterName,

                @NotBlank(message = "Reporter email is required") @Email(message = "Reporter email must be valid") String reporterEmail,

                @NotNull(message = "Category ID is required") Long categoryId,

                @NotNull(message = "Priority is required") TicketPriority priority) {

}
