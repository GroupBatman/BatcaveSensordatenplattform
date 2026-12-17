package batcaveSensor.controller;

public class Constants {
	public static String CSVPATH = "data/sensors.csv";
	public static String JSONPATH = "data/sensors.json";
	public static String PROPRIATERYPATH = "data/sensors.txt";
	public static String REPOSAVEPATH = "data/measurements.csv";
	public static String LOGPATH = "logs/import-errors.log";
	
	
	public static final String TYPE_TEMPERATURE_C = "TEMPERATURE_C";
    public static final String TYPE_HUMIDITY_PERCENT = "HUMIDITY_PERCENT";
    
    public static final String BOM = "\uFEFF";

    public static final String DELIMITER1 = "\t";
    public static final String DELIMITER2 = ";";
    public static final String DELIMITER3 = ",";

    public static final String LINEDELIMITER = "\\R";

    public static final String SENSORCOL = "sensor";
    public static final String TIMESTAMPCAOL = "timestamp";
    public static final String TEMPCOL = "temp_c";
    public static final String HUMIDITYCOL = "humidity_pct";
}