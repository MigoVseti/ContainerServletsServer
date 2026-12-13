package Server;

import Server.Model.HttpResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class HttpResponseWriter {

    public static void write(
            HttpResponse response,
            OutputStream output
    ) throws IOException {

        byte[] body = response.getBody();

        response.setHeader(
                "Content-Length",
                String.valueOf(body.length)
        );

        response.setHeader(
                "Connection",
                "close"
        );

        StringBuilder headers = new StringBuilder();

        headers.append(response.getVersion())
                .append(" ")
                .append(response.getStatusCode().getCode())
                .append(" ")
                .append(response.getStatusCode().getReason())
                .append("\r\n");

        response.getHeaders().forEach((name, values) -> {
            for (String value : values) {
                headers.append(name)
                        .append(": ")
                        .append(value)
                        .append("\r\n");
            }
        });

        headers.append("\r\n");

        output.write(
                headers.toString().getBytes(
                        StandardCharsets.ISO_8859_1
                )
        );

        output.write(body);
        output.flush();
    }
}