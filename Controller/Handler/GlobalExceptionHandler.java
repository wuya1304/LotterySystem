package com.springboot.lotterysystem.Controller.Handler;

import com.springboot.lotterysystem.Common.ErrorCode.GlobalErrorCode;
import com.springboot.lotterysystem.Common.Exception.ControllerException;
import com.springboot.lotterysystem.Common.Exception.ServiceException;
import com.springboot.lotterysystem.Common.pojo.CommonResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


/**
 * 处理全局异常
 */
@RestControllerAdvice//捕获全局抛出的异常
public class GlobalExceptionHandler {
    Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    //捕获到ServiceException异常 进行处理
    @ExceptionHandler(value = ServiceException.class)
    public CommonResult<?> serviceException(ServiceException e) {
        logger.error("serviceException:",e);
        return CommonResult.error(GlobalErrorCode.SERVER_ERROR.getCode(),e.getMessage());
    }
    //捕获到ControllerException异常 进行处理
    @ExceptionHandler(value = ControllerException.class)
    public CommonResult<?> controllerException(ControllerException e) {
        logger.error("controllerException:",e);
        return CommonResult.error(GlobalErrorCode.SERVER_ERROR.getCode(),e.getMessage());
    }
    //捕获到Exception异常 进行处理
    @ExceptionHandler(value = Exception.class)
    public CommonResult<?> exception(Exception e) {
        logger.error("exception:",e);
        return CommonResult.error(GlobalErrorCode.SERVER_ERROR.getCode(),e.getMessage());
    }
}
