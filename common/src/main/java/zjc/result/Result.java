package zjc.result;

import lombok.Data;
import zjc.enums.ResultCodeEnum;

import java.io.Serializable;
@Data
public class Result<T> implements Serializable {
    private Integer code; // 状态码（对应ResultCodeEnum）
    private String msg;   // 提示信息
    private T data;       // 返回数据（泛型，支持任意类型）

    // 构建成功结果（无数据）
    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.setCode(ResultCodeEnum.SUCCESS.getCode());
        r.setMsg(ResultCodeEnum.SUCCESS.getMsg());
        return r;
    }

    // 构建成功结果（带数据）
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(ResultCodeEnum.SUCCESS.getCode());
        r.setMsg(ResultCodeEnum.SUCCESS.getMsg());
        r.setData(data);
        return r;
    }

    // 构建失败结果（用枚举）
    public static <T> Result<T> fail(ResultCodeEnum resultCodeEnum) {
        Result<T> r = new Result<>();
        r.setCode(resultCodeEnum.getCode());
        r.setMsg(resultCodeEnum.getMsg());
        return r;
    }

    // 构建失败结果（自定义提示信息）
    public static <T> Result<T> fail(String msg) {
        Result<T> r = new Result<>();
        r.setCode(ResultCodeEnum.FAIL.getCode());
        r.setMsg(msg);
        return r;
    }

    // 构建失败结果（自定义状态码+提示信息）
    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code);
        r.setMsg(msg);
        return r;
    }
}
