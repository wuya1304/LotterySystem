package com.springboot.lotterysystem.Common.ErrorCode;


//全局错误码
public interface GlobalErrorCode {
    //成功
    ErrorCode SUCCESS = new ErrorCode(200, "成功");

    //系统异常
    ErrorCode SERVER_ERROR = new ErrorCode(500,"系统异常");

    //未知异常
    ErrorCode UNKNOWN = new ErrorCode(999,"未知错误");
}
