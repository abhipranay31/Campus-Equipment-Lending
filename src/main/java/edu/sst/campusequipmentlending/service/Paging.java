package edu.sst.campusequipmentlending.service;

import edu.sst.campusequipmentlending.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

final class Paging {
    private Paging() {}

    static PageRequest of(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new InvalidRequestException("Expected page >= 0 and size between 1 and 100");
        }
        return PageRequest.of(page, size, Sort.by("id").ascending());
    }

    static String tag(String input) {
        if (input == null || input.isBlank() || input.strip().length() > 40) {
            throw new InvalidRequestException("Tag must contain 1 to 40 characters");
        }
        return input.strip();
    }
}
