package main.java.batcaveSensor.models.adapters;

import main.java.batcaveSensor.models.dtos.Measurement;
import main.java.batcaveSensor.models.sources.DataSource;
import main.java.batcaveSensor.models.sources.MeasurementParser;

import java.io.IOException;
import java.util.List;

public class CsvMeasurementAdapter implements MeasurementSource
{
    private final DataSource dataSource;
    private final MeasurementParser parser;

    public CsvMeasurementAdapter(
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