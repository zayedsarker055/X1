package com.x1.assistant.device;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.util.Log;

public final class DeviceInfoRepository implements DeviceInfoSource {
    private static final long LOW_RAM_THRESHOLD_BYTES = 2L * 1024 * 1024 * 1024;

    private final Context appContext;

    public DeviceInfoRepository(Context context) {
        this.appContext = context.getApplicationContext();
    }

    public boolean shouldUseLowRamProfile() {
        ActivityManager manager =
                (ActivityManager) appContext.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) {
            return true;
        }

        ActivityManager.MemoryInfo memoryInfo = new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(memoryInfo);
        return manager.isLowRamDevice() || memoryInfo.totalMem <= LOW_RAM_THRESHOLD_BYTES;
    }

    @Override
    public DeviceSnapshot readSnapshot() {
        ActivityManager.MemoryInfo memoryInfo = readMemoryInfo();
        long[] storage = readStorageInfo();
        BatteryState batteryState = readBatteryState();

        return new DeviceSnapshot(
                Build.MANUFACTURER,
                Build.MODEL,
                Build.VERSION.RELEASE,
                Build.VERSION.SDK_INT,
                Build.SUPPORTED_ABIS.length == 0 ? null : Build.SUPPORTED_ABIS[0],
                memoryInfo == null ? null : memoryInfo.totalMem,
                memoryInfo == null ? null : memoryInfo.availMem,
                storage == null ? null : storage[0],
                storage == null ? null : storage[1],
                batteryState.percent,
                batteryState.charging,
                readNetworkState());
    }

    private ActivityManager.MemoryInfo readMemoryInfo() {
        ActivityManager manager =
                (ActivityManager) appContext.getSystemService(Context.ACTIVITY_SERVICE);
        if (manager == null) {
            return null;
        }
        ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
        manager.getMemoryInfo(info);
        return info;
    }

    private long[] readStorageInfo() {
        try {
            StatFs stats = new StatFs(Environment.getDataDirectory().getAbsolutePath());
            return new long[] {stats.getTotalBytes(), stats.getAvailableBytes()};
        } catch (IllegalArgumentException | SecurityException exception) {
            Log.w("X1", "Unable to read app storage information", exception);
            return null;
        }
    }

    private BatteryState readBatteryState() {
        Intent intent = appContext.registerReceiver(
                null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (intent == null) {
            return new BatteryState(null, null);
        }

        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        Integer percent = level >= 0 && scale > 0
                ? Math.round(level * 100f / scale)
                : null;

        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        Boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL
                ? Boolean.TRUE
                : status == BatteryManager.BATTERY_STATUS_DISCHARGING
                        || status == BatteryManager.BATTERY_STATUS_NOT_CHARGING
                                ? Boolean.FALSE
                                : null;
        return new BatteryState(percent, charging);
    }

    private Boolean readNetworkState() {
        ConnectivityManager manager =
                (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return null;
        }
        Network activeNetwork = manager.getActiveNetwork();
        if (activeNetwork == null) {
            return false;
        }
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(activeNetwork);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    private static final class BatteryState {
        private final Integer percent;
        private final Boolean charging;

        private BatteryState(Integer percent, Boolean charging) {
            this.percent = percent;
            this.charging = charging;
        }
    }
}
