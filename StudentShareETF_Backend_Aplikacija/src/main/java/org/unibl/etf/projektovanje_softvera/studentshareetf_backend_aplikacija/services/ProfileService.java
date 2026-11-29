package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services;

import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.enums.Modul;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.enums.TipAkcije;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.StudentResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.UpdateProfileInfoRequest;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.UserResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.exceptions.PasswordNotFoundException;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.exceptions.UserNotFoundException;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.generics.UserHolder;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Student;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.User;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories.StudentRepository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories.UserRepository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.UpdateStudentProfileInfoRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final AuditLogService auditLogService;

    public UserHolder<?> getProfile(String username) throws UserNotFoundException{
        Optional<User> u = userRepository.findByUsername(username);

        if(u.isPresent()){
            User user = u.get();
            Optional<Student> s = studentRepository.findByUser(user);
            if(s.isPresent()){
                Student student = s.get();
                StudentResponse studentResponse = new StudentResponse(user.getUserId(), user.getName(), user.getSurname(), user.getUsername(),
                        user.getRole(), user.isActive(), student.getEmail(), student.getStudyProgram(), student.getMajor(),
                        student.getStudyYear());
                UserHolder<StudentResponse> userHolder = new UserHolder<>(studentResponse);
                return userHolder;
            }
            else {
                UserResponse  userResponse = new UserResponse(user.getUserId(), user.getName(), user.getSurname(), user.getUsername(),
                        user.getRole(), user.isActive());
                UserHolder<UserResponse> userHolder = new UserHolder<>(userResponse);
                return userHolder;
            }
        }
        else {
            throw new UserNotFoundException(username);
        }
    }

    @Transactional
    public User updateStudentPersonalInfo(String username, UpdateStudentProfileInfoRequest request) {

        StudentService.provjeriGodinuStudija(request.getStudyYear());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));

        Student student = studentRepository.findById(user.getUserId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        String staroIme = user.getUsername();
        user.setUsername(request.getUsername());

        student.setStudyProgram(request.getStudyProgram());
        student.setMajor(request.getMajor());
        student.setStudyYear(request.getStudyYear());

        userRepository.save(user);
        studentRepository.save(student);

        auditLogService.log(user, TipAkcije.IZMJENA_PROFILA, Modul.PROFIL, "KORISNIK", user.getUserId(),
                "Korisnik \"" + staroIme + "\" je izmijenio profil"
                        + (staroIme.equals(user.getUsername()) ? "" : " (novo korisničko ime: \"" + user.getUsername() + "\")")
                        + "; studijski program: " + request.getStudyProgram() + ", smjer: " + request.getMajor()
                        + ", godina studija: " + (request.getStudyYear() != null ? request.getStudyYear() : "nije uneseno") + ".");

        return user;
    }

    @Transactional
    public String requestEmailChange(String username, String newEmail) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Korisnik nije pronađen."));

        studentRepository.findByEmail(newEmail).ifPresent(s -> {
            throw new RuntimeException("Email je već zauzet!");
        });

        Student student = studentRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Student nije pronađen."));

        student.setPendingEmail(newEmail);
        String token = UUID.randomUUID().toString();
        student.setVerificationToken(token);
        studentRepository.save(student);
        emailService.sendChangeEmail(newEmail, token);

        // Adresa se namjerno ne upisuje u log; promjena važi tek nakon potvrde (VERIFIKACIJA_EMAILA).
        auditLogService.log(user, TipAkcije.IZMJENA_PROFILA, Modul.PROFIL, "KORISNIK", user.getUserId(),
                "Korisnik \"" + user.getUsername() + "\" je zatražio promjenu email adrese (čeka potvrdu na novoj adresi).");

        return token;
    }

    @Transactional
    public void changePassword(String username, String oldPassword, String newPassword) throws UserNotFoundException, PasswordNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException());

        if(passwordEncoder.matches(oldPassword, user.getPassword())){
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
            auditLogService.log(user, TipAkcije.PROMJENA_LOZINKE, Modul.PROFIL, "KORISNIK", user.getUserId(),
                    "Korisnik \"" + user.getUsername() + "\" je promijenio lozinku na profilu.");
        }else{
            throw new PasswordNotFoundException();
        }
    }

    @Transactional
    public User updatePersonalInfo(String username, UpdateProfileInfoRequest request) throws UserNotFoundException {
        User user = userService.getUserByUsername(username);
        String staroIme = user.getUsername();
        if(!(user.getUsername().equals(request.getUsername()))){
            user.setUsername(request.getUsername());
        }
        if(!(user.getName().equals(request.getFirstName()))){
            user.setName(request.getFirstName());
        }
        if(!(user.getSurname().equals(request.getLastName()))){
            user.setSurname(request.getLastName());
        }
        userRepository.save(user);
        auditLogService.log(user, TipAkcije.IZMJENA_PROFILA, Modul.PROFIL, "KORISNIK", user.getUserId(),
                "Korisnik \"" + staroIme + "\" je izmijenio lične podatke"
                        + (staroIme.equals(user.getUsername()) ? "" : " (novo korisničko ime: \"" + user.getUsername() + "\")") + ".");
        return user;
    }
}
