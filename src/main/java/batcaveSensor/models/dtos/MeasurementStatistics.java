package main.java.batcaveSensor.models.dtos;

public class MeasurementStatistics
{
    private final double minimum;
    private final double maximum;
    private final double average;
    private final int count;

    public MeasurementStatistics(
            double minimum,
            double maximum,
            double average,
            int count)
    {
        this.minimum = minimum;
        this.maximum = maximum;
        this.average = average;
        this.count = count;
    }

    public double getMinimum()
    {
        return minimum;
    }

    public double getMaximum()
    {
        return maximum;
    }

    public double getAverage()
    {
        return average;
    }

    public int getCount()
    {
        return count;
    }
}