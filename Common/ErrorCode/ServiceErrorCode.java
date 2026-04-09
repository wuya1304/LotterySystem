package com.springboot.lotterysystem.Common.ErrorCode;

public interface ServiceErrorCode {
    //======人员模块错误码======
    ErrorCode REGISTER_INFO_IS_EMPTY = new ErrorCode(100,"注册信息为空");
    ErrorCode MAIL_ERROR = new ErrorCode(101,"邮箱不合法");
    ErrorCode PHONE_NUMBER_ERROR = new ErrorCode(102,"手机号不合法");
    ErrorCode IDENTITY_ERROR = new ErrorCode(103,"身份不合法");
    ErrorCode PASSWORD_IS_EMPTY = new ErrorCode(104,"管理员密码为空");
    ErrorCode PASSWORD_ERROR = new ErrorCode(105,"密码不合法");
    ErrorCode MAIL_USED = new ErrorCode(106,"邮箱已被使用");
    ErrorCode PHONE_USED = new ErrorCode(107,"手机号被使用");
    ErrorCode LOGIN_INFO_NOT_EXIST = new ErrorCode(108,"登录信息不存在");
    ErrorCode LOGIN_NAME_ERROR = new ErrorCode(109,"登录名不合法");
    ErrorCode USER_INFO_IS_EMPTY = new ErrorCode(110,"用户不存在");
    ErrorCode PASSWORD_INCORRECT =new ErrorCode(111,"用户名或密码错误");
    //======活动模块错误码======
    ErrorCode CREATE_ACTIVITY_INFO_IS_EMPTY = new ErrorCode(200,"创建活动信息为空");
    ErrorCode ACTIVITY_USER_ERROR = new ErrorCode(201,"活动关联的人员异常");
    ErrorCode ACTIVITY_PRIZE_ERROR = new ErrorCode(202,"活动关联的奖品异常");
    ErrorCode ACTIVITY_USER_PRIZE_AMOUNT = new ErrorCode(203,"活动关联的奖品及人员数量异常");
    ErrorCode ACTIVITY_PRIZE_TIERS_ERROR = new ErrorCode(204,"活动奖品等级错误");
    ErrorCode ACTIVITY_STATUS_CONVERT_ERROR = new ErrorCode(205,"活动相关状态转换失败");
    ErrorCode CACHE_ACTIVITY_ID_IS_EMPTY = new ErrorCode(206,"缓存活动信息时活动id为空");
    ErrorCode ACTIVITY_ID_ERROR = new ErrorCode(207,"缓存活动id有误");

    //======奖品模块错误码======


    //======抽奖模块错误码======
    ErrorCode ACTIVITY_OR_PRIZE_IS_EMPTY = new ErrorCode(400, "抽奖活动或关联的奖品不存在");
    ErrorCode ACTIVITY_COMPLETED = new ErrorCode(401, "抽奖活动已完成，无法抽奖");
    ErrorCode ACTIVITY_PRIZE_COMPLETED = new ErrorCode(402, "当前奖品已经被抽取，无法抽奖");
    ErrorCode WINNER_PRIZE_AMOUNT_ERROR = new ErrorCode(403, "中奖人数与奖品数量不一致，无法抽奖");

    //======图片模块错误码======

    ErrorCode PICTURE_UPLOAD_ERROR = new ErrorCode(500,"图片上传失败");
}
