package org.example.steamlib.common.dto;

import com.google.gson.JsonElement;

/**
 * Ответ сервера клиенту. Либо данные (status = OK), либо сообщение
 * об ошибке (status = ERROR)
 */
public class ResponseDto {

    public static final String STATUS_OK = "OK";
    public static final String STATUS_ERROR = "ERROR";

    private String status;
    private JsonElement data;
    private String errorMessage;

    public ResponseDto() {}

    public static ResponseDto ok(JsonElement data) {
        ResponseDto response = new ResponseDto();
        response.status = STATUS_OK;
        response.data = data;
        return response;
    }

    public static ResponseDto error(String message) {
        ResponseDto response = new ResponseDto();
        response.status = STATUS_ERROR;
        response.errorMessage = message;
        return response;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public JsonElement getData() {
        return data;
    }

    public void setData(JsonElement data) {
        this.data = data;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isOk() {
        return STATUS_OK.equals(status);
    }
}
