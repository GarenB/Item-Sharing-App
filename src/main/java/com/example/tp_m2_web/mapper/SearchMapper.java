package com.example.tp_m2_web.mapper;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;

public class SearchMapper {
    public static SearchResponseDTO toDTO(Search search) {
        return new SearchResponseDTO(
            search.getId(),
            search.getCondition(),
            search.getKeywords(),
            search.getGeoZone(),
            search.isDeliveryInPerson(),
            search.isNotificationEnabled()
        );
    }

    public static Search toDomain(SearchCreateDTO dto) {
        return new Search(
            dto.condition(),
            dto.keywords(),
            dto.geoZone(),
            dto.isDeliveryInPerson(),
            null,
            dto.isNotificationEnabled()
        );
    }
}
