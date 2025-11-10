package org.example.client;

import com.google.gson.*;
import org.example.client.templates.Request;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.util.stream.StreamSupport;

public class ClientDB {

    private static final String SERVER_ADDRESS = "127.0.0.1";
    private static final int SERVER_PORT = 1337;

    public void launch(String type, String[] key, String value, String filename) {
        System.out.println("Client started!");
        try (
                Socket socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                DataInputStream input = new DataInputStream(socket.getInputStream());
                DataOutputStream output  = new DataOutputStream(socket.getOutputStream())
        ) {
            Request request = null;

            if(filename != null){
                filename = System.getProperty("user.dir") + "/src/main/java/org/example/client/data/" + filename;
                JsonObject obj = readJsonFile(filename);

                if(obj.get("type") != null){
                    type = obj.get("type").getAsString();
                }
                if(obj.get("key") != null){
                    if(obj.get("key").isJsonArray()){
                        key = StreamSupport.stream(obj.get("key").getAsJsonArray().spliterator(), false)
                                .map(JsonElement::getAsString)
                                .toArray(String[]::new);
                    } else {
                        JsonArray jsonArray = new JsonArray();
                        jsonArray.add(obj.get("key").getAsString());
                        key = StreamSupport.stream(jsonArray.spliterator(), false)
                                .map(JsonElement::getAsString)
                                .toArray(String[]::new);
                    }
                }
                if(obj.get("value") != null){
                    if(obj.get("value").isJsonObject()){
                        request = new Request(type, key, obj.getAsJsonObject("value"));
                    } else {
                        value = obj.get("value").getAsString();
                        request = new Request(type, key, value);
                    }
                } else {
                    request = new Request(type, key, value);
                }
            } else {
                request = new Request(type, key, value);
            }

            String msg = new Gson().toJson(request);

            output.writeUTF(msg);
            System.out.println("Sent: " + msg);
            String receivedMsg = input.readUTF();
            System.out.println("Received: " + receivedMsg);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private JsonObject readJsonFile(String filename){
        try {
            String content = Files.readString(new File(filename).toPath());
            if (content.isBlank()) {
                return new JsonObject();
            }
            return JsonParser.parseString(content).getAsJsonObject();
        } catch (IOException e) {
            throw new RuntimeException("Failed to read JSON file: " + filename, e);
        }
    }

}
