package sv.edu.itca.appcoleccion;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class FullscreenImageActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fullscreen_image);

        ImageView iv = findViewById(R.id.ivFullscreen);
        String ruta = getIntent().getStringExtra("image_uri");
        if (ruta == null || ruta.isEmpty()) {
            iv.setImageResource(R.drawable.ic_placeholder);
            return;
        }
        try {
            Uri uri = Uri.parse(ruta);
            if (ruta.startsWith("/")) {
                java.io.File f = new java.io.File(ruta);
                if (f.exists()) {
                    Glide.with(this).load(f).into(iv);
                    return;
                }
            }
            Glide.with(this).load(uri).into(iv);
        } catch (Exception e) {
            iv.setImageResource(R.drawable.ic_placeholder);
        }
    }
}