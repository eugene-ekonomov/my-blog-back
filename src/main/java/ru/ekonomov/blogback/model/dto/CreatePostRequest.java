package ru.ekonomov.blogback.model.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreatePostRequest(@NotBlank String title,
                                @NotBlank String text,
                                List<String> tags) {
}
