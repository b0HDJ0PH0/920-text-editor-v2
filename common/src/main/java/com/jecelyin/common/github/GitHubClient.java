package com.jecelyin.common.github;

import android.content.Context;
import android.util.Base64;
import android.util.JsonReader;

import com.alibaba.fastjson.JSON;
import com.jecelyin.common.BuildConfig;
import com.jecelyin.common.utils.EncryptionUtils;
import com.jecelyin.common.utils.L;
import com.jecelyin.common.utils.SysUtils;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;

import static android.util.JsonToken.BEGIN_ARRAY;
import static com.jecelyin.common.github.IGitHubConstants.AUTH_TOKEN;
import static com.jecelyin.common.github.IGitHubConstants.CHARSET_UTF8;
import static com.jecelyin.common.github.IGitHubConstants.CONTENT_TYPE_JSON;
import static com.jecelyin.common.github.IGitHubConstants.HOST_API;
import static com.jecelyin.common.github.IGitHubConstants.HOST_DEFAULT;
import static com.jecelyin.common.github.IGitHubConstants.HOST_GISTS;
import static com.jecelyin.common.github.IGitHubConstants.PROTOCOL_HTTPS;
import static com.jecelyin.common.github.IGitHubConstants.SEGMENT_V3_API;
import static java.net.HttpURLConnection.HTTP_ACCEPTED;
import static java.net.HttpURLConnection.HTTP_BAD_REQUEST;
import static java.net.HttpURLConnection.HTTP_CONFLICT;
import static java.net.HttpURLConnection.HTTP_CREATED;
import static java.net.HttpURLConnection.HTTP_FORBIDDEN;
import static java.net.HttpURLConnection.HTTP_GONE;
import static java.net.HttpURLConnection.HTTP_INTERNAL_ERROR;
import static java.net.HttpURLConnection.HTTP_NOT_FOUND;
import static java.net.HttpURLConnection.HTTP_NO_CONTENT;
import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;

public class GitHubClient {
    
    public static final String ACCEPT_FULL = "application/vnd.github.v3.full+json"; 

    public static GitHubClient createClient(String url) {
        try {
            String host = new URL(url).getHost();
            if (HOST_DEFAULT.equals(host) || HOST_GISTS.equals(host))
                host = HOST_API;
            return new GitHubClient(host);
        } catch (IOException e) {
            throw new IllegalArgumentException(e);
        }
    }

    protected static final String HEADER_CONTENT_TYPE = "Content-Type"; 

    protected static final String HEADER_ACCEPT = "Accept"; 

    protected static final String HEADER_AUTHORIZATION = "Authorization"; 

    protected static final String HEADER_USER_AGENT = "User-Agent"; 

    protected static final String METHOD_GET = "GET"; 

    protected static final String METHOD_PUT = "PUT"; 

    protected static final String METHOD_POST = "POST"; 

    protected static final String METHOD_DELETE = "DELETE"; 

    protected static final String USER_AGENT = "GitHubJava/2.1.0"; 

    protected static final int HTTP_UNPROCESSABLE_ENTITY = 422;

    protected final String baseUri;

    protected final String prefix;

    private String user;

    private String credentials;

    private String userAgent = USER_AGENT;

    private String headerAccept = ACCEPT_FULL;

    private int bufferSize = 8192;

    private int requestLimit = -1;

    private int remainingRequests = -1;

    public GitHubClient() {
        this(HOST_API);
    }

    public GitHubClient(String hostname) {
        this(hostname, -1, PROTOCOL_HTTPS);
    }

    public GitHubClient(final String hostname, final int port,
                        final String scheme) {
        final StringBuilder uri = new StringBuilder(scheme);
        uri.append("://"); 
        uri.append(hostname);
        if (port > 0)
            uri.append(':').append(port);
        baseUri = uri.toString();

        if (HOST_API.equals(hostname))
            prefix = null;
        else
            prefix = SEGMENT_V3_API;
    }

    public GitHubClient setUserAgent(final String agent) {
        if (agent != null && agent.length() > 0)
            userAgent = agent;
        else
            userAgent = USER_AGENT;
        return this;
    }

    public GitHubClient setHeaderAccept(final String header) {
        if (header != null && header.length() > 0)
            headerAccept = header;
        else
            headerAccept = ACCEPT_FULL;
        return this;
    }

    public String getHeaderAccept() {
        if (headerAccept != null && headerAccept.length() > 0)
            return headerAccept;
        else
            return ACCEPT_FULL;
    }

    protected HttpURLConnection configureRequest(final HttpURLConnection request) {
        if (credentials != null)
            request.setRequestProperty(HEADER_AUTHORIZATION, credentials);
        request.setRequestProperty(HEADER_USER_AGENT, userAgent);
        request.setRequestProperty(HEADER_ACCEPT, getHeaderAccept());
        return request;
    }

    protected String configureUri(final String uri) {
        if (prefix == null || uri.startsWith(prefix))
            return uri;
        else
            return prefix + uri;
    }

