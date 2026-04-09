package com.springboot.lotterysystem.Controller;

import com.springboot.lotterysystem.Common.ErrorCode.ControllerErrorCode;
import com.springboot.lotterysystem.Common.Exception.ControllerException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.pojo.CommonResult;
import com.springboot.lotterysystem.Controller.Param.CreateActivityParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Controller.Result.CreateActivityResult;
import com.springboot.lotterysystem.Controller.Result.GetActivityDetailResult;
import com.springboot.lotterysystem.Controller.Result.GetActivityListResult;
import com.springboot.lotterysystem.Service.ActivityService;
import com.springboot.lotterysystem.Service.DTO.ActivityDTO;
import com.springboot.lotterysystem.Service.DTO.ActivityDetailDTO;
import com.springboot.lotterysystem.Service.DTO.CreateActivityDTO;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Comparator;

@RestController
@RequestMapping("/activity")
public class ActivityController {
    private static final Logger logger = LoggerFactory.getLogger(ActivityController.class);
    @Autowired
    private ActivityService activityService;

    @RequestMapping("/create")
    public CommonResult<CreateActivityResult> createActivity(@Validated @RequestBody CreateActivityParam param){
        logger.info("创建活动 ActivityController createActivity:param={}", JacksonUtil.writeValueAsString(param));
        CreateActivityDTO activityDTO = activityService.createActivity(param);
        return CommonResult.success(
                convertToCreateActivityResult(activityDTO));
    }

    @RequestMapping("/getActivityList")
    public CommonResult<GetActivityListResult> getActivityList(PageParam param){
        logger.info("获取活动列表 ActivityController getActivityList:param={}", JacksonUtil.writeValueAsString(param));
        return CommonResult.success(
                convertToGetActivityListResult(
                        activityService.getActivityList(param)));
    }

    @RequestMapping("/getActivityDetail")
    public CommonResult<GetActivityDetailResult> getActivityDetail(Long activityId) {
        logger.info("获取活动详细信息 ActivityController getActivityDetail:id={}", activityId);
        return CommonResult.success(
                convertToGetActivityDetailResult(
                        activityService.getActivityDetail(activityId)));
    }

    private GetActivityDetailResult convertToGetActivityDetailResult(ActivityDetailDTO activityDetail) {
        if (activityDetail == null) {
            throw new ControllerException(ControllerErrorCode.GET_ACTIVITY_DETAIL_ERROR);
        }
        GetActivityDetailResult getActivityDetailResult = new GetActivityDetailResult();
        getActivityDetailResult.setActivityId(activityDetail.getActivityId());
        getActivityDetailResult.setActivityName(activityDetail.getActivityName());
        getActivityDetailResult.setDesc(activityDetail.getDesc());
        getActivityDetailResult.setValid(activityDetail.valid());
        //奖品列表 先一后二再三
        getActivityDetailResult.setPrizes(
                activityDetail.getPrizeDTOList().stream()
                        //根据奖品等级排序
                        .sorted(Comparator.comparingInt(prizeDTO -> prizeDTO.getStatus().getCode()))
                        .map(prizeDTO -> {
                            GetActivityDetailResult.Prize prize = new GetActivityDetailResult.Prize();
                            prize.setPrizeId(prizeDTO.getId());
                            prize.setName(prizeDTO.getName());
                            prize.setDescription(prizeDTO.getDescription());
                            prize.setPrice(prizeDTO.getPrice());
                            prize.setImageUrl(prizeDTO.getImageUrl());
                            prize.setPrizeTierName(prizeDTO.getTiers().getMessage());
                            prize.setPrizeAmount(prizeDTO.getPrizeAmount());
                            prize.setValid(prizeDTO.valid());
                            return prize;
                        }).toList()
        );
        getActivityDetailResult.setUsers(
                activityDetail.getUserDTOList().stream()
                        .map(userDTO -> {
                            GetActivityDetailResult.User user = new GetActivityDetailResult.User();
                            user.setUserId(userDTO.getUserId());
                            user.setUserName(userDTO.getUserName());
                            user.setValid(userDTO.valid());
                            return user;
                        }).toList()
        );
        return getActivityDetailResult;
    }

    private GetActivityListResult convertToGetActivityListResult(PageListDTO<ActivityDTO> activityListDTO) {
        if (activityListDTO == null){
            throw new ControllerException(ControllerErrorCode.GET_ACTIVITY_LIST_ERROR);
        }
        GetActivityListResult result = new GetActivityListResult();
        result.setTotal(activityListDTO.getTotal());
        result.setRecords(
                activityListDTO.getRecords().stream()
                        .map(activityDTO -> {
                            GetActivityListResult.ActivityInfo activityInfo = new GetActivityListResult.ActivityInfo();
                            activityInfo.setActivityId(activityDTO.getId());
                            activityInfo.setActivityName(activityDTO.getActivityName());
                            activityInfo.setDescription(activityDTO.getDescription());
                            activityInfo.setValid(activityDTO.valid());
                            return activityInfo;
                        }).toList()
        );
        return result;
    }

    private CreateActivityResult convertToCreateActivityResult(CreateActivityDTO activityDTO) {
        if (activityDTO == null) {
            throw new ControllerException(ControllerErrorCode.CREATE_ACTIVITY_ERROR);
        }
        CreateActivityResult activityResult = new CreateActivityResult();
        activityResult.setActivityId(activityDTO.getActivityId());
        return activityResult;
    }
}
