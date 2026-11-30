package com.estaciona.smart.dto;

import jakarta.validation.constraints.Size;

public record StayUpdateRequest(
        @Size(max = 200, message = "A observação deve ter no máximo 200 caracteres")
        String observation
) {}