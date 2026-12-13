package Server.Servlet;

import Server.Enums.HttpStatusCode;
import Server.Model.HttpResponse;
import Server.Parser;

import java.io.IOException;

public class HttpServlet {

    public final void service(
            Parser.HttpRequest request,
            HttpResponse response
    ) throws IOException {

        switch (request.method()) {

            case "GET" -> doGet(request, response);

            case "POST" -> doPost(request, response);

            default -> {
                response.setStatusCode(
                        HttpStatusCode.METHOD_NOT_ALLOWED
                );
                response.setHeader("Allow", "GET, POST");
                response.getWriter().println("Method Not Allowed");
            }
        }
    }

    protected void doGet(
            Parser.HttpRequest request,
            HttpResponse response
    ) throws IOException {
        response.setStatusCode(
                HttpStatusCode.METHOD_NOT_ALLOWED
        );
    }

    protected void doPost(
            Parser.HttpRequest request,
            HttpResponse response
    ) throws IOException {
        response.setStatusCode(
                HttpStatusCode.METHOD_NOT_ALLOWED
        );
    }
}