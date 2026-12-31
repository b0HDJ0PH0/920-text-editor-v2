package com.jecelyin.common.github;

import java.lang.reflect.Type;
import java.util.Map;

public class GitHubRequest {

    private String uri;

    private Map<String, String> params;

    private Type type;

    private String responseContentType;

    private Type arrayType;

    public GitHubRequest() {

    }

    public GitHubRequest setArrayType(Type arrayType) {
        this.arrayType = arrayType;
        return this;
    }

    public Type getArrayType() {
        return arrayType;
    }

    public String getUri() {
        return uri;
    }

    protected void addParams(final StringBuilder uri) {
        UrlUtils.addParams(getParams(), uri);
    }

    public String generateUri() {
        final String baseUri = uri;
        if (baseUri == null)
            return null;
        if (baseUri.indexOf('?') != -1)
            return baseUri;
        final StringBuilder params = new StringBuilder();
        addParams(params);
        if (params.length() > 0)
            return baseUri + '?' + params;
        else
            return baseUri;
    }

    public GitHubRequest setUri(StringBuilder uri) {
        return setUri(uri != null ? uri.toString() : null);
    }

    public GitHubRequest setUri(String uri) {
        this.uri = uri;
        return this;
    }

    public Map<String, String> getParams() {
        return params;
    }

    public GitHubRequest setParams(Map<String, String> params) {
        this.params = params;
        return this;
    }

    public Type getType() {
        return type;
    }

    public GitHubRequest setType(Type type) {
        this.type = type;
        return this;
    }

    public String getResponseContentType() {
        return responseContentType;
    }

    public GitHubRequest setResponseContentType(String responseContentType) {
        this.responseContentType = responseContentType;
        return this;
    }

    public int hashCode() {
        final String fullUri = generateUri();
        return fullUri != null ? fullUri.hashCode() : super.hashCode();
    }

    public boolean equals(final Object obj) {
        if (obj == this)
            return true;
        if (!(obj instanceof GitHubRequest))
            return false;
        final String fullUri = generateUri();
        final String objUri = ((GitHubRequest) obj).generateUri();
        return fullUri != null && objUri != null && fullUri.equals(objUri);
    }

    public String toString() {
        final String fullUri = generateUri();
        return fullUri != null ? fullUri : super.toString();
    }
}
