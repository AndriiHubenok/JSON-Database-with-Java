package org.example.client;

import com.beust.jcommander.JCommander;
import com.beust.jcommander.Parameter;

public class Main {
    @Parameter(names = "-t", description = "Type of request")
    static String type;

    @Parameter(names = "-k", description = "Index of the cell")
    static String key;

    @Parameter(names = "-v", description = "Message to set")
    static String value;

    @Parameter(names = "-in", description = "File of requests")
    static String filename;

    public static void main(String[] args) {
        Main main = new Main();
        JCommander.newBuilder()
                .addObject(main)
                .build()
                .parse(args);

        ClientDB clientDB = new ClientDB();
        if(filename == null && key != null) {
            key = key.replaceAll("\\[", "");
            key = key.replaceAll("]", "");
            String[] keys = key.split(",");
            clientDB.launch(type, keys, value, filename);
        } else {
            clientDB.launch(type, null, value, filename);
        }

    }
}