    protected HttpURLConnection createConnection(String uri) throws IOException {
        URL url = new URL(createUri(uri));
        return (HttpURLConnection) url.openConnection();
    }

    protected HttpURLConnection createConnection(String uri, String method)
            throws IOException {
        HttpURLConnection connection = createConnection(uri);
        connection.setRequestMethod(method);
        return configureRequest(connection);
    }

    protected HttpURLConnection createGet(String uri) throws IOException {
        return createConnection(uri, METHOD_GET);
    }

    protected HttpURLConnection createPost(String uri) throws IOException {
        return createConnection(uri, METHOD_POST);
    }

    protected HttpURLConnection createPut(String uri) throws IOException {
        return createConnection(uri, METHOD_PUT);
    }

    protected HttpURLConnection createDelete(String uri) throws IOException {
        return createConnection(uri, METHOD_DELETE);
    }

	public GitHubClient setCredentials(final String user, final String password) {
		this.user = user;
		if (user != null && user.length() > 0 && password != null
				&& password.length() > 0)
			credentials = "Basic " 
					+ Base64.encodeToString((user + ":" + password).getBytes(), Base64.DEFAULT);
		else
			credentials = null;
		return this;
	}

    public GitHubClient setOAuth2Token(String token) {
        if (token != null && token.length() > 0)
            credentials = AUTH_TOKEN + ' ' + token;
        else
            credentials = null;
        return this;
    }

    public GitHubClient setOAuth2Token(Context context) {
        byte[] signature = SysUtils.getSignature(context);
        if (signature == null)
            return this;

        int len = Math.min(32, signature.length);
        byte[] bytes = new byte[len];
        System.arraycopy(signature, 0, bytes, 0, len);

        try {
            String u = EncryptionUtils.decryptText(bytes, Base64.decode(BuildConfig.GITHUB_USER, Base64.DEFAULT));
            String p = EncryptionUtils.decryptText(bytes, Base64.decode(BuildConfig.GITHUB_PWD, Base64.DEFAULT));
            setCredentials(u, p);
        } catch (Exception e) {
            L.e(e);
        }

        return this;
    }

    public GitHubClient setBufferSize(int bufferSize) {
        if (bufferSize < 1)
            throw new IllegalArgumentException(
                    "Buffer size must be greater than zero"); 

        this.bufferSize = bufferSize;
        return this;
    }

    public String getUser() {
        return user;
    }

    protected String toJson(Object object) throws IOException {
        try {
            return JSON.toJSONString(object);
        } catch (Exception jpe) {
            IOException ioe = new IOException(
                    "Parse exception converting object to JSON"); 
            ioe.initCause(jpe);
            throw ioe;
        }
    }

    protected <V> V parseJson(InputStream stream, Type type) throws IOException {
        return parseJson(stream, type, null);
    }

