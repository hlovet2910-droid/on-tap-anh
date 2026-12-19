package com.hlovet.ontap;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileNotFoundException;

// Cấp Uri content:// cho app camera ghi ảnh vào cacheDir/photos (không cần AndroidX FileProvider).
public class PhotoProvider extends ContentProvider {
    static final String AUTHORITY = "com.hlovet.ontap.photo";

    static File dir(Context c) {
        File d = new File(c.getCacheDir(), "photos");
        d.mkdirs();
        return d;
    }

    static Uri uriFor(Context c, File f) {
        return new Uri.Builder().scheme("content").authority(AUTHORITY).appendPath(f.getName()).build();
    }

    static File fileFor(Context c, Uri u) {
        String n = u.getLastPathSegment();
        return new File(dir(c), n == null ? "cam.jpg" : n);
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        // Vài app camera hỏi tên/dung lượng trước khi ghi; trả cursor thay vì null để khỏi crash.
        File f = fileFor(getContext(), uri);
        MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE}, 1);
        c.addRow(new Object[]{f.getName(), f.length()});
        return c;
    }

    @Override
    public String getType(Uri uri) {
        return "image/jpeg";
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return fileFor(getContext(), uri).delete() ? 1 : 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        // Tôn trọng mode: mở "r" chỉ đọc (nếu truncate cả khi đọc thì file bị xoá trắng).
        int flags = mode != null && mode.startsWith("r")
            ? ParcelFileDescriptor.MODE_READ_ONLY
            : ParcelFileDescriptor.MODE_READ_WRITE | ParcelFileDescriptor.MODE_CREATE | ParcelFileDescriptor.MODE_TRUNCATE;
        return ParcelFileDescriptor.open(fileFor(getContext(), uri), flags);
    }
}
