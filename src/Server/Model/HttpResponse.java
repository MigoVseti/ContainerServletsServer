package Server.Model;

import Server.Enums.HttpStatusCode;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class HttpResponse {

    private String version = "HTTP/1.1";

    private HttpStatusCode statusCode =
            HttpStatusCode.OK;

    private final Map<String, List<String>> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

    private final ByteArrayOutputStream body =
            new ByteArrayOutputStream();

    private final PrintWriter writer =
            new PrintWriter(
                    new OutputStreamWriter(
                            body,
                            StandardCharsets.UTF_8
                    )
            );

    public void setContentType(String contentType) {
        setHeader("Content-Type", contentType);
    }

    public PrintWriter getWriter() {
        return writer;
    }

    public void setHeader(String name, String value) {
        headers.put(name, new ArrayList<>(List.of(value)));
    }

    public void setStatusCode(HttpStatusCode statusCode) {
        this.statusCode = statusCode;
    }

    public String getVersion() {
        return version;
    }

    public HttpStatusCode getStatusCode() {
        return statusCode;
    }

    public Map<String, List<String>> getHeaders() {
        return headers;
    }

    public byte[] getBody() {
        writer.flush();
        return body.toByteArray();
    }
}
