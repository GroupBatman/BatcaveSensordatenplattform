package batcaveSensor.models.sources;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import batcaveSensor.models.dtos.Measurement;
import batcaveSensor.models.repositorys.MeasurementRepository;
import batcaveSensor.models.services.ErrorLogger;
import batcaveSensor.models.sources.MeasurementParser;
import batcaveSensor.controller.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class JsonMeasurementParser implements MeasurementParser
{
    private final ErrorLogger logger;
    private final ObjectMapper mapper = new ObjectMapper();

    public JsonMeasurementParser(ErrorLogger logger)
    {
        this.logger = logger;
    }

    @Override
    public List<Measurement> parse(String rawData)
    {
        List<Measurement> measurements = new ArrayList<>();

        try
        {
            JsonNode root = mapper.readTree(rawData);

            if (root == null || !root.isArray())
            {
                logger.logError("JSON", "Root must be an array");
                return measurements;
            }

            int index = 0;

            for (JsonNode node : root)
            {
                index++;

                String deviceId = node.path("deviceId").asText();

                LocalDateTime timestamp;

                try
                {
                    if (deviceId.isBlank() ||
                            node.path("time").isMissingNode())
                    {
                        throw new IllegalArgumentException(
                                "Missing deviceId or time"
                        );
                    }

                    timestamp = LocalDateTime.parse(
                            node.path("time").asText()
                    );
                }
                catch (Exception e)
                {
                    logger.logError(
                            "JSON - Record " + index,
                            e.getMessage()
                    );
                    continue;
                }

                JsonNode values = node.path("measurements");

                if (!values.isObject())
                {
                    logger.logError(
                            "JSON - Record " + index,
                            "Missing measurements object"
                    );
                    continue;
                }

                addTemperature(
                        measurements,
                        deviceId,
                        timestamp,
                        values.path("temperatureKelvin"),
                        index
                );

                addHumidity(
                        measurements,
                        deviceId,
                        timestamp,
                        values.path("humidityFraction"),
                        index
                );
            }
        }
        catch (Exception e)
        {
            logger.logError("JSON", "Invalid JSON: " + e.getMessage());
        }

        return measurements;
    }

    private void addTemperature(
            List<Measurement> measurements,
            String deviceId,
            LocalDateTime timestamp,
            JsonNode node,
            int index)
    {
        try
        {
            if (!node.isNumber())
            {
                throw new IllegalArgumentException(
                        "Invalid temperatureKelvin"
                );
            }

            double kelvin = node.asDouble();

            if (!Double.isFinite(kelvin) || kelvin <= 0)
            {
                throw new IllegalArgumentException(
                        "Invalid Kelvin value"
                );
            }

            double celsius = kelvin - 273.15;

            measurements.add(new Measurement(
                    timestamp,
                    deviceId,
                    Constants.TYPE_TEMPERATURE_C,
                    celsius
            ));
        }
        catch (Exception e)
        {
            logger.logError(
                    "JSON - Record " + index + " - Temperature",
                    e.getMessage()
            );
        }
    }

    private void addHumidity(
            List<Measurement> measurements,
            String deviceId,
            LocalDateTime timestamp,
            JsonNode node,
            int index)
    {
        try
        {
            if (!node.isNumber())
            {
                throw new IllegalArgumentException(
                        "Invalid humidityFraction"
                );
            }

            double fraction = node.asDouble();

            if (!Double.isFinite(fraction) ||
                    fraction < 0 ||
                    fraction > 1)
            {
                throw new IllegalArgumentException(
                        "Humidity fraction must be between 0 and 1"
                );
            }

            double percentage = fraction * 100;

            measurements.add(new Measurement(
                    timestamp,
                    deviceId,
                    Constants.TYPE_HUMIDITY_PERCENT,
                    percentage
            ));
        }
        catch (Exception e)
        {
            logger.logError(
                    "JSON - Record " + index + " - Humidity",
                    e.getMessage()
            );
        }
    }
}