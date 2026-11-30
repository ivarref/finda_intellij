package com.github.ivarref.ideafinda;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicBoolean;

public class SimpleLog {
    private static final Path LOG_FILE = Paths.get(System.getProperty("user.home"), "pluggy.log");

    private static final AtomicBoolean firstWrite = new AtomicBoolean(true);

    public static void log(String msg) {
        try {
            synchronized (LOG_FILE) {
                if (firstWrite.get()) {
                    Files.writeString(LOG_FILE, "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                    firstWrite.set(false);
                }
                Files.writeString(LOG_FILE, msg + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
        } catch (IOException ignored) {
        }
    }
}
