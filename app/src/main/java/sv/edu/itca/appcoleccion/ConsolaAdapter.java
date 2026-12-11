package sv.edu.itca.appcoleccion;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

import sv.edu.itca.appcoleccion.R;
import sv.edu.itca.appcoleccion.database.dao.ImagenDAO;
import sv.edu.itca.appcoleccion.database.dao.PlataformaDAO;
import sv.edu.itca.appcoleccion.models.Imagen;
import sv.edu.itca.appcoleccion.models.Plataforma;
import sv.edu.itca.appcoleccion.models.Consola;

public class ConsolaAdapter extends RecyclerView.Adapter<ConsolaAdapter.ConsolaViewHolder> implements Filterable {

    private final List<Consola> data;      // lista visible (la que pinta)
    private final List<Consola> dataFull;  // copia completa para filtrar
    private final OnItemClickListener listener;
    private final NumberFormat currencyFormat;
    private final PlataformaDAO plataformaDAO; // Agrega esta línea
    private final ImagenDAO imagenDAO;         // Agrega esta línea

    public interface OnItemClickListener {
        void onItemClick(Consola consola);
    }

    public ConsolaAdapter(List<Consola> consolas, OnItemClickListener listener, Context context) {
        // Listas para filtro
        this.data = new ArrayList<>(consolas);
        this.dataFull = new ArrayList<>(consolas);

        this.listener = listener;

        // DAOs
        this.plataformaDAO = new PlataformaDAO(context);
        this.imagenDAO = new ImagenDAO(context);

        // Formato moneda
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("es", "SV"));
        this.currencyFormat.setMaximumFractionDigits(2);
        this.currencyFormat.setMinimumFractionDigits(2);
    }

    @NonNull
    @Override
    public ConsolaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_consola, parent, false);
        return new ConsolaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConsolaViewHolder holder, int position) {
        holder.bind(data.get(position), listener, this.currencyFormat);
    }

    @Override
    public int getItemCount() {
        return data.size();
    }
    public void updateData(List<Consola> nuevas) {
        data.clear();
        data.addAll(nuevas);

        dataFull.clear();
        dataFull.addAll(nuevas);

        notifyDataSetChanged();
    }
    public Filter getFilter() {
        return filtro;
    }

    private final Filter filtro = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Consola> filtrada = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filtrada.addAll(dataFull);
            } else {
                String q = constraint.toString().toLowerCase().trim();

                for (Consola c : dataFull) {
                    String nombre = c.getNombre() != null ? c.getNombre().toLowerCase() : "";
                    String modelo = c.getModelo() != null ? c.getModelo().toLowerCase() : "";

                    if (nombre.contains(q) || modelo.contains(q)) {
                        filtrada.add(c);
                    }
                }
            }

            FilterResults fr = new FilterResults();
            fr.values = filtrada;
            return fr;
        }

        @SuppressWarnings("unchecked")
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            data.clear();
            data.addAll((List<Consola>) results.values);
            notifyDataSetChanged();
        }
    };


    static class ConsolaViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNombre;
        private final TextView tvTipo;
        private final TextView tvPlataforma;
        private final TextView tvEstadoFisico;
        private final TextView tvFuncionalidad;
        private final TextView tvPrecioCompra;
        private final TextView tvValorActual;
        private final ImageView ivConsola;
        private final Chip chipEstado;
        private final PlataformaDAO plataformaDAO;
        private final ImagenDAO imagenDAO;
        private final Context context;

        public ConsolaViewHolder(@NonNull View itemView) {
            super(itemView);
            context = itemView.getContext();

            // Inicializar vistas
            tvNombre = itemView.findViewById(R.id.tvNombreConsola);
            tvTipo = itemView.findViewById(R.id.tvTipoConsola);
            tvPlataforma = itemView.findViewById(R.id.tvPlataformaConsola);
            tvEstadoFisico = itemView.findViewById(R.id.tvEstadoFisico);
            tvFuncionalidad = itemView.findViewById(R.id.tvFuncionalidad);
            tvPrecioCompra = itemView.findViewById(R.id.tvPrecioCompra);
            tvValorActual = itemView.findViewById(R.id.tvValorActual);
            ivConsola = itemView.findViewById(R.id.ivConsola);
            chipEstado = itemView.findViewById(R.id.chipEstado);

            // Inicializar DAOs
            plataformaDAO = new PlataformaDAO(context);
            imagenDAO = new ImagenDAO(context);
        }


        public void bind(final Consola consola, final OnItemClickListener listener, final NumberFormat currencyFormat) {
            if (consola == null) return;
            // DEBUG: ver valores que llegan al adapter
            android.util.Log.d("ConsolaAdapter", "bind() -> id=" + consola.getId()
                    + " completo=" + consola.getCompleto()
                    + " isCompleto=" + consola.isCompleto()
                    + " idPlataforma=" + consola.getIdPlataforma());

            // Nombre y tipo (con chequeo null)
            tvNombre.setText(consola.getNombre() != null ? consola.getNombre() : "");
            tvTipo.setText(consola.getTipo() != null ? consola.getTipo() : "");

            // Obtener nombre de la plataforma de forma segura
            try {
                Plataforma plataforma = null;
                Long idPlataformaLong = consola.getIdPlataforma(); // puede ser null

                // Comprobamos null y > 0 antes de pedir al DAO
                if (idPlataformaLong != null && idPlataformaLong > 0) {
                    int idPlataformaInt = idPlataformaLong.intValue();
                    plataformaDAO.open();
                    plataforma = plataformaDAO.obtenerPlataforma(idPlataformaInt);
                    plataformaDAO.close();
                } else {
                    android.util.Log.d("ConsolaAdapter", "Sin idPlataforma válido para item id=" + consola.getId() + " -> idPlataforma=" + idPlataformaLong);
                }

                if (plataforma != null && plataforma.getNombre() != null && !plataforma.getNombre().isEmpty()) {
                    tvPlataforma.setText(plataforma.getNombre());
                } else {
                    tvPlataforma.setText(R.string.plataforma_desconocida);
                }
            } catch (Exception e) {
                android.util.Log.e("ConsolaAdapter", "Error cargando plataforma para idItem=" + consola.getId(), e);
                tvPlataforma.setText(R.string.plataforma_desconocida);
            }

// ----- CHIP DE ESTADO: usar ColorStateList para forzar color de fondo y texto
            try {
                boolean completoBool = consola.isCompleto();
                if (completoBool) {
                    chipEstado.setText(R.string.completo);
                    // usar ColorStateList para asegurar se aplica
                    chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.green_500));
                } else {
                    chipEstado.setText(R.string.incompleto);
                    chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.red_500));
                }
                // Forzar color de texto para contraste
                chipEstado.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            } catch (Exception e) {
                android.util.Log.e("ConsolaAdapter", "Error al configurar chipEstado para id=" + consola.getId(), e);
                chipEstado.setText(R.string.incompleto);
                chipEstado.setChipBackgroundColor(ContextCompat.getColorStateList(itemView.getContext(), R.color.red_500));
                chipEstado.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            }

            // Estado físico y funcionalidad
            tvEstadoFisico.setText(consola.getEstadoFisico() != null ? consola.getEstadoFisico() : "");
            tvFuncionalidad.setText(consola.getFuncionalidad() != null ? consola.getFuncionalidad() : "");

            // Formatear precios (manejo defensivo por si son 0 o negativos)
            try {
                // Ocultamos la vista de precio de compra para que no aparezca en la card
                tvPrecioCompra.setVisibility(View.GONE);

                double valorActual = consola.getValorActual();
                if (valorActual > 0) {
                    tvValorActual.setText(currencyFormat.format(valorActual));
                } else {
                    tvValorActual.setText("N/A");
                }
            } catch (Exception e) {
                tvValorActual.setText("N/A");
            }

            // Chip de estado
            try {
                if (consola.isCompleto()) {
                    chipEstado.setText(R.string.completo);
                    chipEstado.setChipBackgroundColorResource(R.color.green_500);
                } else {
                    chipEstado.setText(R.string.incompleto);
                    chipEstado.setChipBackgroundColorResource(R.color.red_500);
                }
                // Asegurar contraste del texto
                chipEstado.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.getContext(), R.color.white));
            } catch (Exception e) {
                chipEstado.setText(R.string.incompleto);
                chipEstado.setChipBackgroundColorResource(R.color.red_500);
                chipEstado.setTextColor(androidx.core.content.ContextCompat.getColor(itemView.getContext(), R.color.white));
            }

            // Cargar la primera imagen de forma segura
            try {
                // Obtener id de forma segura
                Integer idItemInt = null;
                Long idLong = consola.getId(); // puede ser null
                if (idLong != null) {
                    idItemInt = idLong.intValue();
                }

                if (idItemInt != null && idItemInt > 0) {
                    imagenDAO.open();
                    List<Imagen> imagenes = imagenDAO.obtenerImagenesPorItem(idItemInt, "consola");
                    imagenDAO.close();

                    if (imagenes != null && !imagenes.isEmpty()) {
                        String ruta = imagenes.get(0).getRutaImagen();
                        if (ruta != null && !ruta.isEmpty()) {
                            try {
                                // Log para depuración (ver en Logcat)
                                android.util.Log.d("ConsolaAdapter", "Cargando imagen para item id=" + consola.getId() + " ruta=" + ruta);

                                // Si la ruta parece un content:// o file://, parseamos a Uri y lo cargamos
                                Uri uri = null;
                                try {
                                    uri = Uri.parse(ruta);
                                } catch (Exception ex) {
                                    uri = null;
                                }

                                // Si la ruta empieza por "/" la tratamos como file path absoluto
                                if (ruta.startsWith("/")) {
                                    java.io.File file = new java.io.File(ruta);
                                    if (file.exists()) {
                                        Glide.with(itemView.getContext())
                                                .load(file)
                                                .placeholder(R.drawable.ic_placeholder)
                                                .error(R.drawable.ic_placeholder)
                                                .centerCrop()
                                                .into(ivConsola);
                                    } else {
                                        // Archivo no existe en el path guardado
                                        android.util.Log.w("ConsolaAdapter", "Archivo no existe: " + ruta);
                                        ivConsola.setImageResource(R.drawable.ic_placeholder);
                                    }
                                } else if (uri != null && ("content".equals(uri.getScheme()) || "file".equals(uri.getScheme()) || uri.getScheme() == null)) {
                                    // content:// o file:// o sin esquema (Glide puede manejarlo)
                                    Glide.with(itemView.getContext())
                                            .load(uri)
                                            .placeholder(R.drawable.ic_placeholder)
                                            .error(R.drawable.ic_placeholder)
                                            .centerCrop()
                                            .into(ivConsola);
                                } else {
                                    // Caso por defecto: intentar como File y si no, placeholder
                                    java.io.File f = new java.io.File(ruta);
                                    if (f.exists()) {
                                        Glide.with(itemView.getContext())
                                                .load(f)
                                                .placeholder(R.drawable.ic_placeholder)
                                                .error(R.drawable.ic_placeholder)
                                                .centerCrop()
                                                .into(ivConsola);
                                    } else {
                                        ivConsola.setImageResource(R.drawable.ic_placeholder);
                                    }
                                }
                            } catch (Exception e) {
                                android.util.Log.e("ConsolaAdapter", "Error cargando imagen: " + ruta, e);
                                ivConsola.setImageResource(R.drawable.ic_placeholder);
                            }
                        } else {
                            ivConsola.setImageResource(R.drawable.ic_placeholder);
                        }
                    } else {
                        ivConsola.setImageResource(R.drawable.ic_placeholder);
                    }
                } else {
                    // id no disponible todavía -> placeholder
                    ivConsola.setImageResource(R.drawable.ic_placeholder);
                }
            } catch (Exception e) {
                // Si algo falla al obtener o cargar la imagen, mostramos placeholder
                ivConsola.setImageResource(R.drawable.ic_placeholder);
            }

            // Click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(consola);
                }
            });
        }
    }
}
