package org.example.server.templates;

import com.google.gson.JsonObject;

public class ClientRequest {
    private String type;
    private String[] key;
    private String value;
    private JsonObject jsonObjectValue;

    public ClientRequest(String type, String[] key, String value) {
        this.type = type;
        this.key = key;
        this.value = value;
    }

    public ClientRequest(String type, String[] key, JsonObject jsonObjectValue) {
        this.type = type;
        this.key = key;
        this.jsonObjectValue = jsonObjectValue;
    }

    public String getType() {
        return type;
    }

    public String[] getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }

    public JsonObject getJsonObjectValue() {
        return jsonObjectValue;
    }
}
