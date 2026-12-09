package main.java.batcaveSensor.models.sources;

import java.io.IOException;

public interface DataSource
{
    String readData() throws IOException;
}