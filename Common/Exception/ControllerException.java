package com.springboot.lotterysystem.Common.Exception;
import com.springboot.lotterysystem.Common.ErrorCode.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
//使用父类的相关属性生成到equals和hashCode方法中
@EqualsAndHashCode(callSuper = true)
public class ControllerException extends RuntimeException {
    /**
     * 异常码
     * @see com.springboot.lotterysystem.Common.ErrorCode.ControllerErrorCode
     * **/
    private Integer code;
    //异常描述
    private String msg;

    public ControllerException() {
    }

    public ControllerException(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ControllerException(ErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.msg = errorCode.getMsg();
    }

    @Override
    public String getMessage(){
        return msg;
    }
}
