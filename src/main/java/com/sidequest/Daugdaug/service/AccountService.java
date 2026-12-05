package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.Profile;
import com.sidequest.Daugdaug.entity.StudentVerification;
import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.entity.VerificationEnums.VerificationStatus;
import com.sidequest.Daugdaug.repository.ProfileRepository;
import com.sidequest.Daugdaug.repository.StudentVerificationRepository;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.ConflictException;
import com.sidequest.common.web.NotFoundException;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional (readOnly = true)
public class AccountService {
    private static final String SESSION_USER_ID = "userId";

    private final UsersRepository usersRepository;
    private final ProfileRepository profileRepository;
    private final StudentVerificationRepository studentVerificationRepository;
    private final PasswordEncoder passwordEncoder;

    //CRUD Functions
    public Users getUserById(int id) {
        return usersRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public Users getUserByEmail(String email){
        return usersRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Email not found"));
    }

    public List<Users> getAllUsers(){
        return usersRepository.findAll();
    }

    @Transactional
    public Users updateUser(int id, String fullName, String prefferedLocation){
        Users users = usersRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        if(fullName == null || fullName.isBlank()){
            throw new BadRequestException("Full name required");
        }

        users.setFullName(fullName);
        users.setPreferredLocation(prefferedLocation);

        return usersRepository.save(users);
    }

    @Transactional
    public void deleteUser(int id){
        Users users = usersRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));

        usersRepository.delete(users);
    }

    //Non-Crud Functions
    @Transactional
    public Users register(String email, String password, String fullName, String idPhotoUrl) {
        if (email == null || !email.trim().toLowerCase().endsWith("@cit.edu")) {
            throw new BadRequestException("Email must end with @cit.edu");
        }
        String normalizedEmail = email.trim().toLowerCase();
        if (usersRepository.existsByEmail(normalizedEmail)) {
            throw new ConflictException("An account with this email already exists");
        }
        if (password == null || password.isBlank()) {
            throw new BadRequestException("Password is required");
        }
        if (fullName == null || fullName.isBlank()) {
            throw new BadRequestException("Full name is required");
        }
        if (idPhotoUrl == null || idPhotoUrl.isBlank()) {
            throw new BadRequestException("Student ID photo is required");
        }

        Users user = new Users();
        user.setEmail(normalizedEmail);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName.trim());
        user.setStatus(Status.PENDING);
        Users savedUser = usersRepository.save(user);

        Profile profile = new Profile();
        profile.setUsers(savedUser);
        profileRepository.save(profile);

        StudentVerification verification = new StudentVerification();
        verification.setUsers(savedUser);
        verification.setIdPhotoUrl(idPhotoUrl.trim());
        verification.setStatus(VerificationStatus.PENDING);
        verification.setSubmittedAt(LocalDateTime.now());
        studentVerificationRepository.save(verification);
        return savedUser;
    }

    public Users login(String email, String password, HttpSession session) {
        if (email == null || password == null) {
            throw new BadRequestException("Email and password are required");
        }
        Users user = usersRepository.findByEmail(email.trim().toLowerCase())
                .orElseThrow(() -> new BadRequestException("Invalid email or password"));
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadRequestException("Invalid email or password");
        }

        switch (user.getStatus()) {
            case PENDING -> throw new BadRequestException("Your student ID is pending approval");
            case SUSPENDED -> throw new BadRequestException("Your account is suspended");
            case BANNED -> throw new BadRequestException("Your account is banned");
            case INACTIVE -> throw new BadRequestException("Your account is inactive");
            case ACTIVE -> { }
        }
        session.setAttribute(SESSION_USER_ID, user.getId());
        return user;
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }
}
