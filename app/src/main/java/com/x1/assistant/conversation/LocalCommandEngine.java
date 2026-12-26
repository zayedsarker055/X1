package com.x1.assistant.conversation;

import com.x1.assistant.device.DeviceInfoSource;
import com.x1.assistant.device.DeviceSnapshot;

import java.util.Locale;

public final class LocalCommandEngine {
    private final DeviceInfoSource deviceInfoSource;

    public LocalCommandEngine(DeviceInfoSource deviceInfoSource) {
        this.deviceInfoSource = deviceInfoSource;
    }

    public LocalCommandResult process(String input) {
        String normalized = input == null ? "" : input.trim().toLowerCase(Locale.ROOT);
        boolean bangla = containsBangla(normalized);
        if (normalized.isEmpty()) {
            return new LocalCommandResult(true,
                    bangla ? "একটি প্রশ্ন বা স্থানীয় কমান্ড লিখুন।"
                            : "Type a question or a local command.");
        }
        if (containsAny(normalized, "help", "সাহায্য", "কী করতে পারো")) {
            String response = bangla
                    ? "ইন্টারনেট ছাড়াই ডিভাইসের তথ্য, ব্যাটারি, মেমোরি, স্টোরেজ ও নেটওয়ার্ক "
                            + "দেখাতে পারি। ক্লাউড AI এখনো সেটআপ করা হয়নি।"
                    : "I can show device details, battery, memory, storage, and network status "
                            + "without internet. Cloud AI is not configured yet.";
            return new LocalCommandResult(true, response);
        }

        if (containsAny(normalized, "battery", "charge", "ব্যাটারি")) {
            DeviceSnapshot snapshot = deviceInfoSource.readSnapshot();
            return new LocalCommandResult(true, formatBattery(snapshot, bangla));
        }
        if (containsAny(normalized, "memory", "ram", "র‍্যাম", "মেমোরি")) {
            DeviceSnapshot snapshot = deviceInfoSource.readSnapshot();
            return new LocalCommandResult(true, formatMemory(snapshot, bangla));
        }
        if (containsAny(normalized, "storage", "disk", "স্টোরেজ")) {
            DeviceSnapshot snapshot = deviceInfoSource.readSnapshot();
            return new LocalCommandResult(true, formatStorage(snapshot, bangla));
        }
        if (containsAny(normalized, "network", "internet", "connection", "নেটওয়ার্ক")) {
            DeviceSnapshot snapshot = deviceInfoSource.readSnapshot();
            return new LocalCommandResult(true, bangla
                    ? "নেটওয়ার্ক: " + formatNetwork(snapshot, true) + "।"
                    : "Network: " + formatNetwork(snapshot, false) + ".");
        }
        if (containsAny(normalized, "device", "phone", "about", "ডিভাইস", "ফোন")) {
            DeviceSnapshot snapshot = deviceInfoSource.readSnapshot();
            return new LocalCommandResult(true, formatDevice(snapshot, bangla));
        }
        String response = bangla
                ? "ইন্টারনেট ছাড়াই স্থানীয় ডিভাইস কমান্ড ব্যবহার করতে পারবেন। এই মাইলস্টোনে "
                        + "ক্লাউড AI সেটআপ করা নেই, তাই আপনার বার্তা কোথাও পাঠানো হয়নি।"
                : "I’m offline-ready for local device commands, but cloud AI is not configured "
                        + "in this milestone. I did not send your message anywhere.";
        return new LocalCommandResult(false, response);
    }

