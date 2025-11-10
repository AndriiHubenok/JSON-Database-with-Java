package org.example.server;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.server.templates.Response;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class DatabaseService {
    private static final File FILE_DATABASE = new  File(System.getProperty("user.dir") + "/src/main/java/org/example/server/data/db.json");
    private static JsonObject database;
    private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    static {
        try {
            Path path = FILE_DATABASE.toPath();

            if (!Files.exists(path)) {
                Files.createDirectories(path.getParent());
                Files.createFile(path);
                database = new JsonObject();
            } else {
                String content = Files.readString(path).trim();

                database = content.isEmpty()
                        ? new JsonObject()
                        : JsonParser.parseString(content).getAsJsonObject();
            }

        } catch (IOException e) {
            throw new RuntimeException("Failed to load database file: " + FILE_DATABASE.getAbsolutePath(), e);
        }
    }

    public String set(String[] key, JsonElement value){
        Response response;
        lock.writeLock().lock();
        try {
            database.add(key[0], value);
            updateDatabase();
            response = new Response("OK", null, (String) null);
        } finally {
            lock.writeLock().unlock();
        }
        return new Gson().toJson(response);
    }

    public String get(String[] key){
        Response response;
        JsonObject answer = findElement(key);

        if(answer.get(key[key.length - 1]) == null){
            response = new Response("ERROR", "No such key", (String) null);

        } else if(answer.get(key[key.length - 1]).isJsonObject()){
            response = new Response("OK", null, answer.getAsJsonObject(key[key.length - 1]));

        } else{
            response = new Response("OK", null, answer.get(key[key.length - 1]).getAsString());
        }

        return new Gson().toJson(response);
    }

    public String delete(String[] key){
        Response response;
        JsonObject answer = findElement(key);

        if(answer.get(key[key.length - 1]) == null){
            response = new Response("ERROR", "No such key", (String) null);
        } else {
            answer.remove(key[key.length - 1]);
            response = new Response("OK", null, (String) null);
        }

        updateDatabase();

        return new Gson().toJson(response);
    }

    private JsonObject findElement(String[] key){
        JsonObject object = database;

        for(int i = 0; i < key.length - 1; i++){
            if(object.has(key[i])){
                object = object.getAsJsonObject(key[i]);
            } else {
                return null;
            }
        }
        return object;
    }

    private void updateDatabase(){
        lock.writeLock().lock();
        try(PrintWriter printWriter = new PrintWriter(FILE_DATABASE)){
            printWriter.println(new Gson().toJson(database));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
