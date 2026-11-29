package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Student;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.User;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {
    Optional<Student> findByVerificationToken(String verificationToken);

    Optional<Student> findByUser(User user);

    Optional<Student> findByEmail(String email);

    @EntityGraph(attributePaths = "user")
    @Query("""
        SELECT s FROM Student s JOIN s.user u
        WHERE u.role = 'STUDENT'
          AND (:samoAktivni = false OR (s.verified = true AND u.active = true))
    """)
    List<Student> studentiZaStatistiku(@Param("samoAktivni") boolean samoAktivni);
}
