package main.java.batcaveSensor.models.sources;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class JsonDataSource implements DataSource
{
    private final Path filePath;

    public JsonDataSource(String filePath)
    {
        this.filePath = Path.of(filePath);
    }

    @Override
    public String readData() throws IOException
    {
        return Files.readString(filePath);
    }
}