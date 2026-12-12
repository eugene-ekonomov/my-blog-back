package ru.ekonomov.blogback.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCommentRequest(
        @NotBlank String text,
        @NotNull Long postId) {
}
