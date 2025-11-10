package org.example.client.templates;

import com.google.gson.JsonObject;

public class Request {
    private String type;
    private String[] key;
    private String value;
    private JsonObject jsonObjectValue;

    public Request(String type, String[] key, String value) {
        this.type = type;
        this.key = key;
        this.value = value;
    }

    public Request(String type, String[] key, JsonObject jsonObjectValue) {
        this.type = type;
        this.key = key;
        this.jsonObjectValue = jsonObjectValue;
    }
}
