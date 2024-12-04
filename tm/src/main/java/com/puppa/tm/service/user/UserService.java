package com.puppa.tm.service.user;

import com.puppa.tm.dto.user.UserCreateUpdateRequest;
import com.puppa.tm.entity.user.User;
import org.springframework.stereotype.Service;
@Service
public interface UserService {
    User createUser(final UserCreateUpdateRequest registerRequest);
}