    protected <V> V parseJson(InputStream stream, Type type, Type listType)
            throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                stream, CHARSET_UTF8), bufferSize);
        if (listType == null)
            try {
                return GsonUtils.parseObject(reader, type);
            } catch (Exception jpe) {
                L.e(jpe);
                IOException ioe = new IOException(
                        "Parse exception converting JSON to object"); 
                ioe.initCause(jpe);
                throw ioe;
            } finally {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    
                }
            }
        else {
            JsonReader jsonReader = new JsonReader(reader);
            try {
                if (jsonReader.peek() == BEGIN_ARRAY)
                    return GsonUtils.parseObject(reader, listType);
                else
                    return GsonUtils.parseObject(reader, type);
            } catch (Exception jpe) {
                L.e(jpe);
                IOException ioe = new IOException(
                        "Parse exception converting JSON to object"); 
                ioe.initCause(jpe);
                throw ioe;
            } finally {
                try {
                    jsonReader.close();
                } catch (IOException ignored) {
                    
                }
            }
        }
    }

    protected boolean isError(final int code) {
        switch (code) {
            case HTTP_BAD_REQUEST:
            case HTTP_UNAUTHORIZED:
            case HTTP_FORBIDDEN:
            case HTTP_NOT_FOUND:
            case HTTP_CONFLICT:
            case HTTP_GONE:
            case HTTP_UNPROCESSABLE_ENTITY:
            case HTTP_INTERNAL_ERROR:
                return true;
            default:
                return false;
        }
    }

    protected boolean isOk(final int code) {
        switch (code) {
            case HTTP_OK:
            case HTTP_CREATED:
            case HTTP_ACCEPTED:
                return true;
            default:
                return false;
        }
    }

    protected boolean isEmpty(final int code) {
        return HTTP_NO_CONTENT == code;
    }

    protected RequestError parseError(InputStream response) throws IOException {
        return parseJson(response, RequestError.class);
    }

    protected IOException createException(InputStream response, int code,
                                          String status) {
        if (isError(code)) {
            final RequestError error;
            try {
                error = parseError(response);
            } catch (IOException e) {
                return e;
            }
            if (error != null)
                return new RequestException(error, code);
        } else
            try {
                response.close();
            } catch (IOException ignored) {
                
            }
        String message;
        if (status != null && status.length() > 0)
            message = status + " (" + code + ')'; 
        else
            message = "Unknown error occurred (" + code + ')'; 
        return new IOException(message);
    }

    public void post(String uri) throws IOException {
        post(uri, null, null);
    }

    public void put(String uri) throws IOException {
        put(uri, null, null);
    }

    public void delete(String uri) throws IOException {
        delete(uri, null);
    }

    public GitHubResponse get(GitHubRequest request) throws IOException {
        HttpURLConnection httpRequest = createGet(request.generateUri());
        String accept = request.getResponseContentType();
        if (accept != null)
            httpRequest.setRequestProperty(HEADER_ACCEPT, accept);
        final int code = httpRequest.getResponseCode();
        updateRateLimits(httpRequest);
        if (isOk(code))
            return new GitHubResponse(httpRequest, getBody(request,
                    getStream(httpRequest)));
        if (isEmpty(code))
            return new GitHubResponse(httpRequest, null);
        throw createException(getStream(httpRequest), code,
                httpRequest.getResponseMessage());
    }

    protected Object getBody(GitHubRequest request, InputStream stream)
            throws IOException {
        Type type = request.getType();
        if (type != null)
            return parseJson(stream, type, request.getArrayType());
        else
            return null;
    }

    protected void sendParams(HttpURLConnection request, Object params)
            throws IOException {
        request.setDoOutput(true);
        if (params != null) {
            request.setRequestProperty(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON
                    + "; charset=" + CHARSET_UTF8); 
            byte[] data = toJson(params).getBytes(CHARSET_UTF8);
            request.setFixedLengthStreamingMode(data.length);
            BufferedOutputStream output = new BufferedOutputStream(
                    request.getOutputStream(), bufferSize);
            try {
                output.write(data);
                output.flush();
            } finally {
                try {
                    output.close();
                } catch (IOException ignored) {
                    
                }
            }
        } else {
            request.setFixedLengthStreamingMode(0);
            request.setRequestProperty("Content-Length", "0");
        }
    }

    private <V> V sendJson(final HttpURLConnection request,
                           final Object params, final Type type) throws IOException {
        sendParams(request, params);
        final int code = request.getResponseCode();
        updateRateLimits(request);
        if (isOk(code))
            if (type != null)
                return parseJson(getStream(request), type);
            else
                return null;
        if (isEmpty(code))
            return null;
        throw createException(getStream(request), code,
                request.getResponseMessage());
    }

    protected String createUri(final String path) {
        return baseUri + configureUri(path);
    }

    public InputStream postStream(final String uri, final Object params)
            throws IOException {
        HttpURLConnection connection = createPost(uri);
        sendParams(connection, params);
        return getResponseStream(connection);
    }

    protected InputStream getResponseStream(final HttpURLConnection request)
            throws IOException {
        InputStream stream = getStream(request);
        int code = request.getResponseCode();
        updateRateLimits(request);
        if (isOk(code))
            return stream;
        else
            throw createException(stream, code, request.getResponseMessage());
    }

    protected InputStream getStream(HttpURLConnection request)
            throws IOException {
        if (request.getResponseCode() < HTTP_BAD_REQUEST)
            return request.getInputStream();
        else {
            InputStream stream = request.getErrorStream();
            return stream != null ? stream : request.getInputStream();
        }
    }

    public <V> V post(final String uri, final Object params, final Type type)
            throws IOException {
        HttpURLConnection request = createPost(uri);
        return sendJson(request, params, type);
    }

    public <V> V put(final String uri, final Object params, final Type type)
            throws IOException {
        HttpURLConnection request = createPut(uri);
        return sendJson(request, params, type);
    }

    public void delete(final String uri, final Object params)
            throws IOException {
        HttpURLConnection request = createDelete(uri);
        if (params != null)
            sendParams(request, params);
        final int code = request.getResponseCode();
        updateRateLimits(request);
        if (!isEmpty(code))
            throw new RequestException(parseError(getStream(request)), code);
    }

    protected GitHubClient updateRateLimits(HttpURLConnection request) {
        String limit = request.getHeaderField("X-RateLimit-Limit");
        if (limit != null && limit.length() > 0)
            try {
                requestLimit = Integer.parseInt(limit);
            } catch (NumberFormatException nfe) {
                requestLimit = -1;
            }
        else
            requestLimit = -1;

        String remaining = request.getHeaderField("X-RateLimit-Remaining");
        if (remaining != null && remaining.length() > 0)
            try {
                remainingRequests = Integer.parseInt(remaining);
            } catch (NumberFormatException nfe) {
                remainingRequests = -1;
            }
        else
            remainingRequests = -1;

        return this;
    }

    public int getRemainingRequests() {
        return remainingRequests;
    }

    public int getRequestLimit() {
        return requestLimit;
    }
}
