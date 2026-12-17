package batcaveSensor.models.sources;

import batcaveSensor.models.dtos.Measurement;
import java.util.List;

public interface MeasurementParser
{
    List<Measurement> parse(String rawData);
}