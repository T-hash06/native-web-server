package web.server;

@FunctionalInterface
public interface Handler {
    void handle(Request request, Response response);
}
