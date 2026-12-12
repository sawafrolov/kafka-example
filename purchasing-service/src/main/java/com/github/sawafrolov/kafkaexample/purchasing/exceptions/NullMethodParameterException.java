package com.github.sawafrolov.kafkaexample.purchasing.exceptions;

public class NullMethodParameterException extends RuntimeException {

    public NullMethodParameterException(String className, String methodName, String parameterName) {
        super(String.format("Method %s.%s parameter %s is null!", className, methodName, parameterName));
    }
}
