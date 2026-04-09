package com.springboot.lotterysystem.Common.Exception;
import com.springboot.lotterysystem.Common.ErrorCode.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
//使用父类的相关属性生成到equals和hashCode方法中
@EqualsAndHashCode(callSuper = true)
public class ServiceException extends RuntimeException{
    /**
     * 异常码
     * @see com.springboot.lotterysystem.Common.ErrorCode.ServiceErrorCode
     * **/
    private Integer code;
    //异常描述
    private String msg;

    public ServiceException() {
    }

    public ServiceException(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public ServiceException(ErrorCode errorCode) {
        this.code = errorCode.getCode();
        this.msg = errorCode.getMsg();
    }

    @Override
    public String getMessage(){
        return msg;
    }

}
