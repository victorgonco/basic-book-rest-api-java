package com.gonco.dev.basic_book_rest_api_java.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotNull @Size(max = 50) String title,
        @NotNull @Size(max = 50) String author,
        @NotNull @PositiveOrZero Integer yearPublished
) {
}
