package de.schulung.imports.domain;

/**
 * A ticket as the legacy system delivers it: every field
 * as text, with the codes of the legacy system. Whether it
 * came from a CSV file or elsewhere, the domain does not
 * know - reading the file is the job of the boundary.
 *
 * @param legacyId    the number in the legacy system,
 *                    such as ALT-000042
 * @param title       the subject
 * @param description the description, may be empty
 * @param status      NEU, IN_ARBEIT or ERLEDIGT
 * @param priority    1 (high) to 3 (low), may be empty
 * @param dueDate     dd.MM.yyyy, may be empty
 */
public record LegacyTicket(
    String legacyId,
    String title,
    String description,
    String status,
    String priority,
    String dueDate
) {
}
