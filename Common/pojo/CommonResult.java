package com.springboot.lotterysystem.Common.pojo;

import com.springboot.lotterysystem.Common.ErrorCode.ErrorCode;
import com.springboot.lotterysystem.Common.ErrorCode.GlobalErrorCode;
import lombok.Data;
import org.springframework.util.Assert;

import java.io.Serializable;

//通用返回结果
@Data
public class CommonResult<T> implements Serializable {
    //返回的状态码
    private Integer code;
    //返回的数据
    private T data;
    //状态码描述
    private String msg;

    //访问成功 传入返回数据
    public static <T> CommonResult<T> success(T data) {
        CommonResult<T> result = new CommonResult<T>();
        result.code = GlobalErrorCode.SUCCESS.getCode();
        result.data = data;
        result.msg = GlobalErrorCode.SUCCESS.getMsg();
        return result;
    }

    //访问失败
    public static <T> CommonResult<T> error(int code, String msg) {
        Assert.isTrue(!GlobalErrorCode.SUCCESS.getCode().equals(code),"code不是错误的异常");
        CommonResult<T> result = new CommonResult<T>();
        result.code = code;
        result.msg = msg;
        return result;
    }
    public static <T> CommonResult<T> error(ErrorCode errorCode) {
        return error(errorCode.getCode(), errorCode.getMsg());
    }

}
