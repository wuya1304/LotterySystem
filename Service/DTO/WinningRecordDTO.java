package com.springboot.lotterysystem.Service.DTO;

import com.springboot.lotterysystem.Service.Enum.ActivityPrizeTiersEnum;
import lombok.Data;
import java.util.Date;

@Data
public class WinningRecordDTO {
    private Long winnerId;
    private String winnerName;
    private String prizeName;
    private ActivityPrizeTiersEnum prizeTier;
    private Date winningTime;
}
