package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.controllers.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.MaterialRequestsStatisticsResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.ParticipationStatisticsResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.StudentStatisticsResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services.StudentMaterialStatisticsService;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
public class StudentMaterialStatisticsController {

    private final StudentMaterialStatisticsService statisticsService;

    @GetMapping("/students")
    public StudentStatisticsResponse students(
            @RequestParam(name = "samoAktivni", defaultValue = "false") boolean samoAktivni) {
        return statisticsService.studenti(samoAktivni);
    }

    @GetMapping("/material-requests")
    public MaterialRequestsStatisticsResponse materialRequests(
            @RequestParam(name = "od", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datumDo) {
        return statisticsService.zahtjeviZaMaterijale(pocetak(od), kraj(datumDo));
    }

    @GetMapping("/participation")
    public ParticipationStatisticsResponse participation(
            @RequestParam(name = "od", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate od,
            @RequestParam(name = "do", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate datumDo,
            @RequestParam(name = "samoOdobreni", defaultValue = "true") boolean samoOdobreni,
            @RequestParam(name = "samoAktivni", defaultValue = "true") boolean samoAktivni) {
        return statisticsService.ucesce(pocetak(od), kraj(datumDo), samoOdobreni, samoAktivni);
    }

    private LocalDate pocetak(LocalDate od) { return od != null ? od : LocalDate.of(2000, 1, 1); }

    private LocalDate kraj(LocalDate datumDo) { return datumDo != null ? datumDo : LocalDate.now(); }
}
