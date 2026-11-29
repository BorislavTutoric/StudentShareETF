package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParticipationStatisticsResponse {
    private long totalStudents;
    private long participants;
    private double percentage;
    private boolean onlyApproved;
    private boolean onlyActive;
    private List<ParticipationGroupResponse> byMajor;
    private List<ParticipationGroupResponse> byYear;
}
