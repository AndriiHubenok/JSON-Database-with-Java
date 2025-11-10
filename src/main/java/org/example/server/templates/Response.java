package org.example.server.templates;

import com.google.gson.JsonObject;

public class Response {
    private String response;
    private String reason;
    private String value;
    private JsonObject jsonObjectValue;

    public Response(String response, String reason, String value) {
        this.response = response;
        this.reason = reason;
        this.value = value;
    }

    public Response(String response, String reason, JsonObject jsonObjectValue) {
        this.response = response;
        this.reason = reason;
        this.jsonObjectValue = jsonObjectValue;
    }
}
