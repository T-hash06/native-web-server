package web;

import web.server.WebServer;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        // Professor Benavides, you can also construct the server by calling
        // new Server().port(port).staticPath(staticPath)
        WebServer server = new WebServer(8080, "src/main/resources/static");

        server.get("/ping", (request, response) -> {
            response.setBody("GET pong");
        });

        server.post("/ping", (request, response) -> {
            response.setBody("POST pong");
        });

        server.patch("/ping", (request, response) -> {
            response.setBody("PATCH pong".getBytes());
        });

        server.start();
    }
}
