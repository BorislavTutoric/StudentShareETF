package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterialRequestsStatisticsResponse {
    private long total;
    private long approved;
    private long rejected;
    private long pending;
    private Long averageProcessingSeconds;
    private long processedWithDate;
    private List<ModeratorMaterialStatResponse> moderators;
    private List<MaterialRequestsMonthResponse> months;
}
