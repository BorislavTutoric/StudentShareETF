package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.*;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Student;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories.MaterialRepository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories.StudentRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class StudentMaterialStatisticsService {

    private final StudentRepository studentRepository;
    private final MaterialRepository materialRepository;

    private double zaokruzi(double v) { return Math.round(v * 10) / 10.0; }

    private double postotak(long dio, long cijelo) { return cijelo == 0 ? 0 : zaokruzi(100.0 * dio / cijelo); }

    private long broj(Number n) { return n == null ? 0 : n.longValue(); }

    private Long sekunde(Number n) { return n == null ? null : Math.round(n.doubleValue()); }

    private String godina(Student s) { return s.getStudyYear() == null ? null : String.valueOf(s.getStudyYear()); }

    @Transactional(readOnly = true)
    public StudentStatisticsResponse studenti(boolean samoAktivni) {
        List<Student> studenti = studentRepository.studentiZaStatistiku(samoAktivni);
        long ukupno = studenti.size();

        return new StudentStatisticsResponse(
                ukupno,
                prebroji(studenti, this::godina, ukupno, true),
                prebroji(studenti, Student::getMajor, ukupno, false),
                prebroji(studenti, Student::getStudyProgram, ukupno, false));
    }

    private List<CountStatResponse> prebroji(List<Student> studenti, Function<Student, String> kljuc,
                                             long ukupno, boolean poKljucu) {
        Map<String, Long> brojevi = new HashMap<>();
        for (Student s : studenti) {
            brojevi.merge(kljuc.apply(s), 1L, Long::sum);
        }
        List<CountStatResponse> rezultat = new ArrayList<>();
        brojevi.forEach((naziv, n) -> rezultat.add(new CountStatResponse(naziv, n, postotak(n, ukupno))));
        rezultat.sort(poKljucu
                ? Comparator.comparing(CountStatResponse::getName, Comparator.nullsLast(Comparator.naturalOrder()))
                : Comparator.comparingLong(CountStatResponse::getCount).reversed()
                        .thenComparing(CountStatResponse::getName, Comparator.nullsLast(Comparator.naturalOrder())));
        return rezultat;
    }

    @Transactional(readOnly = true)
    public MaterialRequestsStatisticsResponse zahtjeviZaMaterijale(LocalDate od, LocalDate dop) {
        LocalDateTime pocetak = od.atStartOfDay();
        LocalDateTime krajIskljucivo = dop.plusDays(1).atStartOfDay();

        var sazetak = materialRepository.sazetakZahtjeva(pocetak, krajIskljucivo);
        var vrijeme = materialRepository.prosjecnoVrijemeObrade(pocetak, krajIskljucivo);

        List<ModeratorMaterialStatResponse> moderatori = materialRepository.statistikaPoModeratoru(pocetak, krajIskljucivo)
                .stream()
                .map(r -> new ModeratorMaterialStatResponse(
                        r.getModeratorId().intValue(),
                        r.getIme() + " " + r.getPrezime(),
                        r.getKorisnickoIme(),
                        broj(r.getObradio()),
                        broj(r.getOdobrio()),
                        broj(r.getOdbio()),
                        sekunde(r.getProsjekSekundi())))
                .toList();

        List<MaterialRequestsMonthResponse> mjeseci = materialRepository.zahtjeviPoMjesecima(pocetak, krajIskljucivo)
                .stream()
                .map(r -> new MaterialRequestsMonthResponse(
                        r.getMjesec(), broj(r.getOdobreno()), broj(r.getOdbijeno()), broj(r.getNaCekanju())))
                .toList();

        return new MaterialRequestsStatisticsResponse(
                broj(sazetak.getUkupno()),
                broj(sazetak.getOdobreno()),
                broj(sazetak.getOdbijeno()),
                broj(sazetak.getNaCekanju()),
                sekunde(vrijeme.getProsjekSekundi()),
                broj(vrijeme.getBroj()),
                moderatori,
                mjeseci);
    }

    @Transactional(readOnly = true)
    public ParticipationStatisticsResponse ucesce(LocalDate od, LocalDate dop, boolean samoOdobreni, boolean samoAktivni) {
        List<Student> osnovica = studentRepository.studentiZaStatistiku(samoAktivni);
        Set<Integer> postavili = new HashSet<>(materialRepository.studentiKojiSuPostavili(
                od.atStartOfDay(), dop.plusDays(1).atStartOfDay(), samoOdobreni));

        long ucesnici = osnovica.stream().filter(s -> postavili.contains(s.getUserId())).count();

        return new ParticipationStatisticsResponse(
                osnovica.size(),
                ucesnici,
                postotak(ucesnici, osnovica.size()),
                samoOdobreni,
                samoAktivni,
                ucescePoGrupi(osnovica, postavili, Student::getMajor, false),
                ucescePoGrupi(osnovica, postavili, this::godina, true));
    }

    private List<ParticipationGroupResponse> ucescePoGrupi(List<Student> osnovica, Set<Integer> postavili,
                                                           Function<Student, String> kljuc, boolean poKljucu) {
        Map<String, long[]> grupe = new HashMap<>();
        for (Student s : osnovica) {
            long[] g = grupe.computeIfAbsent(kljuc.apply(s), k -> new long[2]);
            g[0]++;
            if (postavili.contains(s.getUserId())) g[1]++;
        }
        List<ParticipationGroupResponse> rezultat = new ArrayList<>();
        grupe.forEach((naziv, g) -> rezultat.add(new ParticipationGroupResponse(naziv, g[0], g[1], postotak(g[1], g[0]))));
        rezultat.sort(poKljucu
                ? Comparator.comparing(ParticipationGroupResponse::getName, Comparator.nullsLast(Comparator.naturalOrder()))
                : Comparator.comparingDouble(ParticipationGroupResponse::getPercentage).reversed()
                        .thenComparing(ParticipationGroupResponse::getName, Comparator.nullsLast(Comparator.naturalOrder())));
        return rezultat;
    }
}
