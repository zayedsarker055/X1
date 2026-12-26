package com.x1.assistant.device;

public final class DeviceSnapshot {
    private final String manufacturer;
    private final String model;
    private final String androidRelease;
    private final int apiLevel;
    private final String primaryAbi;
    private final Long totalRamBytes;
    private final Long availableRamBytes;
    private final Long totalStorageBytes;
    private final Long availableStorageBytes;
    private final Integer batteryPercent;
    private final Boolean charging;
    private final Boolean networkConnected;

    public DeviceSnapshot(
            String manufacturer,
            String model,
            String androidRelease,
            int apiLevel,
            String primaryAbi,
            Long totalRamBytes,
            Long availableRamBytes,
            Long totalStorageBytes,
            Long availableStorageBytes,
            Integer batteryPercent,
            Boolean charging,
            Boolean networkConnected) {
        this.manufacturer = manufacturer;
        this.model = model;
        this.androidRelease = androidRelease;
        this.apiLevel = apiLevel;
        this.primaryAbi = primaryAbi;
        this.totalRamBytes = totalRamBytes;
        this.availableRamBytes = availableRamBytes;
        this.totalStorageBytes = totalStorageBytes;
        this.availableStorageBytes = availableStorageBytes;
        this.batteryPercent = batteryPercent;
        this.charging = charging;
        this.networkConnected = networkConnected;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getModel() {
        return model;
    }

    public String getAndroidRelease() {
        return androidRelease;
    }

    public int getApiLevel() {
        return apiLevel;
    }

    public String getPrimaryAbi() {
        return primaryAbi;
    }

    public Long getTotalRamBytes() {
        return totalRamBytes;
    }

    public Long getAvailableRamBytes() {
        return availableRamBytes;
    }

    public Long getTotalStorageBytes() {
        return totalStorageBytes;
    }

    public Long getAvailableStorageBytes() {
        return availableStorageBytes;
    }

    public Integer getBatteryPercent() {
        return batteryPercent;
    }

    public Boolean isCharging() {
        return charging;
    }

    public Boolean isNetworkConnected() {
        return networkConnected;
    }
}
