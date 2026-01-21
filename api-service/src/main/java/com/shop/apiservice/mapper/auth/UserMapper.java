package com.shop.apiservice.mapper.auth;

import com.shop.apiservice.component.MapperEntityResolver;
import com.shop.apiservice.dto.auth.UserRequest;
import com.shop.apiservice.dto.auth.UserResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = GlobalMapperConfiguration.class, uses = MapperEntityResolver.class)
public interface UserMapper extends GenericMapper<User, UserRequest, UserResponse> {
    @Override
    @Mapping(target = "role", source = "role", qualifiedByName = "resolveRole")
    @Mapping(target = "password", source = "password", qualifiedByName = "hashPassword")
    User requestToEntity(UserRequest request);

    @Override
    @Mapping(target = "role", source = "role", qualifiedByName = "resolveRole")
    @Mapping(target = "password", source = "password", qualifiedByName = "hashPassword")
    @Mapping(target = "email", ignore = true)
    User partialUpdate(@MappingTarget User entity, UserRequest request);

    @Override
    @Mapping(target = "role", source = "role.name")
    UserResponse entityToResponse(User entity);
}
