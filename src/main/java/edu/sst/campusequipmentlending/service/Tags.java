package edu.sst.campusequipmentlending.service;

import java.util.*;

final class Tags {
    private Tags() {}

    static Set<String> normalize(List<String> tags) {
        Set<String> result = new LinkedHashSet<>();
        for (String tag : tags) result.add(tag.strip().toLowerCase(Locale.ROOT));
        return result;
    }
}
