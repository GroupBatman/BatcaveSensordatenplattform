package main.java.batcaveSensor.models.dtos;

import java.time.LocalDateTime;

public class Measurement
{
    public static final String TYPE_TEMPERATURE_C = "TEMPERATURE_C";
    public static final String TYPE_HUMIDITY_PERCENT = "HUMIDITY_PERCENT";

    private final LocalDateTime timestamp;
    private final String sensorId;
    private final String measurementType;
    private final double value;

    public Measurement(
            LocalDateTime timestamp,
            String sensorId,
            String measurementType,
            double value)
    {
        if (timestamp == null ||
                sensorId == null ||
                measurementType == null ||
                sensorId.isBlank() ||
                measurementType.isBlank() ||
                !Double.isFinite(value))
        {
            throw new IllegalArgumentException("Invalid measurement data");
        }

        this.timestamp = timestamp;
        this.sensorId = sensorId;
        this.measurementType = measurementType;
        this.value = value;
    }

    public LocalDateTime getTimestamp()
    {
        return timestamp;
    }

    public String getSensorId()
    {
        return sensorId;
    }

    public String getMeasurementType()
    {
        return measurementType;
    }

    public double getValue()
    {
        return value;
    }

    @Override
    public String toString()
    {
        return timestamp + " | " +
                sensorId + " | " +
                measurementType + " | " +
                value;
    }
}