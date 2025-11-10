package org.example.server;

import com.google.gson.Gson;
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

    public String set(String key, String value){
        Response response;
        database.addProperty(key, value);
        response = new Response("OK", null, null);

        updateDatabase();
        return new Gson().toJson(response);
    }

    public String get(String key){
        Response response;
        if(database.has(key)){
            response = new Response("OK", null, database.get(key).getAsString());
        } else {
            response = new Response("ERROR", "No such key", null);
        }
        return new Gson().toJson(response);
    }

    public String delete(String key){
        Response response;
        if(database.has(key)){
            database.remove(key);
            response = new Response("OK", null, null);
        } else{
            response = new Response("ERROR", "No such key", null);
        }

        updateDatabase();

        return new Gson().toJson(response);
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
