package ru.ekonomov.blogback.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record EditPostRequest(
        @NotNull Long id,
        @NotBlank String title,
        @NotBlank String text,
        List<String> tags) {
}
