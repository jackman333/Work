package zjc.exception;

import lombok.Getter;
import zjc.enums.ResultCodeEnum;

@Getter
public class BusinessException extends RuntimeException{
    private final Integer code;

    public BusinessException(Integer code,String msg) {
        super( msg);
        this.code = code;
    }
    public BusinessException(ResultCodeEnum resultCodeEnum) {
        super(resultCodeEnum.getMsg());
        this.code = resultCodeEnum.getCode();
    }
}
