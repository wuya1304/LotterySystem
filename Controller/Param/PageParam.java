package com.springboot.lotterysystem.Controller.Param;

import lombok.Data;

@Data
public class PageParam {
    //当前页 默认第一页
    private Integer currentPage = 1;
    //一页有多少数据 默认一页10个
    private Integer pageSize = 10;
    public Integer offset(){
        return (currentPage - 1) * pageSize;
    }
}
