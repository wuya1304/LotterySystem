package com.springboot.lotterysystem.Common.ErrorCode;

//
public interface ControllerErrorCode {
    //======人员模块错误码======
    ErrorCode REGISTER_ERROR = new ErrorCode(100,"注册异常");
    ErrorCode LOGIN_ERROR = new ErrorCode(101,"登录失败");
    //======活动模块错误码======
    ErrorCode CREATE_ACTIVITY_ERROR = new ErrorCode(200,"创建活动失败");
    ErrorCode GET_ACTIVITY_LIST_ERROR = new ErrorCode(201,"查询活动列表失败");
    ErrorCode GET_ACTIVITY_DETAIL_ERROR = new ErrorCode(202,"查询活动详细失败");
    //======奖品模块错误码======
    ErrorCode PRIZE_LIST_IS_EMPTY = new ErrorCode(300,"查询奖品列表失败");

    //======抽奖模块错误码======


}
