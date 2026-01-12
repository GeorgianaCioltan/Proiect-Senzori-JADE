package ro.upb.sensors.model;

import java.time.LocalDateTime;

public class SensorReading {
    private final String sensorId;
    private final String sensorType;
    private final String unit;
    private final double value;
    private final String mode; // PERIODIC / MANUAL
    private final LocalDateTime timestamp;

    public SensorReading(String sensorId, String sensorType, String unit, double value, String mode, LocalDateTime timestamp) {
        this.sensorId = sensorId;
        this.sensorType = sensorType;
        this.unit = unit;
        this.value = value;
        this.mode = mode;
        this.timestamp = timestamp;
    }

    public String getSensorId() { return sensorId; }
    public String getSensorType() { return sensorType; }
    public String getUnit() { return unit; }
    public double getValue() { return value; }
    public String getMode() { return mode; }
    public LocalDateTime getTimestamp() { return timestamp; }

    @Override
    public String toString() {
        return timestamp + "," + sensorId + "," + sensorType + "," + value + "," + unit + "," + mode;
    }
}
