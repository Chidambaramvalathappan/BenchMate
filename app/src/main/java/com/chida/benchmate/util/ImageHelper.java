package com.chida.benchmate.util;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;


import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ImageHelper {

    public static final int REQUEST_IMAGE_CAPTURE = 1002;
    public static final int REQUEST_IMAGE_PICK = 1003;
    
    private static String currentPhotoPath;

    public static void dispatchTakePictureIntent(Activity activity) {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(activity.getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile(activity);
            } catch (Exception ex) {
                Log.e("ImageHelper", "Error creating image file", ex);
            }
            if (photoFile != null) {
                // Ensure we use a valid authority (usually package name + .fileprovider)
                Uri photoURI = Uri.fromFile(photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                activity.startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    public static void dispatchPickImageIntent(Activity activity) {
        Intent pickIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickIntent.setType("image/*");
        activity.startActivityForResult(pickIntent, REQUEST_IMAGE_PICK);
    }

    private static File createImageFile(Context context) throws Exception {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        if (storageDir == null) {
            storageDir = context.getFilesDir();
        }
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    public static String handleCameraResult() {
        return currentPhotoPath;
    }

    public static String handleGalleryResult(Context context, Uri selectedImage) {
        try {
            InputStream is = context.getContentResolver().openInputStream(selectedImage);
            if (is != null) {
                File photoFile = createImageFile(context);
                FileOutputStream fos = new FileOutputStream(photoFile);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = is.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
                fos.close();
                is.close();
                return photoFile.getAbsolutePath();
            }
        } catch (Exception e) {
            Log.e("ImageHelper", "Error copying gallery image", e);
        }
        return null;
    }
}
