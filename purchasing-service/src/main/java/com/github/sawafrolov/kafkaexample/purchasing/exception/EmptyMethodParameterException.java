package com.github.sawafrolov.kafkaexample.purchasing.exception;

public class EmptyMethodParameterException extends RuntimeException {

    public EmptyMethodParameterException(String className, String methodName, String parameterName) {
        super(String.format("Method %s.%s parameter %s is empty!", className, methodName, parameterName));
    }
}
