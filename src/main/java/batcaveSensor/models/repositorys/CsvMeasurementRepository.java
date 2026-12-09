package main.java.batcaveSensor.models.repositorys;

import main.java.batcaveSensor.models.dtos.Measurement;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CsvMeasurementRepository implements MeasurementRepository
{
    private final Path filePath;

    public CsvMeasurementRepository(String filePath)
    {
        this.filePath = Path.of(filePath);
    }

    @Override
    public void saveMeasurements(List<Measurement> measurements)
            throws IOException
    {
        Path parent = filePath.getParent();

        if (parent != null)
        {
            Files.createDirectories(parent);
        }

        List<String> lines = new ArrayList<>();

        lines.add("timestamp,sensorId,measurementType,value");

        for (Measurement measurement : measurements)
        {
            lines.add(
                    measurement.getTimestamp() + "," +
                    measurement.getSensorId() + "," +
                    measurement.getMeasurementType() + "," +
                    measurement.getValue()
            );
        }

        Files.write(
                filePath,
                lines,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE
        );
    }

    @Override
    public List<Measurement> loadMeasurements() throws IOException
    {
        List<Measurement> measurements = new ArrayList<>();

        if (!Files.exists(filePath))
        {
            return measurements;
        }

        List<String> lines = Files.readAllLines(
                filePath,
                StandardCharsets.UTF_8
        );

        for (int i = 1; i < lines.size(); i++)
        {
            if (lines.get(i).isBlank())
            {
                continue;
            }

            String[] parts = lines.get(i).split(",", -1);

            if (parts.length != 4)
            {
                throw new IOException(
                        "Invalid stored record at line " + (i + 1)
                );
            }

            try
            {
                Measurement measurement = new Measurement(
                        LocalDateTime.parse(parts[0].trim()),
                        parts[1].trim(),
                        parts[2].trim(),
                        Double.parseDouble(parts[3].trim())
                );

                measurements.add(measurement);
            }
            catch (Exception e)
            {
                throw new IOException(
                        "Could not load record at line " + (i + 1),
                        e
                );
            }
        }

        return measurements;
    }
}