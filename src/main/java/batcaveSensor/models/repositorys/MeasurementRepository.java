package main.java.batcaveSensor.models.repositorys;

import main.java.batcaveSensor.models.dtos.Measurement;

import java.io.IOException;
import java.util.List;

public interface MeasurementRepository
{
    void saveMeasurements(List<Measurement> measurements)
            throws IOException;

    List<Measurement> loadMeasurements() throws IOException;
}