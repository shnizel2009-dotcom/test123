package com.bank.authorization.services;

import com.bank.authorization.dto.UserDto;
import com.bank.authorization.entity.User;
import com.bank.authorization.mapper.UserMapper;
import com.bank.authorization.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class UserServiceImpl implements UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Autowired
    public UserServiceImpl(PasswordEncoder passwordEncoder, UserRepository userRepository, UserMapper userMapper) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Transactional
    @Override
    public UserDto createUser(UserDto userDto) {
        if (userDto.getProfileId() == null || userDto.getRoles() == null || userDto.getPassword() == null) {
            log.error("Невалидные данные для создания пользователя");
            throw new IllegalArgumentException("ProfileId, Role и Password не могут быть пустыми");
        }
        userDto.setPassword(passwordEncoder.encode(userDto.getPassword()));
        User user = userMapper.toUser(userDto);
        if (userRepository.existsById(userDto.getProfileId())) {
            log.error("Пользователь с ProfileId " + userDto.getProfileId() + " уже существует");
            throw new IllegalStateException("Ошибка создания пользователя");
        }
        userRepository.save(user);

        return userDto;
    }

    @Transactional
    @Override
    public UserDto findByProfileId(Long profileId) {
        if (profileId == null) {
            throw new IllegalArgumentException("ProfileId не может быть null");
        }
        User user = userRepository.findByProfileId(profileId).orElseThrow(() ->
                new EntityNotFoundException("Пользователя не существует"));

        return userMapper.toUserDto(user);
    }

    @Transactional
    @Override
    public UserDto deleteUser(Long id) {
        User user = userRepository.findByProfileId(id).orElseThrow(() ->
                new EntityNotFoundException("Пользователя не существует"));
        UserDto userDto = userMapper.toUserDto(user);
        userRepository.delete(user);
        return userDto;

    }
    @Transactional
    @Override
    public UserDto updateUser(Long profileId, UserDto userDto) {
        User user = userRepository.findByProfileId(profileId).orElseThrow(() -> new RuntimeException("User not found"));
        if (userDto.getProfileId() == null) {
            userDto.setProfileId(user.getProfileId());
        } else if (!userDto.getProfileId().equals(profileId)) {
            log.warn("Попытка изменить ProfileId. Оставляем существующий: {}", profileId);
            userDto.setProfileId(profileId);
        }


        if (userDto.getPassword() != null
                && !passwordEncoder.matches(userDto.getPassword(), user.getPassword())) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        if (userDto.getRoles() != null && !userDto.getRoles().equals(user.getRoles())) {
            user.setRoles(userDto.getRoles());
        }
        try {
            userRepository.save(user);
            log.info("Пользователь с ProfileId {} успешно обновлен.", profileId);
        } catch (Exception e) {
            log.error("Ошибка при обновлении пользователя с ProfileId {}: {}", profileId, e.getMessage(), e);
            throw new RuntimeException("Ошибка при обновлении пользователя", e);
        }
        return userDto;
    }

}
