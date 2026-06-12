package com.moodtunes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Incoming journal entry to analyze.
 *
 * @param text  the free-text journal entry
 * @param limit optional number of tracks to return (defaults applied in the service)
 */
public record AnalyzeRequest(
        @NotBlank(message = "Journal entry must not be empty")
        @Size(max = 5000, message = "Journal entry is too long (max 5000 characters)")
        String text,

        Integer limit
) {
}
