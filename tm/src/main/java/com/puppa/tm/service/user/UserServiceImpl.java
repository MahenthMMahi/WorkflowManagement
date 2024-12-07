package com.puppa.tm.service.user;

import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import com.puppa.tm.repository.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService{
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public User createUser(final UserCreateUpdateRequest createRequest) {
        final User user = new User();
        if (userRepository.findByUsername(createRequest.getUsername()) != null) {
            throw new RuntimeException("Username is already taken");
        } else {
            user.setUsername(createRequest.getUsername());
            user.setPassword(passwordEncoder.encode(createRequest.getPassword()));
            user.setEmail(createRequest.getEmail());
            userRepository.save(user);
        }
        return user;
    }
}
