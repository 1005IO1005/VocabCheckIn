package com.vocabcheckin.service;

/**
 * 业务异常：向界面层传递面向用户的中文错误提示。
 */
public class ServiceException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
