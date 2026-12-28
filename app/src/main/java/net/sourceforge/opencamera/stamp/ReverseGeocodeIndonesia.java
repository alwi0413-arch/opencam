package net.sourceforge.opencamera.stamp;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/** Call reverseGeocode only from a worker thread. */
public final class ReverseGeocodeIndonesia {
    private ReverseGeocodeIndonesia() {}

    public static LocationStamp.AddressData reverseGeocode(Context context, Location location) {
        if (context == null || location == null || !Geocoder.isPresent())
            return LocationStamp.AddressData.empty();
        try {
            Geocoder geocoder = new Geocoder(context.getApplicationContext(), new Locale("id", "ID"));
            List<Address> results = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (results == null || results.isEmpty()) return LocationStamp.AddressData.empty();
            Address a = results.get(0);
            String street = first(a.getThoroughfare(), a.getFeatureName());
            // Field meanings vary by geocoder backend; only use fields with conservative labels.
            String dusun = a.getSubLocality();
            // Android's Address model does not expose Indonesian village and
            // subdistrict levels consistently. subAdminArea is usually the
            // county/regency level; adminArea is commonly the province, so do
            // not mislabel adminArea as Kabupaten/Kota.
            String desa = null;
            String kecamatan = null;
            String kabupaten = first(a.getSubAdminArea(), a.getLocality());
            if (same(dusun, kabupaten)) dusun = null;
            return new LocationStamp.AddressData(street, dusun, desa, kecamatan, kabupaten);
        } catch (IOException | IllegalArgumentException ignored) {
            return LocationStamp.AddressData.empty();
        }
    }
    private static String first(String a, String b) { return valid(a) ? a : (valid(b) ? b : null); }
    private static boolean valid(String s) { return s != null && !s.trim().isEmpty() && !s.equalsIgnoreCase("Unnamed Road"); }
    private static boolean same(String a, String b) { return a != null && b != null && a.trim().equalsIgnoreCase(b.trim()); }
}
