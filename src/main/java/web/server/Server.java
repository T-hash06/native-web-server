
package web.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private final int PORT;
    private final String STATIC_PATH;

    public Server(int port, String staticPath) {
        this.PORT = port;
        this.STATIC_PATH = staticPath;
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

                    System.out.println(request);
                    System.out.println();
                } catch (IOException e) {
                    System.out.println("Connection error: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.out.println("Error starting server: " + e.getMessage());
        }
    }
}
