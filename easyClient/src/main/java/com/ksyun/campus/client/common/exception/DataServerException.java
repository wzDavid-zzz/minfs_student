package com.ksyun.campus.client.common.exception;

import com.ksyun.campus.client.common.errorcode.IErrorCode;


public class DataServerException extends AbstractException{
    public DataServerException(String message, Throwable throwable, IErrorCode errorCode) {
        super(message, throwable, errorCode);
    }
}
