package net.sourceforge.opencamera.sharing;

import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;

/** Utility for sharing a completed media file; call after the file has been closed. */
public final class WhatsAppShare {
    private static final String WA = "com.whatsapp";
    private static final String W4B = "com.whatsapp.w4b";
    private WhatsAppShare() {}

    public static Uri uriForFile(Context context, File file) {
        return FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
    }

    public static void share(Context context, Uri uri, String mimeType, String caption) {
        if (uri == null) throw new IllegalArgumentException("Media URI kosong");
        PackageManager pm = context.getPackageManager();
        boolean hasWa = installed(pm, WA), hasBusiness = installed(pm, W4B);
        if (!hasWa && !hasBusiness) throw new IllegalStateException("WhatsApp tidak ditemukan");
        Intent[] alternatives = new Intent[hasWa && hasBusiness ? 2 : 1];
        int i = 0;
        if (hasWa) alternatives[i++] = shareIntent(uri, mimeType, caption, WA);
        if (hasBusiness) alternatives[i] = shareIntent(uri, mimeType, caption, W4B);
        Intent chooser = Intent.createChooser(alternatives[0], "Kirim melalui WhatsApp");
        if (alternatives.length > 1) {
            Intent[] extra = new Intent[alternatives.length - 1];
            System.arraycopy(alternatives, 1, extra, 0, extra.length);
            chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, extra);
        }
        chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        context.startActivity(chooser);
    }
    private static Intent shareIntent(Uri uri, String mimeType, String caption, String pkg) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setPackage(pkg);
        intent.setType(mimeType);
        intent.putExtra(Intent.EXTRA_STREAM, uri);
        intent.putExtra(Intent.EXTRA_TEXT, caption == null ? "" : caption);
        intent.setClipData(ClipData.newUri(null, "Open Camera media", uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }
    private static boolean installed(PackageManager pm, String pkg) {
        try { pm.getPackageInfo(pkg, 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }
}
