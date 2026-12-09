package batcaveSensor.models.services;

<<<<<<< Updated upstream
public class FileErrorLogger {

}
=======
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FileErrorLogger implements ErrorLogger
{
    private static final Logger LOGGER =
            Logger.getLogger(FileErrorLogger.class.getName());

    private final Path logFile;

    public FileErrorLogger(String filePath)
    {
        this.logFile = Path.of(filePath);
    }

    @Override
    public void logError(String source, String message)
    {
        String entry = LocalDateTime.now() +
                " | " + source +
                " | " + message +
                System.lineSeparator();

        try
        {
            Path parent = logFile.getParent();

            if (parent != null)
            {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    logFile,
                    entry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        }
        catch (IOException e)
        {
            LOGGER.log(Level.SEVERE, "Could not write error log", e);
        }
    }
}
>>>>>>> Stashed changes
