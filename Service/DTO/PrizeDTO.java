package com.springboot.lotterysystem.Service.DTO;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class PrizeDTO {
    private Long id;
    private String name;
    private String description;
    //价格
    private BigDecimal price;
    private String imageUrl;
}
