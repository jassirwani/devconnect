package com.portal.devconnect.dto.portal;

import java.util.ArrayList;
import java.util.List;

public class EndpointScopeSelection {
    private String operationId;
    private String method;
    private String path;
    private String purpose;
    private List<String> responseFields = new ArrayList<>();

    public EndpointScopeSelection() {
    }

    public EndpointScopeSelection(String operationId,
                                  String method,
                                  String path,
                                  String purpose,
                                  List<String> responseFields) {
        this.operationId = operationId;
        this.method = method;
        this.path = path;
        this.purpose = purpose;
        setResponseFields(responseFields);
    }

    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public List<String> getResponseFields() {
        return responseFields;
    }

    public void setResponseFields(List<String> responseFields) {
        this.responseFields = responseFields == null ? new ArrayList<>() : new ArrayList<>(responseFields);
    }
}
