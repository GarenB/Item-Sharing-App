package com.example.tp_m2_web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record MessageCreateDTO(
        @NotNull(message = "Receiver is required") UUID receiverId,

        @NotBlank(message = "Message content is required") String content) {
}
