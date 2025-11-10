package org.example.server.templates;

public class Response {
    private String response;
    private String reason;
    private String value;

    public Response(String response, String reason, String value) {
        this.response = response;
        this.reason = reason;
        this.value = value;
    }
}
