package sv.edu.itca.appcoleccion;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Plataforma;
import sv.edu.itca.appcoleccion.models.Videojuego;

public class VideojuegoAdapter extends RecyclerView.Adapter<VideojuegoAdapter.VideojuegoViewHolder>
        implements android.widget.Filterable {

    private final java.util.List<Videojuego> data = new java.util.ArrayList<>();     // visible
    private final java.util.List<Videojuego> allData = new java.util.ArrayList<>();  // copia completa
    private final OnItemClickListener listener;
    private final NumberFormat currencyFormat;
    private final PlataformaDAO plataformaDAO;
    private final ImagenDAO imagenDAO;

    public interface OnItemClickListener {
        void onItemClick(Videojuego videojuego);
    }

    public VideojuegoAdapter(List<Videojuego> videojuegos, OnItemClickListener listener, Context context) {
        this.listener = listener;

        // CUMPLE LA PROMESA: Inicializa los campos 'final' usando el Context recibido
        this.plataformaDAO = new PlataformaDAO(context);
        this.imagenDAO = new ImagenDAO(context);

        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "SV"));
        this.currencyFormat.setMaximumFractionDigits(2);
        this.currencyFormat.setMinimumFractionDigits(2);

        updateData(videojuegos); // <- carga data y allData
    }
    /** Llama esto cuando recargues la lista desde BD */
    public void updateData(java.util.List<Videojuego> nuevos) {
        allData.clear();
        if (nuevos != null) allData.addAll(nuevos);

        data.clear();
        data.addAll(allData);

        notifyDataSetChanged();
    }

    @Override
    public android.widget.Filter getFilter() {
        return new android.widget.Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String q = constraint == null ? "" : constraint.toString().trim().toLowerCase();
                java.util.List<Videojuego> filtrados = new java.util.ArrayList<>();

                if (q.isEmpty()) {
                    filtrados.addAll(allData);
                } else {
                    for (Videojuego v : allData) {
                        String nombre = v.getNombre() == null ? "" : v.getNombre();
                        // Puedes ampliar con más campos:
                        // String genero = v.getGenero()==null?"":v.getGenero();
                        // if (nombre.toLowerCase().contains(q) || genero.toLowerCase().contains(q)) ...
                        if (nombre.toLowerCase().contains(q)) {
                            filtrados.add(v);
                        }
                    }
                }

                FilterResults fr = new FilterResults();
                fr.values = filtrados;
                fr.count = filtrados.size();
                return fr;
            }

            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                data.clear();
                if (results != null && results.values instanceof java.util.List) {
                    //noinspection unchecked
                    data.addAll((java.util.List<Videojuego>) results.values);
                }
                notifyDataSetChanged();
            }
        };
    }

    @NonNull
    @Override
    public VideojuegoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_videojuego, parent, false);
        return new VideojuegoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideojuegoViewHolder holder, int position) {
        holder.bind(data.get(position), listener, this.currencyFormat);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    class VideojuegoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNombre;
        private final TextView tvPlataforma;
        private final TextView tvEstadoFisico;
        private final TextView tvFuncionalidad;
        private final TextView tvPrecioCompra;
        private final TextView tvValorActual;
        private final ImageView ivVideojuego;
        private final Chip chipEstado;
        private final PlataformaDAO plataformaDAO;
        private final ImagenDAO imagenDAO;
        private final Context context;

        public VideojuegoViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();
            
            // Inicializar vistas
            tvNombre = itemView.findViewById(R.id.tvNombreVideojuego);
            tvPlataforma = itemView.findViewById(R.id.tvPlataformaVideojuego);
            tvEstadoFisico = itemView.findViewById(R.id.tvEstadoFisico);
            tvFuncionalidad = itemView.findViewById(R.id.tvFuncionalidad);
            tvPrecioCompra = itemView.findViewById(R.id.tvPrecioCompra);
            tvValorActual = itemView.findViewById(R.id.tvValorActual);
            ivVideojuego = itemView.findViewById(R.id.ivVideojuego);
            chipEstado = itemView.findViewById(R.id.chipEstado);
            
            // Inicializar DAOs
            plataformaDAO = new PlataformaDAO(context);
            imagenDAO = new ImagenDAO(context);
        }

        public void bind(final Videojuego videojuego, final OnItemClickListener listener, final NumberFormat currencyFormat) {
            if (videojuego == null) return;

            // --- DEBUG: ver valores que llegan al adapter
            android.util.Log.d("VideojuegoAdapter", "bind() -> id=" + videojuego.getId()
                    + " completo=" + videojuego.getCompleto()
                    + " isCompleto=" + videojuego.isCompleto()
                    + " idPlataforma=" + videojuego.getIdPlataforma());

            // Configurar nombre del videojuego
            tvNombre.setText(videojuego.getNombre() != null ? videojuego.getNombre() : "");

            // ----- CARGA ROBUSTA DE LA PLATAFORMA -----
            try {
                Plataforma plataforma = null;
                Long idPlataformaLong = videojuego.getIdPlataforma(); // puede ser null
                if (idPlataformaLong != null && idPlataformaLong > 0) {
                    int idPlataformaInt = idPlataformaLong.intValue();
                    plataformaDAO.open();
                    plataforma = plataformaDAO.obtenerPlataforma(idPlataformaInt);
                    plataformaDAO.close();
                } else {
                    android.util.Log.d("VideojuegoAdapter", "Sin idPlataforma válido para item id=" + videojuego.getId() + " -> idPlataforma=" + idPlataformaLong);
                }

                if (plataforma != null && plataforma.getNombre() != null && !plataforma.getNombre().isEmpty()) {
                    tvPlataforma.setText(plataforma.getNombre());
                } else {
                    tvPlataforma.setText(R.string.plataforma_desconocida);
                }
            } catch (Exception e) {
                android.util.Log.e("VideojuegoAdapter", "Error cargando plataforma para idItem=" + videojuego.getId(), e);
                tvPlataforma.setText(R.string.plataforma_desconocida);
            }

            // Configurar estado físico y funcionalidad (defensivo por nulls)
            tvEstadoFisico.setText(videojuego.getEstadoFisico() != null ? videojuego.getEstadoFisico() : "");
            tvFuncionalidad.setText(videojuego.getFuncionalidad() != null ? videojuego.getFuncionalidad() : "");

            // --- MOSTRAR SOLO VALOR ACTUAL (ocultar precio de compra) ---
            try {
                tvPrecioCompra.setVisibility(View.GONE);

                double valorActual = videojuego.getValorActual();
                if (valorActual > 0) {
                    tvValorActual.setText(currencyFormat.format(valorActual));
                } else {
                    tvValorActual.setText("N/A");
                }
            } catch (Exception e) {
                tvValorActual.setText("N/A");
            }

            // --- CHIP DE ESTADO (verde si completo, rojo si incompleto) ---
            try {
                boolean completoBool = videojuego.isCompleto();
                if (completoBool) {
                    chipEstado.setText(R.string.completo);
                    chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.green_500));
                } else {
                    chipEstado.setText(R.string.incompleto);
                    chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.red_500));
                }
                // Forzar texto blanco para contraste
                chipEstado.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            } catch (Exception e) {
                android.util.Log.e("VideojuegoAdapter", "Error al configurar chipEstado para id=" + videojuego.getId(), e);
                chipEstado.setText(R.string.incompleto);
                chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.red_500));
                chipEstado.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            }

            // Cargar la primera imagen del videojuego (tu bloque existente, sin cambios funcionales)
            imagenDAO.open();
            List<Imagen> imagenes = imagenDAO.obtenerImagenesPorItem((int) videojuego.getId(), "videojuego");
            imagenDAO.close();

            if (imagenes != null && !imagenes.isEmpty()) {
                String ruta = imagenes.get(0).getRutaImagen();
                if (ruta != null && !ruta.isEmpty()) {
                    try {
                        android.util.Log.d("VideojuegoAdapter", "Cargando imagen para item id=" + videojuego.getId() + " ruta=" + ruta);

                        Uri uri = null;
                        try {
                            uri = Uri.parse(ruta);
                        } catch (Exception ex) {
                            uri = null;
                        }

                        if (ruta.startsWith("/")) {
                            java.io.File file = new java.io.File(ruta);
                            if (file.exists()) {
                                Glide.with(itemView.getContext())
                                        .load(file)
                                        .placeholder(R.drawable.ic_placeholder)
                                        .error(R.drawable.ic_placeholder)
                                        .centerCrop()
                                        .into(ivVideojuego);
                            } else {
                                android.util.Log.w("VideojuegoAdapter", "Archivo no existe: " + ruta);
                                ivVideojuego.setImageResource(R.drawable.ic_placeholder);
                            }
                        } else if (uri != null && ("content".equals(uri.getScheme()) || "file".equals(uri.getScheme()) || uri.getScheme() == null)) {
                            Glide.with(itemView.getContext())
                                    .load(uri)
                                    .placeholder(R.drawable.ic_placeholder)
                                    .error(R.drawable.ic_placeholder)
                                    .centerCrop()
                                    .into(ivVideojuego);
                        } else {
                            java.io.File f = new java.io.File(ruta);
                            if (f.exists()) {
                                Glide.with(itemView.getContext())
                                        .load(f)
                                        .placeholder(R.drawable.ic_placeholder)
                                        .error(R.drawable.ic_placeholder)
                                        .centerCrop()
                                        .into(ivVideojuego);
                            } else {
                                ivVideojuego.setImageResource(R.drawable.ic_placeholder);
                            }
                        }
                    } catch (Exception e) {
                        android.util.Log.e("VideojuegoAdapter", "Error cargando imagen: " + ruta, e);
                        ivVideojuego.setImageResource(R.drawable.ic_placeholder);
                    }
                } else {
                    ivVideojuego.setImageResource(R.drawable.ic_placeholder);
                }
            } else {
                ivVideojuego.setImageResource(R.drawable.ic_placeholder);
            }

            // Configurar el clic en el elemento — ahora con log y asegurando que el itemView sea clickable/focusable
            itemView.setClickable(true);
            itemView.setFocusable(true);

            itemView.setOnClickListener(v -> {
                // Log para comprobar que el click llegó al adapter
                android.util.Log.d("VideojuegoAdapter", "ITEM CLICK id=" + videojuego.getId() + " nombre=" + videojuego.getNombre());
                if (listener != null) {
                    listener.onItemClick(videojuego);
                }
            });
        }
    }
}