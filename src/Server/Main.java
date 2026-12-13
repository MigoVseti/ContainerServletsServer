import Server.Dispatcher;
import Server.HttpResponseWriter;
import Server.Model.HttpResponse;
import Server.Parser;
import Server.Servlet.HelloServlet;

import static Server.Parser.parse;

void main(String[] args) throws IOException {

    Dispatcher dispatcher = new Dispatcher();

    dispatcher.register(
            "/hello",
            new HelloServlet()
    );

    try (ServerSocket server = new ServerSocket(8080)) {

        System.out.println("Server started");

        while (true) {

            Socket socket = server.accept();

            try (socket) {

                socket.setSoTimeout(15000);

                Parser.HttpRequest request =
                        Parser.parse(socket.getInputStream());

                if (request == null) {
                    continue;
                }

                HttpResponse response = new HttpResponse();

                dispatcher.dispatch(request, response);

                HttpResponseWriter.write(
                        response,
                        socket.getOutputStream()
                );

            } catch (IOException e) {

                System.out.println(
                        "Connection error: " + e.getMessage()
                );
            }
        }
    }
}
