package main.java.batcaveSensor.models.adapters;

import main.java.batcaveSensor.models.dtos.Measurement;

import java.io.IOException;
import java.util.List;

public interface MeasurementSource
{
    List<Measurement> readMeasurements() throws IOException;
}