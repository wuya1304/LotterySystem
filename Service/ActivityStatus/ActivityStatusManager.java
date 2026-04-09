package com.springboot.lotterysystem.Service.ActivityStatus;

import com.springboot.lotterysystem.Service.DTO.ConvertActivityStatusDTO;

public interface ActivityStatusManager {
    /**
     * 处理活动相关状态转换
     */
    void handlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO);

    void rollbackHandlerEvent(ConvertActivityStatusDTO convertActivityStatusDTO);
}
