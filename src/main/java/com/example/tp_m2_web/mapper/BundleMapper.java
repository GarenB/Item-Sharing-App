package com.example.tp_m2_web.mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.tp_m2_web.domain.Announcement;
import com.example.tp_m2_web.domain.Bundle;
import com.example.tp_m2_web.dto.AnnouncementResponseDTO;
import com.example.tp_m2_web.dto.BundleResponseDTO;

@Component
public class BundleMapper {

    @Autowired
    private AnnouncementMapper announcementMapper;

    public BundleResponseDTO toDTO(Bundle bundle) {
        if ( bundle == null ) {
            return null;
        }

        UUID id = null;
        UUID userId = null;
        List<AnnouncementResponseDTO> announcements = null;

        id = bundle.getId();
        userId = bundle.getUserId();
        announcements = announcementListToAnnouncementResponseDTOList( bundle.getAnnouncements() );

        BundleResponseDTO bundleResponseDTO = new BundleResponseDTO( id, userId, announcements );

        return bundleResponseDTO;
    }

    protected List<AnnouncementResponseDTO> announcementListToAnnouncementResponseDTOList(List<Announcement> list) {
        if ( list == null ) {
            return null;
        }

        List<AnnouncementResponseDTO> list1 = new ArrayList<AnnouncementResponseDTO>( list.size() );
        for ( Announcement announcement : list ) {
            list1.add( announcementMapper.toDTO( announcement ) );
        }

        return list1;
    }
}
