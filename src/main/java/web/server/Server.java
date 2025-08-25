
package web.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class Server {
    private final int PORT;
    private final String STATIC_PATH;
    private final HashMap<String, HashMap<HttpMethod, Handler>> routes;

    public Server(int port, String staticPath) {
        this.PORT = port;
        this.STATIC_PATH = staticPath;
        this.routes = new HashMap<>();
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

    public Response handleRequest(Request request) {
        Handler handler = routes.getOrDefault(request.getPath(), new HashMap<>()).get(request.getMethod());
        Response response = new Response();

        if (handler != null) {
            handler.handle(request, response);
        } else {
            response.setStatusCode(404);
            response.setBody("Not Found");
        }

        return response;
    }

    public void writeResponse(OutputStream output, Response response) throws IOException {
        output.write(("HTTP/1.1 " + response.getStatusCode() + " " + response.getStatusMessage() + "\r\n").getBytes());
        for (HashMap.Entry<String, String> header : response.getHeaders().entrySet()) {
            output.write((header.getKey() + ": " + header.getValue() + "\r\n").getBytes());
        }
        output.write(("\r\n" + response.getBody()).getBytes());
    }

    public void start() {
        System.out.println("Server started on port " + PORT);
        System.out.println("Serving static files from " + STATIC_PATH);

        try (ServerSocket socket = new ServerSocket(PORT)) {
            while (true) {
                try (Socket clientSocket = socket.accept();
                        BufferedReader input = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                        OutputStream output = clientSocket.getOutputStream()) {

                    Request request = Request.fromBufferedReader(input);
                    Response response = handleRequest(request);

                    writeResponse(output, response);
                } catch (IOException e) {
                    System.out.println("Connection error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error starting server: " + e.getMessage());
        }
    }
}
