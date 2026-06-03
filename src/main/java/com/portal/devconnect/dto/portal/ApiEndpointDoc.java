package com.portal.devconnect.dto.portal;

import java.util.List;

public class ApiEndpointDoc {
    private final String operationId;
    private final String method;
    private final String path;
    private final String purpose;
    private final String requestBodyExample;
    private final String responseBodyExample;
    private final List<String> pathParams;
    private final List<String> queryParams;
    private final List<String> responseFields;

    public ApiEndpointDoc(String operationId,
                          String method,
                          String path,
                          String purpose,
                          String requestBodyExample,
                          String responseBodyExample,
                          List<String> pathParams,
                          List<String> queryParams,
                          List<String> responseFields) {
        this.operationId = operationId;
        this.method = method;
        this.path = path;
        this.purpose = purpose;
        this.requestBodyExample = requestBodyExample;
        this.responseBodyExample = responseBodyExample;
        this.pathParams = pathParams;
        this.queryParams = queryParams;
        this.responseFields = responseFields;
    }

    public String getOperationId() {
        return operationId;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getPurpose() {
        return purpose;
    }

    public String getRequestBodyExample() {
        return requestBodyExample;
    }

    public String getResponseBodyExample() {
        return responseBodyExample;
    }

    public List<String> getPathParams() {
        return pathParams;
    }

    public List<String> getQueryParams() {
        return queryParams;
    }

    public List<String> getResponseFields() {
        return responseFields;
    }
}
