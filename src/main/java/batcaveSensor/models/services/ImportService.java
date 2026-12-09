package main.java.batcaveSensor.models.services;

import main.java.batcaveSensor.models.adapters.MeasurementSource;
import main.java.batcaveSensor.models.dtos.Measurement;

import java.io.IOException;
import java.util.List;

public class ImportService
{
    public List<Measurement> importMeasurements(
            MeasurementSource source) throws IOException
    {
        return source.readMeasurements();
    }
}