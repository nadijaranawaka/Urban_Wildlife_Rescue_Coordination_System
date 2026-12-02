package service;

import java.util.logging.Logger;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;
import java.util.logging.Level;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Handler;

public class LoggingService {

    private static final Logger logger = Logger.getLogger("");

    public static void initializeLogging() throws IOException {

        for (Handler handler : logger.getHandlers()) {
            logger.removeHandler(handler);
            handler.close();
        }

        Files.createDirectories(Path.of("logs"));

        FileHandler fileHandler = new FileHandler("logs/system.log", false);

        fileHandler.setFormatter(new SimpleFormatter());
        fileHandler.setLevel(Level.ALL);

        logger.addHandler(fileHandler);
        logger.setLevel(Level.INFO);
    }
}