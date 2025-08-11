package com.example.BusCompany.mapper;

import com.example.BusCompany.dto.request.RegisterRequest;
import com.example.BusCompany.dto.request.UpdateUserRequest;
import com.example.BusCompany.dto.response.UserProfileResponse;
import com.example.BusCompany.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toUser(RegisterRequest request);
    @Mapping(source = "role", target = "role") // nếu dùng Enum thì vẫn ok
    UserProfileResponse toProfile(User user);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateUserFromDto(UpdateUserRequest dto, @MappingTarget User user);
}

