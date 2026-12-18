package  batcaveSensor.models.adapters;

import  batcaveSensor.models.dtos.Measurement;
import  batcaveSensor.models.sources.DataSource;
import  batcaveSensor.models.sources.MeasurementParser;

import java.io.IOException;
import java.util.List;

public class ProprietaryMeasurementAdapter implements MeasurementSource
{
    private final DataSource dataSource;
    private final MeasurementParser parser;

    public ProprietaryMeasurementAdapter(
            DataSource dataSource,
            MeasurementParser parser)
    {
        this.dataSource = dataSource;
        this.parser = parser;
    }

    @Override
    public List<Measurement> readMeasurements() throws IOException
    {
        String rawData = dataSource.readData();
        return parser.parse(rawData);
    }
}