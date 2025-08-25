
package web.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class WebServer {
    private int PORT;
    private String STATIC_PATH;
    private HashMap<String, HashMap<HttpMethod, Handler>> routes;

    public WebServer() {
        this.PORT = 8000;
        this.STATIC_PATH = "src/main/resources/static";
        this.routes = new HashMap<>();
    }

    public WebServer(int port, String staticPath) {
        this.PORT = port;
        this.STATIC_PATH = staticPath;
        this.routes = new HashMap<>();
    }

    public WebServer port(int port) {
        this.PORT = port;
        return this;
    }

    public WebServer staticPath(String staticPath) {
        this.STATIC_PATH = staticPath;
        return this;
    }

    private void addHandler(String path, HttpMethod method, Handler handler) {
        routes.computeIfAbsent(path, key -> new HashMap<>()).put(method, handler);
    }

    public void get(String path, Handler handler) {
        addHandler(path, HttpMethod.GET, handler);
    }

    public void post(String path, Handler handler) {
        addHandler(path, HttpMethod.POST, handler);
    }

    public void put(String path, Handler handler) {
        addHandler(path, HttpMethod.PUT, handler);
    }

    public void patch(String path, Handler handler) {
        addHandler(path, HttpMethod.PATCH, handler);
    }

    public void delete(String path, Handler handler) {
        addHandler(path, HttpMethod.DELETE, handler);
    }

    private boolean staticFileExists(String path) {
        java.nio.file.Path filePath = java.nio.file.Paths.get(path);
        return java.nio.file.Files.exists(filePath);
    }

    private byte[] getStaticFile(String path) {
        java.nio.file.Path filePath = java.nio.file.Paths.get(path);
        try {
            return java.nio.file.Files.readAllBytes(filePath);
        } catch (IOException e) {
            return new byte[0];
        }
    }

    private String buildMimeType(String path) {
        if (path.endsWith(".html"))
            return "text/html";
        if (path.endsWith(".css"))
            return "text/css";
        if (path.endsWith(".js"))
            return "application/javascript";
        if (path.endsWith(".png"))
            return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
            return "image/jpeg";
        if (path.endsWith(".gif"))
            return "image/gif";
        if (path.endsWith(".svg"))
            return "image/svg+xml";
        if (path.endsWith(".ico"))
            return "image/x-icon";
        if (path.endsWith(".mp4"))
            return "video/mp4";
        if (path.endsWith(".json"))
            return "application/json";
        return "text/plain";
    }

    public Response handleRequest(Request request) {
        Handler handler = routes.getOrDefault(request.getPath(), new HashMap<>()).get(request.getMethod());
        Response response = new Response();
        String staticPath = this.STATIC_PATH + request.getPath();

        if (handler != null) {
            handler.handle(request, response);
        } else if (staticFileExists(staticPath)) {
            String mimeType = buildMimeType(staticPath);
            response.setStatusCode(200);
            response.setHeader("Content-Type", mimeType);
            response.setBody(getStaticFile(staticPath));
        } else {
            response.setStatusCode(404);
            response.setStatusMessage("Not Found");
            response.setBody("Static file or handler for " + request.getPath() + " not found");
        }

        return response;
    }

    public void writeResponse(OutputStream output, Response response) throws IOException {
        output.write(("HTTP/1.1 " + response.getStatusCode() + " " + response.getStatusMessage() + "\r\n").getBytes());
        for (HashMap.Entry<String, String> header : response.getHeaders().entrySet()) {
            output.write((header.getKey() + ": " + header.getValue() + "\r\n").getBytes());
        }
        output.write("\r\n".getBytes());
        output.write(response.getBody());
    }

    public void start() {
        System.out.println("[*] Server started on port " + PORT);
        System.out.println("[*] Serving static files from " + STATIC_PATH);

        try (ServerSocket socket = new ServerSocket(PORT)) {
            while (true) {
                try (Socket clientSocket = socket.accept();
                        BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        OutputStream output = clientSocket.getOutputStream()) {

                    Request request = Request.fromBufferedReader(input);
                    Response response = handleRequest(request);

                    writeResponse(output, response);
                } catch (IOException e) {
                    System.out.println("[*] Connection error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("[*] Error starting server: " + e.getMessage());
        }
    }
}
