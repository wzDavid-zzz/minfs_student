package com.ksyun.campus.client.common.exception;

import cn.hutool.core.util.StrUtil;
import com.ksyun.campus.client.common.errorcode.IErrorCode;

import java.util.Optional;


public abstract class AbstractException extends RuntimeException {

    public final Integer errorCode;

    public final String errorMessage;

    public AbstractException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable);
        this.errorCode = errorCode.code();
        this.errorMessage = Optional.ofNullable(StrUtil.isBlank(message) ? message : null).orElse(errorCode.message());
    }
}
