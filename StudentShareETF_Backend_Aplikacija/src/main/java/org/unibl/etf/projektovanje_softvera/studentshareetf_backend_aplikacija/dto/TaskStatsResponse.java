package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto;

import java.util.List;

public record TaskStatsResponse(
        long ukupno,
        long obavljene,
        long propustene,
        long naCekanju,
        Double procenatUspjesnosti,
        List<Mjesec> poMjesecima
) {
    public record Mjesec(String mjesec, long obavljene, long propustene, long naCekanju) {}
}
