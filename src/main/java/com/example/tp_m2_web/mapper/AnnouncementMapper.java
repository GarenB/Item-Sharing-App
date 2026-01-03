package com.example.tp_m2_web.mapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.dto.AnnouncementCreateDTO;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;
import com.example.tp_m2_web.model.Condition;
@Component
public class AnnouncementMapper {

    public Announcement updateFromDto(AnnouncementCreateDTO dto, Announcement existing){
         if ( dto == null ) {
            return existing;
        }

        existing.setDescription( dto.description() );
        existing.setTitle( dto.title() );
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
        existing.setDeliveryInPerson( dto.deliveryInPerson() );

        return existing;
    }


    public AnnouncementResponseDTO toDTO(Announcement announcement){
        if ( announcement == null ) {
            return null;
        }

        UUID id = null;
        String title = null;
        String description = null;
        Condition condition = null;
        List<String> keywords = null;
        LocalDateTime publicationDate = null;
        String geoZone = null;
        boolean deliveryInPerson = false;
        UUID userId = null;

        id = announcement.getId();
        title = announcement.getTitle();
        description = announcement.getDescription();
        condition = announcement.getCondition();
        List<String> list = announcement.getKeywords();
        if ( list != null ) {
            keywords = new ArrayList<String>( list );
        }
        publicationDate = announcement.getPublicationDate();
        geoZone = announcement.getGeoZone();
        deliveryInPerson = announcement.getDeliveryInPerson();
        userId = announcement.getUserId();

        AnnouncementResponseDTO announcementResponseDTO = new AnnouncementResponseDTO( id, title, description, condition, keywords, publicationDate, geoZone, deliveryInPerson, userId );

        return announcementResponseDTO;
    }

    public Announcement toDomain(AnnouncementCreateDTO dto){
        if ( dto == null ) {
            return null;
        }

        Announcement announcement = new Announcement();

        announcement.setDescription( dto.description() );
        announcement.setTitle( dto.title() );
        announcement.setCondition( dto.condition() );
        List<String> list = dto.keywords();
        if ( list != null ) {
            announcement.setKeywords( new ArrayList<String>( list ) );
        }
        announcement.setPublicationDate( dto.publicationDate() );
        announcement.setGeoZone( dto.geoZone() );
        announcement.setDeliveryInPerson( dto.deliveryInPerson() );

        return announcement;
    }
}
