package com.example.BusCompany.service;

import com.example.BusCompany.dto.request.ResetPasswordRequest;
import com.example.BusCompany.dto.request.UpdateUserRequest;
import com.example.BusCompany.entity.User;
import com.example.BusCompany.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private OtpService otpService;
    //Create new user
    public User createUser(User user) {
        log.info("Create new user with phone number:{}", user.getPhone());
        if (userRepository.existsByPhone(user.getPhone())) {
            throw new RuntimeException("Phone number" + user.getPhone() + "already exists");
        }
        user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        log.info("User created successfully with ID: {}", savedUser.getUserId());
        return savedUser;
    }

    //Get user by phone
    @Transactional
    public User getUserByPhone(String phone) {
        log.info("Get user with phone number: {}", phone);
        User user = userRepository.findByPhone(phone);
        if (user == null) {
            throw new RuntimeException("User with phone " + phone + " not found");
        }
        return user;
    }

    //Get user by last 4 phone
    public List<User> getUserByLastPhone4(String lastPhone) {
        log.info("Get user with phone number: {}", lastPhone);
        List<User> user=userRepository.findByPhone4(lastPhone);
        if(user.isEmpty())
        {
            log.warn("User with phone {} not found", lastPhone);
        }
        return user;
    }

    //Get all users
    @Transactional
    public List<User> getAllUsers() {
        log.info("Get all users");
        return userRepository.findAll();
    }

    //Get users by role
    @Transactional
    public List<User> getAllUserByRole(User.Role role)
    {
        log.info("Get all users by role");
        return userRepository.findByRole(role);
    }

    @Transactional
    public User getUserById(String userId) {
        log.info("Get user by ID: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User " + userId+ " not found"));
    }
@Transactional
    public User updateUser(String userId, UpdateUserRequest request)
    {
        log.info("Update user with ID: {}", userId);
        User existingUser = getUserById(userId);
        if(request.getName()!=null)
        {
            existingUser.setName(request.getName());
        }
        if(request.getPhone()!=null)
        {
            existingUser.setPhone(request.getPhone());
        }
        if(request.getPassword()!=null)
        {
            existingUser.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
        }

        User updateUser  = userRepository.save(existingUser);
        log.info("User updated successfully with ID: {}", updateUser.getUserId());
        return updateUser;
    }
    //Delete user with phone
    @Transactional
    public void deleteUser(String phone) {
        log.info("Delete user with ID: {}", phone);
        if(!userRepository.existsByPhone(phone))
        {
            throw new RuntimeException("Phone " + phone + " not found");


        }userRepository.deleteByPhone(phone);
        log.info("User was deleted successfully");
    }

    @Transactional
    public User authenticateUser(String phone,String password) {
        log.info("Authenticate user with phone: {}", phone);
        User user = getUserByPhone(phone);
        if(!bCryptPasswordEncoder.matches(password,user.getPassword()))
        throw new RuntimeException("Wrong password");
        log.info("User authenticated successfully: {}",phone);
        return user;
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request)
    {
        if(otpService.verifyOtp(request.getPhone(),request.getOtp()))
        {
            throw new RuntimeException("Invalid OTP");
        }
        User user = getUserByPhone(request.getPhone());
        user.setPassword(bCryptPasswordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }
    //Change password
//    @Transactional
//    public void changePassword(String phone,String oldPassword, String newPassword) {
//        log.info("Change password with phone: {}", phone);
//        User user= getUserByPhone(phone);
//    if(!bCryptPasswordEncoder.matches(oldPassword,user.getPassword()))
//    {
//        throw new RuntimeException("Old password is wrong");
//
//    }
//    user.setPassword(bCryptPasswordEncoder.encode(newPassword));
//    userRepository.save(user);
//    log.info("Password changed successfully");
//    }

    public User findByPhone(String phoneNumber) {
        log.info("Find user by phone: {}",phoneNumber);
        if(phoneNumber == null)
        {
            throw new RuntimeException("Phone number is null");

        }
        return userRepository.findByPhone(phoneNumber);
    }
}

