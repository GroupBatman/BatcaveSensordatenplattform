package main.java.batcaveSensor.models.services;

import main.java.batcaveSensor.models.dtos.Measurement;
import main.java.batcaveSensor.models.dtos.MeasurementStatistics;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.DoubleSummaryStatistics;

public class MeasurementService
{
    private final List<Measurement> measurements = new ArrayList<>();

    public void addMeasurements(List<Measurement> newMeasurements)
    {
        measurements.addAll(
                Objects.requireNonNull(newMeasurements)
        );
    }

    public void replaceMeasurements(List<Measurement> newMeasurements)
    {
        measurements.clear();

        measurements.addAll(
                Objects.requireNonNull(newMeasurements)
        );
    }

    public List<Measurement> getAllMeasurements()
    {
        return List.copyOf(measurements);
    }

    public List<Measurement> getLatestMeasurements()
    {
        Map<String, Measurement> latest = new LinkedHashMap<>();

        for (Measurement measurement : measurements)
        {
            String key = measurement.getSensorId() + "|" +
                    measurement.getMeasurementType();

            Measurement existing = latest.get(key);

            if (existing == null ||
                    measurement.getTimestamp().isAfter(
                            existing.getTimestamp()))
            {
                latest.put(key, measurement);
            }
        }

        return new ArrayList<>(latest.values());
    }

    public List<String> getMeasurementTypes()
    {
        return measurements.stream()
                .map(Measurement::getMeasurementType)
                .distinct()
                .sorted()
                .toList();
    }

    public MeasurementStatistics getStatistics(String measurementType)
    {
        DoubleSummaryStatistics statistics = measurements.stream()
                .filter(m -> m.getMeasurementType().equals(measurementType))
                .mapToDouble(Measurement::getValue)
                .summaryStatistics();

        if (statistics.getCount() == 0)
        {
            throw new IllegalStateException(
                    "No measurements available for " + measurementType
            );
        }

        return new MeasurementStatistics(
                statistics.getMin(),
                statistics.getMax(),
                statistics.getAverage(),
                (int) statistics.getCount()
        );
    }
}