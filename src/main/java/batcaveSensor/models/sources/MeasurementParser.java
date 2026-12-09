package main.java.batcaveSensor.models.sources;

import main.java.batcaveSensor.models.dtos.Measurement;
import java.util.List;

public interface MeasurementParser
{
    List<Measurement> parse(String rawData);
}