package main.java.batcaveSensor.models.sources;







import main.java.batcaveSensor.models.dtos.Measurement;
import main.java.batcaveSensor.models.services.ErrorLogger;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ProprietaryMeasurementParser implements MeasurementParser
{
    private final ErrorLogger logger;

    public ProprietaryMeasurementParser(ErrorLogger logger)
    {
        this.logger = logger;
    }

    @Override
    public List<Measurement> parse(String rawData)
    {
        List<Measurement> measurements = new ArrayList<>();

        if (rawData == null || rawData.isBlank())
        {
            logger.logError("Proprietary", "Empty input");
            return measurements;
        }

        String[] lines = rawData.split("\\R");

        for (int i = 0; i < lines.length; i++)
        {
            if (lines[i].isBlank())
            {
                continue;
            }

            String[] parts = lines[i].split("\\|", -1);

            if (parts.length < 4)
            {
                logger.logError(
                        "Proprietary - Line " + (i + 1),
                        "Invalid record structure"
                );
                continue;
            }

            String sensorId = parts[0].trim();
            LocalDateTime timestamp;

            try
            {
                if (sensorId.isBlank())
                {
                    throw new IllegalArgumentException("Missing sensor ID");
                }

                timestamp = LocalDateTime.parse(parts[1].trim());
            }
            catch (Exception e)
            {
                logger.logError(
                        "Proprietary - Line " + (i + 1),
                        e.getMessage()
                );
                continue;
            }

            for (int j = 2; j < parts.length; j++)
            {
                String field = parts[j].trim();

                int separatorIndex = field.indexOf('=');

                if (separatorIndex < 0)
                {
                    logger.logError(
                            "Proprietary - Line " + (i + 1),
                            "Invalid field: " + field
                    );
                    continue;
                }

                String key = field.substring(0, separatorIndex).trim();
                String rawValue = field.substring(separatorIndex + 1).trim();

                if (key.equals("T"))
                {
                    addMeasurement(
                            measurements,
                            sensorId,
                            timestamp,
                            rawValue,
                            Measurement.TYPE_TEMPERATURE_C,
                            false,
                            i + 1
                    );
                }
                else if (key.equals("H"))
                {
                    addMeasurement(
                            measurements,
                            sensorId,
                            timestamp,
                            rawValue,
                            Measurement.TYPE_HUMIDITY_PERCENT,
                            true,
                            i + 1
                    );
                }
                else
                {
                    logger.logError(
                            "Proprietary - Line " + (i + 1),
                            "Unknown measurement: " + key
                    );
                }
            }
        }

        return measurements;
    }

    private void addMeasurement(
            List<Measurement> measurements,
            String sensorId,
            LocalDateTime timestamp,
            String rawValue,
            String measurementType,
            boolean humidity,
            int lineNumber)
    {
        try
        {
            double value = Double.parseDouble(rawValue);

            if (!Double.isFinite(value))
            {
                throw new IllegalArgumentException("Value is not finite");
            }

            if (humidity && (value < 0 || value > 100))
            {
                throw new IllegalArgumentException(
                        "Humidity must be between 0 and 100"
                );
            }

            measurements.add(new Measurement(
                    timestamp,
                    sensorId,
                    measurementType,
                    value
            ));
        }
        catch (Exception e)
        {
            logger.logError(
                    "Proprietary - Line " + lineNumber +
                            " - " + measurementType,
                    e.getMessage()
            );
        }
    }
}