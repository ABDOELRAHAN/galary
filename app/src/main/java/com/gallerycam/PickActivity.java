package com.gallerycam;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import java.io.InputStream;
import java.io.OutputStream;

public class PickActivity extends Activity {
    private Uri outUri;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        outUri = getIntent().getParcelableExtra(MediaStore.EXTRA_OUTPUT);
        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
        i.setType("image/*");
        i.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(i, "اختار صورة"), 1);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) {
            setResult(RESULT_CANCELED);
            finish();
            return;
        }
        Uri src = data.getData();
        try {
            if (outUri != null) {
                InputStream in = getContentResolver().openInputStream(src);
                OutputStream out = getContentResolver().openOutputStream(outUri, "wt");
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                out.flush(); out.close(); in.close();
                setResult(RESULT_OK);
            } else {
                BitmapFactory.Options o = new BitmapFactory.Options();
                o.inSampleSize = 4;
                Bitmap bmp = BitmapFactory.decodeStream(getContentResolver().openInputStream(src), null, o);
                setResult(RESULT_OK, new Intent().putExtra("data", bmp).setData(src));
            }
        } catch (Exception e) {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}
