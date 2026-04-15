package zjc.handler;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import zjc.enums.ResultCodeEnum;
import zjc.exception.BusinessException;
import zjc.result.Result;

import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理自定义业务异常（BusinessException）
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Object> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.error("业务异常：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage(), e);
        return Result.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public Result<Object> handleUsernameNotFoundException(UsernameNotFoundException e, HttpServletRequest request) {
        log.warn("用户不存在：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage());
        return Result.fail(401, "用户名或密码错误");
    }
    
    /**
     * 处理 Spring Security 权限拒绝异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public Result<Object> handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.warn("权限不足：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage());
        return Result.fail(403, "权限不足，无法访问该资源");
    }
    
    /**
     * 处理 Spring Security 授权拒绝异常
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public Result<Object> handleAuthorizationDeniedException(AuthorizationDeniedException e, HttpServletRequest request) {
        log.warn("授权失败：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage());
        return Result.fail(403, "授权失败，无法访问该资源");
    }
    
    /**
     * 处理 Spring Security 认证异常
     */
    @ExceptionHandler(AuthenticationException.class)
    public Result<Object> handleAuthenticationException(AuthenticationException e, HttpServletRequest request) {
        log.warn("认证失败：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage());
        return Result.fail(401, "认证失败，请重新登录");
    }
    
    /**
     * 处理参数校验异常（@Valid/@Validated）
     * BindException：普通参数校验异常（如@RequestParam）
     * MethodArgumentNotValidException：实体类参数校验异常（如@RequestBody）
     */
    @ExceptionHandler({BindException.class, MethodArgumentNotValidException.class})
    public Result<Object> handleValidException(Exception e) {
        StringBuilder msg = new StringBuilder();
        if (e instanceof BindException) {
            BindException ex = (BindException) e;
            List<FieldError> fieldErrors = ex.getFieldErrors();
            fieldErrors.forEach(error -> msg.append(error.getField()).append(":").append(error.getDefaultMessage()).append(","));
        } else if (e instanceof MethodArgumentNotValidException) {
            MethodArgumentNotValidException ex = (MethodArgumentNotValidException) e;
            List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
            fieldErrors.forEach(error -> msg.append(error.getField()).append(":").append(error.getDefaultMessage()).append(","));
        }
        log.error("参数校验异常：{}", msg.toString(), e);
        return Result.fail(ResultCodeEnum.PARAM_ERROR.getCode(), msg.substring(0, msg.length() - 1));
    }
    /**
     * 处理404异常（接口不存在）
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public Result<Object> handle404Exception(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("404异常：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage(), e);
        return Result.fail(404, "接口不存在");
    }
    /**
     * 处理系统通用异常（所有未捕获的异常）
     */
    @ExceptionHandler(Exception.class)
    public Result<Object> handleGlobalException(Exception e, HttpServletRequest request) {
        log.error("系统异常：请求路径{}，异常信息{}", request.getRequestURI(), e.getMessage(), e);
        return Result.fail(ResultCodeEnum.FAIL);
    }
}
