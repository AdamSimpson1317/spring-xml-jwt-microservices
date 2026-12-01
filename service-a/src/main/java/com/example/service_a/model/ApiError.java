package com.example.service_a.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;

@Getter
@XmlRootElement(name = "error")
@XmlAccessorType(XmlAccessType.FIELD)
public class ApiError {

    private String code;
    private String message;
    private String correlationId;
    private String timestamp;

    public ApiError() {}

    public ApiError(String code, String message, String correlationId, String timestamp) {

        this.code = code;
        this.message = message;
        this.correlationId = correlationId;
        this.timestamp = timestamp;
    }
}
