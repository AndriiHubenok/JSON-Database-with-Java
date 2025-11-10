package org.example.server;

import com.google.gson.*;
import org.example.server.templates.ClientRequest;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServerDB {

    private static final int PORT = 1337;
    private final static int POOL_SIZE = 4;
    private final DatabaseService databaseService = new DatabaseService();
    private boolean isWorking;

    public void launch() {
        isWorking = true;
        try (ServerSocket serverSocket = new ServerSocket(PORT)){
            System.out.println("Server started!");
            ExecutorService executor = Executors.newFixedThreadPool(POOL_SIZE);

            while (isWorking) {
                try {
                    Socket client = serverSocket.accept();
                    executor.submit(() -> handleClient(client));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            executor.shutdown();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void handleClient(Socket client) {
        try (Socket socket = client;
             DataInputStream input = new DataInputStream(socket.getInputStream());
             DataOutputStream output = new DataOutputStream(socket.getOutputStream())) {

            String msg = input.readUTF();
            System.out.println("Received: " + msg);

            String outputMsg = analyseRequest(msg);
            output.writeUTF(outputMsg);

            System.out.println("Sent: " + outputMsg);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String analyseRequest(String msg) {
        ClientRequest req = new Gson().fromJson(msg, ClientRequest.class);

        if("get".equals(req.getType())){
            return databaseService.get(req.getKey());

        } else if("set".equals(req.getType())){
            JsonElement valueElement;
            if (req.getJsonObjectValue() != null) {
                valueElement = req.getJsonObjectValue();
            } else {
                try {
                    valueElement = JsonParser.parseString(req.getValue());
                } catch (JsonSyntaxException e) {
                    valueElement = new JsonPrimitive(req.getValue());
                }
            }
            return databaseService.set(req.getKey(), valueElement);

        } else if("delete".equals(req.getType())){
            return databaseService.delete(req.getKey());

        } else if("exit".equals(req.getType())){
            isWorking = false;
            return "exit";
        }

        return "ERROR";
    }
}
