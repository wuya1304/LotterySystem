package com.springboot.lotterysystem.Service.Impl;

import com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Common.Utils.JacksonUtil;
import com.springboot.lotterysystem.Common.Utils.RedisUtil;
import com.springboot.lotterysystem.Controller.Param.CreateActivityParam;
import com.springboot.lotterysystem.Controller.Param.CreatePrizeByActivityParam;
import com.springboot.lotterysystem.Controller.Param.CreateUserByActivityParam;
import com.springboot.lotterysystem.Controller.Param.PageParam;
import com.springboot.lotterysystem.Dao.DataObject.ActivityDO;
import com.springboot.lotterysystem.Dao.DataObject.ActivityPrizeDO;
import com.springboot.lotterysystem.Dao.DataObject.ActivityUserDO;
import com.springboot.lotterysystem.Dao.DataObject.PrizeDO;
import com.springboot.lotterysystem.Dao.Mapper.*;
import com.springboot.lotterysystem.Service.ActivityService;
import com.springboot.lotterysystem.Service.DTO.ActivityDTO;
import com.springboot.lotterysystem.Service.DTO.ActivityDetailDTO;
import com.springboot.lotterysystem.Service.DTO.CreateActivityDTO;
import com.springboot.lotterysystem.Service.DTO.PageListDTO;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityPrizeTiersEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityStatusEnum;
import com.springboot.lotterysystem.Service.Enum.ActivityUserStatusEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {
    //活动缓存前缀
    private final String ACTIVITY_PREFIX = "ACTIVITY";
    //缓存3天
    private final Long ACTIVITY_TIME_OUT = 259200L;
    private static final Logger logger = LoggerFactory.getLogger(ActivityServiceImpl.class);

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private PrizeMapper prizeMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityPrizeMapper activityPrizeMapper;
    @Autowired
    private ActivityUserMapper activityUserMapper;
    @Autowired
    private RedisUtil redisUtil;



    @Override
    //本地事务
    @Transactional(rollbackFor = Exception.class)
    public CreateActivityDTO createActivity(CreateActivityParam param) {
        //校验活动相关信息 人员id是否存在 奖品id是否存在
        checkActivityInfo(param);
        //将活动信息存储到活动表
        ActivityDO activityDO = new ActivityDO();
        activityDO.setActivityName(param.getActivityName());
        activityDO.setDescription(param.getDescription());
        activityDO.setStatus(ActivityStatusEnum.RUNNING.name());
        activityMapper.insert(activityDO);
        //将活动关联奖品信息保存到活动奖品关联表中
        List<CreatePrizeByActivityParam> prizeParams = param.getActivityPrizeList();
        List<ActivityPrizeDO> activityPrizeDOList = prizeParams.stream()
                .map(prizeParam -> {
                    ActivityPrizeDO activityPrizeDO = new ActivityPrizeDO();
                    activityPrizeDO.setActivityId(activityDO.getId());
                    activityPrizeDO.setPrizeId(prizeParam.getPrizeId());
                    activityPrizeDO.setPrizeAmount(prizeParam.getPrizeAmount());
                    activityPrizeDO.setPrizeTiers(prizeParam.getPrizeTiers());
                    activityPrizeDO.setStatus(ActivityPrizeStatusEnum.INIT.name());
                    return activityPrizeDO;
                }).toList();
        activityPrizeMapper.batchInsert(activityPrizeDOList);
        //将活动关联人员信息保存到活动人员关联表中
        List<CreateUserByActivityParam> userParams = param.getActivityUserList();
        List<ActivityUserDO> activityUserDOList = userParams.stream()
                .map(userParam ->{
                    ActivityUserDO activityUserDO = new ActivityUserDO();
                    activityUserDO.setActivityId(activityDO.getId());
                    activityUserDO.setUserId(userParam.getUserId());
                    activityUserDO.setUserName(userParam.getUserName());
                    activityUserDO.setStatus(ActivityUserStatusEnum.INIT.name());
                    return activityUserDO;
                }).toList();
        activityUserMapper.batchInsert(activityUserDOList);
        // 整合完整信息 存放redis
        // activityID : ActivityDetailDTO  活动＋奖品+人员
        //需要先获取奖品基本属性列表
        List<Long> prizeIds = param.getActivityPrizeList().stream()
                .map(CreatePrizeByActivityParam::getPrizeId)
                .distinct().toList();
        List<PrizeDO> prizeDOList = prizeMapper.selectByIds(prizeIds);
        ActivityDetailDTO detailDTO =
                convertToActivityDetailDTO(activityDO, activityUserDOList, activityPrizeDOList, prizeDOList);
        //缓存活动信息
        cacheActivity(detailDTO);
        //构造返回
        CreateActivityDTO activityDTO = new CreateActivityDTO();
        activityDTO.setActivityId(activityDO.getId());
        return activityDTO;
    }

    /**
     * 分页获取活动基本列表
     * @param param 页码信息
     */
    @Override
    public PageListDTO<ActivityDTO> getActivityList(PageParam param) {
        //获取总量
        int total = activityMapper.count();
        //获取当前页列表
        List<ActivityDO> activityDOList = activityMapper.selectActivityList(param.offset(),param.getPageSize());
        List<ActivityDTO> activityDTOList = activityDOList.stream()
                .map(activityDO -> {
                    ActivityDTO activityDTO = new ActivityDTO();
                    activityDTO.setId(activityDO.getId());
                    activityDTO.setActivityName(activityDO.getActivityName());
                    activityDTO.setDescription(activityDO.getDescription());
                    activityDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));
                    return activityDTO;
                }).toList();
        return new PageListDTO<>(total, activityDTOList);
    }

    /**
     * 获取活动详细信息
     * @param id 活动id
     * @return
     */
    @Override
    public ActivityDetailDTO getActivityDetail(Long id) {
        if (id == null){
            logger.warn("查询活动详细信息失败:id为空");
        }
        //查询redis,如果查到了,则返回
        ActivityDetailDTO activityFromCache = getActivityFromCache(id);
        if (activityFromCache != null){
            logger.info("查询活动详细信息成功:activityFromCache={}",JacksonUtil.writeValueAsString(activityFromCache));
            return activityFromCache;
        }
        //redis不存在 则查询数据库中的表
        //查询活动表
        ActivityDO activityDO = activityMapper.selectById(id);
        //活动奖品表
        List<ActivityPrizeDO> activityPrizeDOList = activityPrizeMapper.selectByActivityId(id);
        //活动人员表
        List<ActivityUserDO> activityUserDOList = activityUserMapper.selectByActivityId(id);
        //奖品表:用奖品idList 去数据库中查
        List<Long> prizeIds = activityPrizeDOList.stream().map(ActivityPrizeDO::getPrizeId).toList();
        List<PrizeDO> prizeDOList = prizeMapper.selectByIds(prizeIds);
        //整合表中的信息,存放redis
        ActivityDetailDTO detailDTO = convertToActivityDetailDTO(activityDO, activityUserDOList, activityPrizeDOList, prizeDOList);
        cacheActivity(detailDTO);
        return detailDTO;
    }

    /**
     * 缓存活动详细信息  先读取表数据 再缓存
     * @param activityId
     */
    @Override
    public void cacheActivity(Long activityId) {
        if (activityId == null){
            throw new ServiceException(ServiceErrorCode.CACHE_ACTIVITY_ID_IS_EMPTY);
        }
        //从数据库中获取最新信息
        //查询活动表
        ActivityDO activityDO = activityMapper.selectById(activityId);
        if (activityDO == null){
            logger.warn("要缓存的活动id有误");
            throw new ServiceException(ServiceErrorCode.ACTIVITY_ID_ERROR);
        }
        //活动奖品表
        List<ActivityPrizeDO> activityPrizeDOList = activityPrizeMapper.selectByActivityId(activityId);
        //活动人员表
        List<ActivityUserDO> activityUserDOList = activityUserMapper.selectByActivityId(activityId);
        //奖品表:用奖品idList 去数据库中查
        List<Long> prizeIds = activityPrizeDOList.stream().map(ActivityPrizeDO::getPrizeId).toList();
        List<PrizeDO> prizeDOList = prizeMapper.selectByIds(prizeIds);
        //组合成完整的活动详细信息
        ActivityDetailDTO detailDTO = convertToActivityDetailDTO(activityDO, activityUserDOList, activityPrizeDOList, prizeDOList);
        //缓存到redis中
        cacheActivity(detailDTO);
    }

    /**
     * 缓存活动信息
     * @param detailDTO 完整活动信息
     */
    private void cacheActivity(ActivityDetailDTO detailDTO) {
        //key : ACTIVITY_activityId
        //value : ActivityDetailDTO(JSON)
        if (detailDTO == null || detailDTO.getActivityId() == null){
            logger.warn("缓存活动信息失败:活动信息为空或id为空");
            return;
        }
        try{
            redisUtil.set(ACTIVITY_PREFIX+detailDTO.getActivityId(),
                    JacksonUtil.writeValueAsString(detailDTO),
                    ACTIVITY_TIME_OUT);
        }catch (Exception e){
            logger.error("缓存活动信息异常ActivityDetailDTO:{}"
                    ,JacksonUtil.writeValueAsString(detailDTO)
                    ,e);
        }
    }

    /**
     * 从缓存获取活动信息
     * @param activityId 活动id
     * @return
     */
    private ActivityDetailDTO getActivityFromCache(Long activityId) {
        if (activityId == null){
            logger.warn("从缓存中获取活动数据时key为空");
            return null;
        }
        try{
            String str = redisUtil.get(ACTIVITY_PREFIX + activityId);
            if (!StringUtils.hasText(str)){
                logger.info("获取缓存活动数据为空activityId:{}",activityId);
                return null;
            }
            return JacksonUtil.readValue(str, ActivityDetailDTO.class);
        }catch (Exception e){
            logger.error("从缓存中获取活动信息异常activityId:{}",activityId);
            return null;
        }
    }

    /**
     * 创建完整活动信息
     * @param activityDO 活动基本信息
     * @param activityUserDOList 活动人员信息
     * @param activityPrizeDOList 活动奖品信息
     * @param prizeDOList 活动奖品详细信息
     * @return
     */
    private ActivityDetailDTO convertToActivityDetailDTO(ActivityDO activityDO,
                                            List<ActivityUserDO> activityUserDOList,
                                            List<ActivityPrizeDO> activityPrizeDOList,
                                            List<PrizeDO> prizeDOList) {
        //活动信息
        ActivityDetailDTO detailDTO = new ActivityDetailDTO();
        detailDTO.setActivityId(activityDO.getId());
        detailDTO.setActivityName(activityDO.getActivityName());
        detailDTO.setDesc(activityDO.getDescription());
        detailDTO.setStatus(ActivityStatusEnum.forName(activityDO.getStatus()));

        // apDO: {prizeId，amount, status}, {prizeId，amount, status}
        // pDO: {prizeid, name....},{prizeid, name....},{prizeid, name....}
        List<ActivityDetailDTO.PrizeDTO> prizeDTOList = activityPrizeDOList
                .stream()
                .map(apDO -> {
                    ActivityDetailDTO.PrizeDTO prizeDTO = new ActivityDetailDTO.PrizeDTO();
                    prizeDTO.setId(apDO.getPrizeId());
                    Optional<PrizeDO> optionalPrizeDO = prizeDOList.stream()
                            .filter(prizeDO -> prizeDO.getId().equals(apDO.getPrizeId()))
                            .findFirst();
                    // 如果PrizeDO为空，不执行当前方法，不为空才执行
                    optionalPrizeDO.ifPresent(prizeDO -> {
                        prizeDTO.setName(prizeDO.getName());
                        prizeDTO.setImageUrl(prizeDO.getImageUrl());
                        prizeDTO.setPrice(prizeDO.getPrice());
                        prizeDTO.setDescription(prizeDO.getDescription());
                    });
                    prizeDTO.setTiers(ActivityPrizeTiersEnum.forName(apDO.getPrizeTiers()));
                    prizeDTO.setPrizeAmount(apDO.getPrizeAmount());
                    prizeDTO.setStatus(ActivityPrizeStatusEnum.forName(apDO.getStatus()));
                    return prizeDTO;
                }).collect(Collectors.toList());
        detailDTO.setPrizeDTOList(prizeDTOList);

        List<ActivityDetailDTO.UserDTO> userDTOList = activityUserDOList.stream()
                .map(auDO -> {
                    ActivityDetailDTO.UserDTO userDTO = new ActivityDetailDTO.UserDTO();
                    userDTO.setUserId(auDO.getUserId());
                    userDTO.setUserName(auDO.getUserName());
                    userDTO.setStatus(ActivityUserStatusEnum.forName(auDO.getStatus()));
                    return userDTO;
                }).collect(Collectors.toList());
        detailDTO.setUserDTOList(userDTOList);
        return detailDTO;
    }


    /**
     * 校验活动相关信息
     * @param param 参数
     */
    private void checkActivityInfo(CreateActivityParam param) {
        if (param == null) {
            throw new ServiceException(ServiceErrorCode.CREATE_ACTIVITY_INFO_IS_EMPTY);
        }
        //校验人员id
        //获取参数中的人员id列表
        List<Long> userIds = param.getActivityUserList()
                .stream()
                .map(CreateUserByActivityParam::getUserId)
                .distinct()
                .toList();
        //获取数据库中相对应的人员id列表
        List<Long> existUserIds = userMapper.selectExistByIds(userIds);
        if (existUserIds.isEmpty()){
            throw new ServiceException(ServiceErrorCode.ACTIVITY_USER_ERROR);
        }
        for (Long userId : userIds){
            if (!existUserIds.contains(userId)){
                //人员id在数据库中不存在
                throw new ServiceException(ServiceErrorCode.ACTIVITY_USER_ERROR);
            }
        }
        //校验奖品id
        //获取参数中的奖品id列表
        List<Long> prizeIds = param.getActivityPrizeList()
                .stream()
                .map(CreatePrizeByActivityParam::getPrizeId)
                .distinct()
                .toList();
        //获取数据库中相对应的奖品id列表
        List<Long> existPrizeIds = prizeMapper.selectExistByIds(prizeIds);
        if (existPrizeIds.isEmpty()){
            throw new ServiceException(ServiceErrorCode.ACTIVITY_PRIZE_ERROR);
        }
        for (Long prizeId : prizeIds){
            if (!existPrizeIds.contains(prizeId)){
                //奖品id在数据库中不存在
                throw new ServiceException(ServiceErrorCode.ACTIVITY_PRIZE_ERROR);
            }
        }
        //人员数量应大于奖品数量
        int userAmount = userIds.size();
        long prizeAmount = param.getActivityPrizeList()
                .stream()
                .mapToLong(CreatePrizeByActivityParam::getPrizeAmount)
                .sum();
        if (userAmount < prizeAmount){
            throw new ServiceException(ServiceErrorCode.ACTIVITY_USER_PRIZE_AMOUNT);
        }

        //校验状态
        param.getActivityPrizeList().forEach(prize -> {
            if (ActivityPrizeTiersEnum.forName(prize.getPrizeTiers()) == null){
                throw new ServiceException(ServiceErrorCode.ACTIVITY_PRIZE_TIERS_ERROR);
            }
        });
    }
}
