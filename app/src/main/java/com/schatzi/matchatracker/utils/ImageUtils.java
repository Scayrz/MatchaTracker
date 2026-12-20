package com.schatzi.matchatracker.utils;

import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;

import com.schatzi.matchatracker.R;

import java.io.File;

public class ImageUtils {

    public static void loadImage(ImageView imageView, String path) {
        if (path == null || path.isEmpty()) {
            imageView.setVisibility(View.GONE);
            return;
        }
        imageView.setVisibility(View.VISIBLE);
        if (path.startsWith("content://")) {
            imageView.setImageURI(Uri.parse(path));
        } else if (path.startsWith("file://")) {
            imageView.setImageURI(Uri.parse(path));
        } else {
            File file = new File(path);
            if (file.exists()) {
                imageView.setImageURI(Uri.fromFile(file));
            } else {
                imageView.setImageURI(Uri.parse(path));
            }
        }
    }

    public static void showFullImageDialog(Context context, String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) return;
        Dialog dialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_full_image);
        ImageView fullImageView = dialog.findViewById(R.id.fullImageView);
        ImageButton btnClose = dialog.findViewById(R.id.btnClose);

        loadImage(fullImageView, imagePath);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        fullImageView.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
