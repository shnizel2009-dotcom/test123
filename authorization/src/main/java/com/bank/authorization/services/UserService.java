package com.bank.authorization.services;

import com.bank.authorization.dto.UserDto;

public interface UserService {

    UserDto createUser(UserDto userDto);

    UserDto findByProfileId(Long profileId);

    UserDto deleteUser(Long id);

    UserDto updateUser( UserDto userDto,Long profileId);
}

