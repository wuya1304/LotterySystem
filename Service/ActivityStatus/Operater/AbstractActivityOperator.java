package com.springboot.lotterysystem.Service.ActivityStatus.Operater;

import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;

public abstract class AbstractActivityOperator {
    /**
     * 控制处理顺序
     * @return
     */
    public abstract Integer sequence();

    /**
     * 是否需要转换
     * @param convertActivityStatusDTO
     * @return
     */
    public abstract Boolean needConvert(ConvertActivityStatusDTO convertActivityStatusDTO);

    /**
     * 转换状态方法
     * @param convertActivityStatusDTO
     * @return 成功返回true
     */
    public abstract Boolean convert(ConvertActivityStatusDTO convertActivityStatusDTO);
}
