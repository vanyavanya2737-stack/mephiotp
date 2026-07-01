package com.jtt.otptelegrambotmifi.service;

import com.jtt.otptelegrambotmifi.dao.OtpCodeDao;
import com.jtt.otptelegrambotmifi.dao.UserDao;
import com.jtt.otptelegrambotmifi.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserDao userDao;
    private final OtpCodeDao otpCodeDao;

    public List<User> getAllNonAdmins() {
        return userDao.findAllNonAdmins();
    }

    public void deleteUser(Long userId) {
        userDao.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        otpCodeDao.deleteByUserId(userId);
        userDao.deleteById(userId);
        log.info("Deleted user id={} and their OTP codes", userId);
    }
}
