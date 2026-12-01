package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ModeratorMaterialStatResponse {
    private Integer moderatorId;
    private String moderator;
    private String username;
    private long processed;
    private long approved;
    private long rejected;
    private Long averageProcessingSeconds;
}
