package com.example.tp_m2_web.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;
import com.example.tp_m2_web.model.Condition;
import com.example.tp_m2_web.model.DeliveryMethod;
@Component
public class SearchMapper {

    public Search updateFromDto(SearchCreateDTO dto, Search existing) {
        if ( dto == null ) {
            return existing;
        }

        existing.setCondition( dto.condition() );
        if ( existing.getKeywords() != null ) {
            List<String> list = dto.keywords();
            if ( list != null ) {
                existing.getKeywords().clear();
                existing.getKeywords().addAll( list );
            }
            else {
                existing.setKeywords( null );
            }
        }
        else {
            List<String> list = dto.keywords();
            if ( list != null ) {
                existing.setKeywords( new ArrayList<String>( list ) );
            }
        }
        existing.setGeoZone( dto.geoZone() );
        existing.setDeliveryMethod( dto.deliveryMethod() );
        existing.setNotificationEnabled( dto.notificationEnabled() );

        return existing;
    }

    public SearchResponseDTO toDTO(Search search) {
        if ( search == null ) {
            return null;
        }

        UUID id = null;
        Condition condition = null;
        List<String> keywords = null;
        String geoZone = null;
        DeliveryMethod deliveryMethod = null;
        boolean notificationEnabled = false;
        UUID userId = null;

        id = search.getId();
        condition = search.getCondition();
        List<String> list = search.getKeywords();
        if ( list != null ) {
            keywords = new ArrayList<String>( list );
        }
        geoZone = search.getGeoZone();
        deliveryMethod = search.getDeliveryMethod();
        notificationEnabled = search.getNotificationEnabled();
        userId = search.getUserId();

        SearchResponseDTO searchResponseDTO = new SearchResponseDTO( id, condition, keywords, geoZone, deliveryMethod, notificationEnabled, userId );

        return searchResponseDTO;
    }

    public Search toDomain(SearchCreateDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Search search = new Search();

        search.setCondition( dto.condition() );
        List<String> list = dto.keywords();
        if ( list != null ) {
            search.setKeywords( new ArrayList<String>( list ) );
        }
        search.setGeoZone( dto.geoZone() );
        search.setDeliveryMethod( dto.deliveryMethod() );
        search.setNotificationEnabled( dto.notificationEnabled() );

        return search;
    }
}
