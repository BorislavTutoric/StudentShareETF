package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Material;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Student;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Subject;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Integer> {

    List<Material> findBySubjectAndApproved(Subject subject, Boolean approved);

    Optional<Material> findByMaterialId(Integer integer);

    @Query("""
        SELECT m
        FROM SavedMaterial sm
        JOIN sm.material m
        WHERE sm.student = :student
        AND m.subject = :subject
    """)
    List<Material> findSavedMaterialsByStudentAndSubject(@Param("student") Student student, @Param("subject") Subject subject
    );

    List<Material> findByApprovedFalseAndModeratorIsNull();

    Page<Material> findBySubjectAndApprovedTrueAndCategory(Subject subject, String category, Pageable pageable);

    @Query("""
        SELECT m.category, COUNT(m)
        FROM Material m
        WHERE m.subject = :subject
        AND m.approved = true
        GROUP BY m.category
    """)
    List<Object[]> countApprovedBySubjectGroupByCategory(@Param("subject") Subject subject);

    interface ZahtjeviSazetak { Long getUkupno(); Long getOdobreno(); Long getOdbijeno(); Long getNaCekanju(); }

    @Query("""
        SELECT COUNT(m) AS ukupno,
               SUM(CASE WHEN m.approved = true THEN 1 ELSE 0 END) AS odobreno,
               SUM(CASE WHEN m.rejected = true THEN 1 ELSE 0 END) AS odbijeno,
               SUM(CASE WHEN m.approved = false AND m.moderator IS NULL THEN 1 ELSE 0 END) AS naCekanju
        FROM Material m
        WHERE m.date >= :od AND m.date < :doIskljucivo
    """)
    ZahtjeviSazetak sazetakZahtjeva(@Param("od") LocalDateTime od, @Param("doIskljucivo") LocalDateTime doIskljucivo);

    interface VrijemeObrade { Number getProsjekSekundi(); Number getBroj(); }

    @Query(value = """
        SELECT AVG(TIMESTAMPDIFF(SECOND, m.DatumPostavljanja, m.DatumObrade)) AS prosjekSekundi,
               COUNT(*) AS broj
        FROM MATERIJAL m
        WHERE m.DatumObrade IS NOT NULL
          AND m.DatumPostavljanja >= :od AND m.DatumPostavljanja < :doIskljucivo
        """, nativeQuery = true)
    VrijemeObrade prosjecnoVrijemeObrade(@Param("od") LocalDateTime od, @Param("doIskljucivo") LocalDateTime doIskljucivo);

    interface ModeratorStat {
        Number getModeratorId(); String getIme(); String getPrezime(); String getKorisnickoIme();
        Number getObradio(); Number getOdobrio(); Number getOdbio(); Number getProsjekSekundi();
    }

    @Query(value = """
        SELECT k.KorisnikId AS moderatorId, k.Ime AS ime, k.Prezime AS prezime, k.KorisnickoIme AS korisnickoIme,
               COUNT(*) AS obradio,
               SUM(CASE WHEN m.Odobren = 1 THEN 1 ELSE 0 END) AS odobrio,
               SUM(CASE WHEN m.Odbijen = 1 THEN 1 ELSE 0 END) AS odbio,
               AVG(TIMESTAMPDIFF(SECOND, m.DatumPostavljanja, m.DatumObrade)) AS prosjekSekundi
        FROM MATERIJAL m
        JOIN KORISNIK k ON k.KorisnikId = m.ModeratorId
        WHERE m.DatumPostavljanja >= :od AND m.DatumPostavljanja < :doIskljucivo
        GROUP BY k.KorisnikId, k.Ime, k.Prezime, k.KorisnickoIme
        ORDER BY obradio DESC
        """, nativeQuery = true)
    List<ModeratorStat> statistikaPoModeratoru(@Param("od") LocalDateTime od, @Param("doIskljucivo") LocalDateTime doIskljucivo);

    interface MjesecZahtjevi { String getMjesec(); Number getOdobreno(); Number getOdbijeno(); Number getNaCekanju(); }

    @Query(value = """
        SELECT DATE_FORMAT(m.DatumPostavljanja, '%Y-%m') AS mjesec,
               SUM(CASE WHEN m.Odobren = 1 THEN 1 ELSE 0 END) AS odobreno,
               SUM(CASE WHEN m.Odbijen = 1 THEN 1 ELSE 0 END) AS odbijeno,
               SUM(CASE WHEN m.Odobren = 0 AND m.ModeratorId IS NULL THEN 1 ELSE 0 END) AS naCekanju
        FROM MATERIJAL m
        WHERE m.DatumPostavljanja >= :od AND m.DatumPostavljanja < :doIskljucivo
        GROUP BY DATE_FORMAT(m.DatumPostavljanja, '%Y-%m')
        ORDER BY mjesec
        """, nativeQuery = true)
    List<MjesecZahtjevi> zahtjeviPoMjesecima(@Param("od") LocalDateTime od, @Param("doIskljucivo") LocalDateTime doIskljucivo);

    @Query("""
        SELECT DISTINCT m.student.userId
        FROM Material m
        WHERE m.date >= :od AND m.date < :doIskljucivo
          AND (:samoOdobreni = false OR m.approved = true)
    """)
    List<Integer> studentiKojiSuPostavili(@Param("od") LocalDateTime od,
                                          @Param("doIskljucivo") LocalDateTime doIskljucivo,
                                          @Param("samoOdobreni") boolean samoOdobreni);
}
