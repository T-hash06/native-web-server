package web.server;

import java.util.HashMap;

public class Response {
    private int statusCode;
    private String statusMessage;
    private HashMap<String, String> headers;
    private byte[] body;

    public Response() {
        this.statusCode = 200;
        this.statusMessage = "OK";
        this.headers = new HashMap<>();
        this.body = new byte[0];
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public HashMap<String, String> getHeaders() {
        return headers;
    }

    public byte[] getBody() {
        return body;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }

    public void setHeaders(HashMap<String, String> headers) {
        this.headers = headers;
    }

    public void setHeader(String name, String value) {
        headers.put(name, value);
    }

    public void removeHeader(String name) {
        headers.remove(name);
    }

    public void setBody(String body) {
        this.body = body.getBytes() == null ? new byte[0] : body.getBytes();
    }

    public void setBody(byte[] body) {
        this.body = body == null ? new byte[0] : body;
    }
}
