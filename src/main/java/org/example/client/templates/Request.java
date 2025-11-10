package org.example.client.templates;

public class Request {
    private String type;
    private String key;
    private String value;

    public Request(String type, String key, String value) {
        this.type = type;
        this.key = key;
        this.value = value;
    }
}
