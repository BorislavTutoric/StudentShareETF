package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StudentStatisticsResponse {
    private long totalStudents;
    private List<CountStatResponse> byYear;
    private List<CountStatResponse> byMajor;
    private List<CountStatResponse> byStudyProgram;
}
