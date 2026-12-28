package net.sourceforge.opencamera.stamp;

import android.location.Location;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Immutable formatter shared by preview, photo and video stamp integrations. */
public final class LocationStamp {
    private LocationStamp() {}

    public static final class AddressData {
        public final String street, dusun, desa, kecamatan, kabupaten;
        public AddressData(String street, String dusun, String desa,
                           String kecamatan, String kabupaten) {
            this.street = clean(street);
            this.dusun = clean(dusun);
            this.desa = clean(desa);
            this.kecamatan = clean(kecamatan);
            this.kabupaten = clean(kabupaten);
        }
        public static AddressData empty() { return new AddressData(null, null, null, null, null); }
    }

    public static String build(String customText, AddressData address,
                               Location location, long timestamp) {
        StringBuilder out = new StringBuilder();
        append(out, customText);
        if (address != null) {
            append(out, address.street);
            append(out, address.dusun == null ? null : "Dusun " + address.dusun);
            append(out, address.desa == null ? null : "Desa/Kelurahan " + address.desa);
            append(out, address.kecamatan == null ? null : "Kecamatan " + address.kecamatan);
            append(out, address.kabupaten == null ? null : address.kabupaten);
        }
        if (location != null) {
            append(out, String.format(Locale.US, "Latitude: %.6f", location.getLatitude()));
            append(out, String.format(Locale.US, "Longitude: %.6f", location.getLongitude()));
        }
        append(out, "Waktu: " + new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", new Locale("id", "ID")).format(new Date(timestamp)));
        return out.toString().trim();
    }

    public static String buildWhatsAppCaption(String customText, AddressData address,
                                               Location location, long timestamp) {
        StringBuilder out = new StringBuilder("Dokumentasi Open Camera\n");
        if (clean(customText) != null) out.append("\nKeterangan: ").append(customText.trim()).append('\n');
        String details = build(null, address, location, timestamp);
        if (!details.isEmpty()) out.append(details);
        return out.toString().trim();
    }

    private static void append(StringBuilder out, String value) {
        String v = clean(value);
        if (v != null) { if (out.length() > 0) out.append('\n'); out.append(v); }
    }
    private static String clean(String value) {
        if (value == null) return null;
        String v = value.trim();
        if (v.isEmpty() || v.equalsIgnoreCase("Unnamed Road")) return null;
        return v;
    }
}
