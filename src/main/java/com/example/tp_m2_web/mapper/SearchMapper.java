package com.example.tp_m2_web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import com.example.tp_m2_web.domain.Search;
import com.example.tp_m2_web.dto.SearchCreateDTO;
import com.example.tp_m2_web.dto.SearchResponseDTO;

@Mapper(componentModel = "spring")
public interface SearchMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Search updateFromDto(SearchCreateDTO dto, @MappingTarget Search existing);

    SearchResponseDTO toDTO(Search search);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userId", ignore = true)
    Search toDomain(SearchCreateDTO dto);
}
