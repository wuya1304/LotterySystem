package com.springboot.lotterysystem.Service;

import com.springboot.lotterysystem.Controller.Param.CreateActivityParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Service.DTO.ActivityDTO;
import com.springboot.lotterysystem.Service.DTO.ActivityDetailDTO;
import com.springboot.lotterysystem.Service.DTO.CreateActivityDTO;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;

public interface ActivityService {

    CreateActivityDTO createActivity(CreateActivityParam param);

    PageListDTO<ActivityDTO> getActivityList(PageParam param);

    ActivityDetailDTO getActivityDetail(Long id);

    void cacheActivity(Long id);
}
