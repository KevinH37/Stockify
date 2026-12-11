package sv.edu.itca.appcoleccion;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

/**
 * Adapter para miniaturas. Tiene una interfaz pública OnThumbClick y setListener.
 */
public class ImageThumbAdapter extends RecyclerView.Adapter<ImageThumbAdapter.VH> {

    public interface OnThumbClick {
        void onThumbClick(String ruta);
    }

    private final Context context;
    private List<String> rutas;
    private OnThumbClick listener;

    public ImageThumbAdapter(Context context, List<String> rutas) {
        this.context = context;
        this.rutas = rutas;
    }

    public void setListener(OnThumbClick l) {
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_image_simple, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        if (rutas == null || position < 0 || position >= rutas.size()) {
            holder.iv.setImageResource(R.drawable.ic_placeholder);
            return;
        }

        String ruta = rutas.get(position);
        android.util.Log.d("ThumbAdapter", "onBind position=" + position + " ruta=" + ruta);

        if (ruta == null || ruta.isEmpty()) {
            holder.iv.setImageResource(R.drawable.ic_placeholder);
        } else {
            try {
                Uri uri = Uri.parse(ruta);
                if (ruta.startsWith("/")) {
                    java.io.File f = new java.io.File(ruta);
                    if (f.exists()) {
                        Glide.with(context).load(f).placeholder(R.drawable.ic_placeholder).error(R.drawable.ic_placeholder).centerCrop().into(holder.iv);
                    } else {
                        android.util.Log.w("ThumbAdapter", "Archivo no existe: " + ruta);
                        holder.iv.setImageResource(R.drawable.ic_placeholder);
                    }
                } else {
                    Glide.with(context).load(uri).placeholder(R.drawable.ic_placeholder).error(R.drawable.ic_placeholder).centerCrop().into(holder.iv);
                }
            } catch (Exception e) {
                android.util.Log.e("ThumbAdapter", "Error al parsear/cargar ruta: " + ruta, e);
                holder.iv.setImageResource(R.drawable.ic_placeholder);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            try {
                // Primero preferimos listener (actividad le asigna uno)
                if (listener != null) {
                    listener.onThumbClick(ruta);
                    return;
                }

                // Si no hay listener, intentar llamar a actividad conocida
                if (context instanceof sv.edu.itca.appcoleccion.ConsolaDetailActivity) {
                    ((sv.edu.itca.appcoleccion.ConsolaDetailActivity) context).setMainImage(ruta);
                    return;
                } else if (context instanceof sv.edu.itca.appcoleccion.VideojuegoDetailActivity) {
                    ((sv.edu.itca.appcoleccion.VideojuegoDetailActivity) context).setMainImage(ruta);
                    return;
                } else if (context instanceof sv.edu.itca.appcoleccion.ui.coins.MonedaDetailActivity) {
                    ((sv.edu.itca.appcoleccion.ui.coins.MonedaDetailActivity) context).setMainImage(ruta);
                    return;
                }

                // Fallback directo: si existe ImageView con id ivImagenPrincipal lo actualizamos
                android.widget.ImageView iv = ((android.app.Activity) context).findViewById(R.id.ivImagenPrincipal);
                if (iv == null) iv = ((android.app.Activity) context).findViewById(R.id.ivImagenPrincipalMoneda);
                if (iv != null) {
                    Uri uriGrande = null;
                    try { uriGrande = Uri.parse(ruta); } catch (Exception ignore) { uriGrande = null; }
                    if (ruta != null && ruta.startsWith("/")) {
                        java.io.File f = new java.io.File(ruta);
                        if (f.exists()) Glide.with(context).load(f).centerCrop().into(iv);
                        else iv.setImageResource(R.drawable.ic_placeholder);
                    } else if (uriGrande != null) {
                        Glide.with(context).load(uriGrande).centerCrop().into(iv);
                    } else {
                        java.io.File f = new java.io.File(ruta);
                        if (f.exists()) Glide.with(context).load(f).centerCrop().into(iv);
                        else iv.setImageResource(R.drawable.ic_placeholder);
                    }
                }
            } catch (Exception ex) {
                android.util.Log.e("ThumbAdapter", "Error al manejar click thumb: " + ruta, ex);
            }
        });
    }

    @Override
    public int getItemCount() {
        return rutas == null ? 0 : rutas.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        VH(@NonNull View itemView) {
            super(itemView);
            iv = itemView.findViewById(R.id.imageViewSimple);
        }
    }

    public void updateData(List<String> nuevasRutas) {
        this.rutas = nuevasRutas;
        notifyDataSetChanged();
    }
}
