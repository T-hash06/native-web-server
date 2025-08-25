package web.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Request {

    private final HttpMethod method;
    private final String path;
    private final String version;
    private final HashMap<String, String> queryParams;
    private final HashMap<String, String> headers;
    private final HashMap<String, ?> body;

    public Request(HttpMethod method, String path, String version, HashMap<String, String> queryParams,
            HashMap<String, String> headers, HashMap<String, ?> body) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.queryParams = queryParams;
        this.headers = headers;
        this.body = body;
    }

    public HttpMethod getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public HashMap<String, String> getQueryParams() {
        return queryParams;
    }

    public HashMap<String, String> getHeaders() {
        return headers;
    }

    public HashMap<String, ?> getBody() {
        return body;
    }

    public static HashMap<String, String> parseRequestLine(String rawRequest) {
        HashMap<String, String> requestLine = new HashMap<>();
        String[] lines = rawRequest.split("\r\n");

        if (lines.length > 0) {
            String[] requestLineParts = lines[0].split(" ");
            if (requestLineParts.length >= 3) {
                requestLine.put("method", requestLineParts[0]);
                requestLine.put("path", requestLineParts[1]);
                requestLine.put("version", requestLineParts[2]);
            }
        }
        // TODO: Handle invalid request lines

        return requestLine;
    }

    public static HashMap<String, String> parseQueryParams(String path) {
        HashMap<String, String> queryParams = new HashMap<>();
        String[] parts = path.split("\\?", 2);
        if (parts.length == 2) {
            String queryString = parts[1];
            String[] pairs = queryString.split("&");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=", 2);
                if (keyValue.length == 2) {
                    queryParams.put(keyValue[0], keyValue[1]);
                } else if (keyValue.length == 1) {
                    queryParams.put(keyValue[0], "");
                }
            }
        }

        return queryParams;
    }

    public static HashMap<String, String> parseHeaders(String rawRequest) {
        HashMap<String, String> headers = new HashMap<>();
        String[] lines = rawRequest.split("\r\n");

        boolean isHeader = true;
        for (String line : lines) {
            if (line.isEmpty()) {
                isHeader = false;
                continue;
            }
            if (isHeader) {
                String[] headerParts = line.split(": ");
                if (headerParts.length == 2) {
                    headers.put(headerParts[0], headerParts[1]);
                }
            }
        }
        // TODO: Handle invalid headers

        return headers;
    }

    public static String getRawRequestBody(String rawRequest) {
        String[] parts = rawRequest.split("\r\n\r\n", 2);
        return parts.length > 1 ? parts[1] : "";
    }

    public static HashMap<String, ?> parseJsonBody(String rawBody) {
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(rawBody, new TypeReference<HashMap<String, ?>>() {
            });
        } catch (Exception e) {
            // TODO: Handle JSON parsing errors
            return new HashMap<>();
        }
    }

    public static Request fromString(String rawRequest) {
        HashMap<String, String> requestLine = parseRequestLine(rawRequest);
        HashMap<String, String> headers = parseHeaders(rawRequest);
        HashMap<String, String> queryParams = parseQueryParams(requestLine.get("path"));

        String rawBody = getRawRequestBody(rawRequest);
        HashMap<String, ?> body = new HashMap<>();
        if (!rawBody.isEmpty()) {
            body = parseJsonBody(rawBody);
        }

        return new Request(
                HttpMethod.valueOf(requestLine.get("method").toUpperCase()),
                requestLine.get("path"),
                requestLine.get("version"),
                queryParams,
                headers,
                body);
    }

    public static Request fromBufferedReader(
            BufferedReader input) throws IOException {
        StringBuilder requestBuilder = new StringBuilder();

        String line = input.readLine();
        if (line != null) {
            requestBuilder.append(line).append("\r\n");
        } else {
            line = "";
            requestBuilder.append("\r\n");
        }

        int contentLength = 0;
        while ((line = input.readLine()) != null && !line.isEmpty()) {
            requestBuilder.append(line).append("\r\n");
            String lower = line.toLowerCase();
            if (lower.startsWith("content-length:")) {
                try {
                    contentLength = Integer.parseInt(line.substring(15).trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }

        requestBuilder.append("\r\n");

        if (contentLength > 0) {
            char[] body = new char[contentLength];
            int read = 0;
            while (read < contentLength) {
                int r = input.read(body, read, contentLength - read);
                if (r == -1)
                    break;
                read += r;
            }
            requestBuilder.append(body, 0, read);
        }

        String request = requestBuilder.toString();

        return Request.fromString(request);
    }

    public String toString() {
        String nl = System.lineSeparator();
        return new StringBuilder()
                .append("Request {").append(nl)
                .append("  method:      '").append(method).append("',").append(nl)
                .append("  path:        '").append(path).append("',").append(nl)
                .append("  version:     '").append(version).append("',").append(nl)
                .append("  queryParams: ").append(queryParams).append(",").append(nl)
                .append("  headers:     ").append(headers).append(",").append(nl)
                .append("  body:        ").append(body).append(nl)
                .append("}")
                .toString();
    }
}