    private String formatDevice(DeviceSnapshot snapshot, boolean bangla) {
        StringBuilder text = new StringBuilder();
        text.append(bangla ? "ডিভাইস: " : "Device: ")
                .append(value(snapshot.getManufacturer()))
                .append(' ')
                .append(value(snapshot.getModel()))
                .append(bangla ? "\nঅ্যান্ড্রয়েড: " : "\nAndroid: ")
                .append(value(snapshot.getAndroidRelease()))
                .append(" (API ")
                .append(snapshot.getApiLevel())
                .append(bangla ? ")\nব্যাটারি: " : ")\nBattery: ")
                .append(formatBatteryValue(snapshot, bangla))
                .append(bangla ? "\nমেমোরি: " : "\nMemory: ")
                .append(formatMemoryValue(snapshot, bangla))
                .append(bangla ? "\nস্টোরেজ: " : "\nStorage: ")
                .append(formatStorageValue(snapshot, bangla))
                .append(bangla ? "\nনেটওয়ার্ক: " : "\nNetwork: ")
                .append(formatNetwork(snapshot, bangla));
        if (snapshot.getPrimaryAbi() != null) {
            text.append("\nCPU ABI: ").append(snapshot.getPrimaryAbi());
        }
        return text.toString();
    }

    private String formatBattery(DeviceSnapshot snapshot, boolean bangla) {
        String result = (bangla ? "ব্যাটারি: " : "Battery: ")
                + formatBatteryValue(snapshot, bangla);
        if (snapshot.isCharging() != null) {
            result += bangla
                    ? snapshot.isCharging() ? " (চার্জ হচ্ছে)।" : " (চার্জ হচ্ছে না)।"
                    : snapshot.isCharging() ? " (charging)." : " (not charging).";
        }
        return result;
    }

    private String formatMemory(DeviceSnapshot snapshot, boolean bangla) {
        return (bangla ? "মেমোরি: " : "Memory: ")
                + formatMemoryValue(snapshot, bangla) + (bangla ? "।" : ".");
    }

    private String formatStorage(DeviceSnapshot snapshot, boolean bangla) {
        return (bangla ? "স্টোরেজ: " : "Storage: ")
                + formatStorageValue(snapshot, bangla) + (bangla ? "।" : ".");
    }

    private String formatBatteryValue(DeviceSnapshot snapshot, boolean bangla) {
        return snapshot.getBatteryPercent() == null
                ? unavailable(bangla)
                : snapshot.getBatteryPercent() + "%";
    }

    private String formatMemoryValue(DeviceSnapshot snapshot, boolean bangla) {
        if (snapshot.getTotalRamBytes() == null || snapshot.getAvailableRamBytes() == null) {
            return unavailable(bangla);
        }
        return bangla
                ? formatBytes(snapshot.getAvailableRamBytes()) + " উপলব্ধ, মোট "
                        + formatBytes(snapshot.getTotalRamBytes())
                : formatBytes(snapshot.getAvailableRamBytes()) + " available of "
                        + formatBytes(snapshot.getTotalRamBytes());
    }

    private String formatStorageValue(DeviceSnapshot snapshot, boolean bangla) {
        if (snapshot.getTotalStorageBytes() == null
                || snapshot.getAvailableStorageBytes() == null) {
            return unavailable(bangla);
        }
        return bangla
                ? formatBytes(snapshot.getAvailableStorageBytes()) + " উপলব্ধ, মোট "
                        + formatBytes(snapshot.getTotalStorageBytes())
                : formatBytes(snapshot.getAvailableStorageBytes()) + " available of "
                        + formatBytes(snapshot.getTotalStorageBytes());
    }

    private String formatNetwork(DeviceSnapshot snapshot, boolean bangla) {
        if (snapshot.isNetworkConnected() == null) {
            return unavailable(bangla);
        }
        return bangla
                ? snapshot.isNetworkConnected() ? "সংযুক্ত" : "সংযুক্ত নয়"
                : snapshot.isNetworkConnected() ? "connected" : "not connected";
    }

    private String unavailable(boolean bangla) {
        return bangla ? "পাওয়া যায়নি" : "unavailable";
    }

    private String formatBytes(long bytes) {
        return String.format(Locale.getDefault(), "%.1f GB", bytes / 1_073_741_824d);
    }

    private String value(String value) {
        return value == null || value.trim().isEmpty() ? "unavailable" : value;
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsBangla(String text) {
        return text.codePoints().anyMatch(codePoint -> codePoint >= 0x0980 && codePoint <= 0x09FF);
    }
}
