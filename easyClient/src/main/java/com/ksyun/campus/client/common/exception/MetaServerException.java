package com.ksyun.campus.client.common.exception;

import com.ksyun.campus.client.common.errorcode.IErrorCode;


public class MetaServerException extends AbstractException{

    public MetaServerException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable, errorCode);
    }
}
