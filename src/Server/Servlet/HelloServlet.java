package Server.Servlet;

import Server.Model.HttpResponse;
import Server.Parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class HelloServlet extends HttpServlet {

    @Override
    protected void doGet(
            Parser.HttpRequest request,
            HttpResponse response
    ) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        response.getWriter().println(
                "<h1>Hello from Servlet!</h1>"
        );
    }

    @Override
    protected void doPost(Parser.HttpRequest request, HttpResponse response) throws IOException {

    }
}