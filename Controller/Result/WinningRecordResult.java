package com.springboot.lotterysystem.Controller.Result;

import lombok.Data;

import java.util.Date;

@Data
public class WinningRecordResult {
    private Long winnerId;
    private String winnerName;
    private String prizeName;
    private String prizeTier;
    private Date winningTime;
}
