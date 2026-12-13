package Server;

import Server.Enums.HttpStatusCode;
import Server.Model.HttpResponse;
import Server.Servlet.HttpServlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class Dispatcher {

    private final Map<String, HttpServlet> servlets =
            new HashMap<>();

    public void register(
            String path,
            HttpServlet servlet
    ) {
        servlets.put(path, servlet);
    }

    public void dispatch(
            Parser.HttpRequest request,
            HttpResponse response
    ) throws IOException {

        String path = request.path();

        // Убираем query string из URL
        int queryIndex = path.indexOf('?');

        if (queryIndex != -1) {
            path = path.substring(0, queryIndex);
        }

        HttpServlet servlet = servlets.get(path);

        if (servlet == null) {
            response.setStatusCode(HttpStatusCode.NOT_FOUND);
            response.getWriter().println("404 Not Found");
            return;
        }

        servlet.service(request, response);
    }
}
