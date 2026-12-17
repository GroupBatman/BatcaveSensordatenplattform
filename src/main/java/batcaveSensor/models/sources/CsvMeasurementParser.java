
package batcaveSensor.models.sources;

import batcaveSensor.models.dtos.Measurement;
import batcaveSensor.models.services.ErrorLogger;
import batcaveSensor.controller.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class CsvMeasurementParser implements MeasurementParser
{
    private final ErrorLogger logger;

    public CsvMeasurementParser(ErrorLogger logger)
    {
        this.logger = logger;
    }

    @Override
    public List<Measurement> parse(String rawData)
    {
        List<Measurement> measurements = new ArrayList<>();

        if (rawData == null || rawData.isBlank())
        {
            logger.logError("CSV", "Empty input");
            return measurements;
        }

        String[] lines = rawData.split(Constants.LINEDELIMITER);

        if (lines.length < 2)
        {
            logger.logError("CSV", "Missing data or header");
            return measurements;
        }

        // BOM entfernen, falls vorhanden
        String headerLine = lines[0].replace(Constants.BOM, "").trim();

        // Trennzeichen automatisch erkennen
        String delimiter;

        if (headerLine.contains(Constants.DELIMITER1))
        {
            delimiter = Constants.DELIMITER1;
        }
        else if (headerLine.contains(Constants.DELIMITER2))
        {
            delimiter = Constants.DELIMITER2;
        }
        else if (headerLine.contains(Constants.DELIMITER3))
        {
            delimiter = Constants.DELIMITER3;
        }
        else
        {
            logger.logError("CSV", "Unknown delimiter");
            return measurements;
        }

        String[] headers = headerLine.split(
                Pattern.quote(delimiter), -1
        );

        Map<String, Integer> columns = new HashMap<>();

        for (int i = 0; i < headers.length; i++)
        {
            columns.put(
                    headers[i].trim().toLowerCase(Locale.ROOT),
                    i
            );
        }

        int sensorIndex = columns.getOrDefault(Constants.SENSORCOL, -1);
        int timestampIndex = columns.getOrDefault(Constants.TIMESTAMPCAOL, -1);
        int temperatureIndex = columns.getOrDefault(Constants.TEMPCOL, -1);
        int humidityIndex = columns.getOrDefault(Constants.HUMIDITYCOL, -1);

        if (sensorIndex < 0 ||
                timestampIndex < 0 ||
                temperatureIndex < 0 ||
                humidityIndex < 0)
        {
            logger.logError("CSV", "Invalid or incomplete header");
            return measurements;
        }

        int requiredColumns = Math.max(
                Math.max(sensorIndex, timestampIndex),
                Math.max(temperatureIndex, humidityIndex)
        );

        for (int i = 1; i < lines.length; i++)
        {
            if (lines[i].isBlank())
            {
                continue;
            }

            String[] parts = lines[i].split(
                    Pattern.quote(delimiter), -1
            );

            if (parts.length <= requiredColumns)
            {
                logger.logError(
                        "CSV - Line " + (i + 1),
                        "Not enough columns"
                );
                continue;
            }

            String sensorId = parts[sensorIndex].trim();

            LocalDateTime timestamp;

            try
            {
                if (sensorId.isBlank())
                {
                    throw new IllegalArgumentException(
                            "Missing sensor ID"
                    );
                }

                timestamp = LocalDateTime.parse(
                        parts[timestampIndex].trim()
                );
            }
            catch (Exception e)
            {
                logger.logError(
                        "CSV - Line " + (i + 1),
                        e.getMessage()
                );
                continue;
            }

            // Temperatur verarbeiten
            addMeasurement(
                    measurements,
                    sensorId,
                    timestamp,
                    parts[temperatureIndex],
                    Constants.TYPE_TEMPERATURE_C,
                    false,
                    i + 1
            );

            // Luftfeuchtigkeit verarbeiten
            addMeasurement(
                    measurements,
                    sensorId,
                    timestamp,
                    parts[humidityIndex],
                    Constants.TYPE_HUMIDITY_PERCENT,
                    true,
                    i + 1
            );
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
            double value = Double.parseDouble(rawValue.trim());

            if (!Double.isFinite(value))
            {
                throw new IllegalArgumentException(
                        "Value is not finite"
                );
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
                    "CSV - Line " + lineNumber +
                            " - " + measurementType,
                    e.getMessage()
            );
        }
    }
}
