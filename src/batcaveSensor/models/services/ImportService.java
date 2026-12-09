package batcaveSensor.models.services;

import batcaveSensor.models.adapters.MeasurementSource;
import batcaveSensor.models.dtos.Measurement;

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