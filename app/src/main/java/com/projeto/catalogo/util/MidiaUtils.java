package com.projeto.catalogo.util;

import android.content.Context;
import android.net.Uri;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Utilitário para captura, cópia e gerenciamento seguro de fotos da câmera e galeria. */
public final class MidiaUtils {

    private MidiaUtils() {
    }

    public static Uri criarUriFotoTemp(Context context) {
        try {
            String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
            String imageFileName = "JPEG_" + timeStamp + "_";
            File storageDir = new File(context.getCacheDir(), "camera_photos");
            if (!storageDir.exists()) {
                storageDir.mkdirs();
            }
            File image = File.createTempFile(imageFileName, ".jpg", storageDir);
            String authority = context.getPackageName() + ".fileprovider";
            return FileProvider.getUriForFile(context, authority, image);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String salvarFotoLocal(Context context, Uri uriOrigem) {
        if (context == null || uriOrigem == null) return null;
        try {
            File pastaFotos = new File(context.getFilesDir(), "post_images");
            if (!pastaFotos.exists()) {
                pastaFotos.mkdirs();
            }
            String nomeArquivo = "POST_" + System.currentTimeMillis() + ".jpg";
            File arquivoDestino = new File(pastaFotos, nomeArquivo);

            try (InputStream in = context.getContentResolver().openInputStream(uriOrigem);
                 OutputStream out = new FileOutputStream(arquivoDestino)) {
                if (in == null) return null;
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
            return arquivoDestino.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
