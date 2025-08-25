package web;

import web.server.Server;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {

        Server server = new Server(8080, "src/main/resources/static");

        server.get("/ping", (request, response) -> {
            response.setBody("pong");
        });

        server.start();
    }
}
