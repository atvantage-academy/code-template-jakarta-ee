package de.schulung.imports.boundary.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * What starts an import.
 *
 * @param file            the CSV file - a path on the
 *                        server, not an upload
 * @param chunkSize       optional: items per chunk
 * @param skipLimit       optional: how many broken lines
 *                        the import skips before it fails
 * @param itemDelayMillis optional: slows the job down
 */
public record ImportRequestDto(
    @NotBlank String file,
    @Positive Integer chunkSize,
    @PositiveOrZero Integer skipLimit,
    @PositiveOrZero Long itemDelayMillis
) {
}
