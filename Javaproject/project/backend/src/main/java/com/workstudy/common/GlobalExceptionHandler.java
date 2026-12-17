package com.workstudy.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<Void> handleBusiness(BusinessException e) {
        return ApiResponse.fail(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<Void> handleValid(MethodArgumentNotValidException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String message = error == null ? "请求参数不合法" : error.getDefaultMessage();
        return ApiResponse.fail(message);
    }

    @ExceptionHandler(BindException.class)
    public ApiResponse<Void> handleBind(BindException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String message = error == null ? "请求参数不合法" : error.getDefaultMessage();
        return ApiResponse.fail(message);
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ApiResponse<Void> handleParam(Exception e) {
        return ApiResponse.fail("请求参数缺失或格式不正确");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ApiResponse<Void> handleBody(HttpMessageNotReadableException e) {
        return ApiResponse.fail("请求体格式不正确");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResponse<Void> handleConstraint(ConstraintViolationException e) {
        return ApiResponse.fail(e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ApiResponse<Void> handleData(DataIntegrityViolationException e) {
        String message = resolveDuplicateMessage(e);
        if (message == null) {
            log.error("Database error", e);
        }
        return ApiResponse.fail(message == null ? "数据保存失败，请稍后重试" : message);
    }

    /**
     * 根据唯一索引名，把数据库层的重复键异常转换为具体字段提示
     */
    private String resolveDuplicateMessage(Throwable e) {
        StringBuilder sb = new StringBuilder();
        Throwable cur = e;
        while (cur != null) {
            if (cur.getMessage() != null) sb.append(cur.getMessage()).append(' ');
            cur = cur.getCause();
        }
        String text = sb.toString().toLowerCase();
        if (!text.contains("duplicate entry")) return null;
        if (text.contains("uk_user_phone")) return "手机号已被使用";
        if (text.contains("uk_user_username")) return "用户名已被注册";
        if (text.contains("uk_student_no")) return "学号已被绑定";
        if (text.contains("uk_student_id_card")) return "身份证号已被绑定";
        if (text.contains("uk_employer_license")) return "营业执照号已被注册";
        return "数据保存失败，请检查数据是否重复";
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<Void> handleException(Exception e) {
        log.error("Unexpected error", e);
        return ApiResponse.fail("服务器内部错误，请稍后重试");
    }

    /**
     * Spring Boot 3.x 中请求路径不匹配任何 Controller/静态资源时抛出 NoResourceFoundException。
     * 对非 /api/** 的路径 forward 到 index.html 做 SPA 路由回退；
     * 对 /api/** 路径返回 404 JSON，提示接口不存在。
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResource(NoResourceFoundException e, HttpServletRequest request, HttpServletResponse response) throws Exception {
        String uri = request.getRequestURI();
        if (uri.startsWith("/api/")) {
            log.warn("No API mapping for {}", uri);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("接口不存在: " + uri));
        }
        // SPA fallback：把前端路由请求 forward 到 index.html
        log.debug("SPA fallback for {}", uri);
        request.getRequestDispatcher("/index.html").forward(request, response);
        return null;
    }
}
