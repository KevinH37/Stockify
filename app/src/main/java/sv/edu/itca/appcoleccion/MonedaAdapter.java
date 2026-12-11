package sv.edu.itca.appcoleccion;

import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import sv.edu.itca.appcoleccion.database.DatabaseHelper;
import sv.edu.itca.appcoleccion.models.Moneda;

public class MonedaAdapter extends RecyclerView.Adapter<MonedaAdapter.VH> implements Filterable {

    public interface OnItemClick {
        void onClick(Moneda moneda);
    }

    private final List<Moneda> data = new ArrayList<>();
    private final List<Moneda> dataFull = new ArrayList<>();
    private final OnItemClick listener;
    private final android.content.Context ctx;

    public MonedaAdapter(List<Moneda> initial, OnItemClick l, android.content.Context c) {
        if (initial != null) {
            data.addAll(initial);
            dataFull.addAll(initial);
        }
        this.listener = l;
        this.ctx = c;
    }

    public void updateData(List<Moneda> list) {
        data.clear(); dataFull.clear();
        if (list != null) { data.addAll(list); dataFull.addAll(list); }
        notifyDataSetChanged();
    }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_moneda, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        Moneda m = data.get(pos);

        // textos
        h.tvTitulo.setText(m.getTitulo() == null ? "" : m.getTitulo());
        h.tvPais.setText(m.getPaisOrigen() == null ? "" : m.getPaisOrigen());
        h.tvDenominacion.setText(m.getDenominacion() == null ? "" : m.getDenominacion());
        h.tvEstadoConservacion.setText(m.getEstadoConservacion() == null ? "" : m.getEstadoConservacion());
        h.tvAnio.setText(m.getAnioAcunacion() == null ? "" : String.valueOf(m.getAnioAcunacion()));
        h.tvValor.setText(m.getValorEstimado() == null ? "$0.00" : String.format("$ %.2f", m.getValorEstimado()));

        // carga imagen (primera imagen disponible para este item)
        String rutaImagen = null;
        DatabaseHelper dbh = null;
        Cursor c = null;
        try {
            dbh = new DatabaseHelper(ctx);
            c = dbh.obtenerImagenesDeItem(m.getId(), "moneda");
            if (c != null && c.moveToFirst()) {
                int idxRuta = c.getColumnIndexOrThrow(DatabaseHelper.KEY_RUTA_IMAGEN);
                rutaImagen = c.getString(idxRuta);
            }
        } catch (Exception ignore) {
        } finally {
            if (c != null) c.close();
            if (dbh != null) dbh.close();
        }

        if (rutaImagen != null && !rutaImagen.trim().isEmpty()) {
            // usa Glide para cargar (asegúrate de tener dependencia Glide en build.gradle)
            try {
                com.bumptech.glide.Glide.with(ctx)
                        .load(rutaImagen)
                        .placeholder(R.drawable.ic_placeholder)
                        .centerCrop()
                        .into(h.ivMoneda);
            } catch (Exception e) {
                h.ivMoneda.setImageResource(R.drawable.ic_placeholder);
            }
        } else {
            h.ivMoneda.setImageResource(R.drawable.ic_placeholder);
        }

        // click
        h.cardMoneda.setOnClickListener(v -> {
            if (listener != null) listener.onClick(m);
        });
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView cardMoneda;
        ImageView ivMoneda;
        TextView tvTitulo, tvPais, tvDenominacion, tvEstadoConservacion, tvAnio, tvValor;

        VH(@NonNull View v) {
            super(v);
            cardMoneda = v.findViewById(R.id.cardMoneda);
            ivMoneda = v.findViewById(R.id.ivMoneda);
            tvAnio = v.findViewById(R.id.tvAnio);
            tvTitulo = v.findViewById(R.id.tvTitulo);
            tvValor = v.findViewById(R.id.tvValor);
            tvPais = v.findViewById(R.id.tvPais);
            tvDenominacion = v.findViewById(R.id.tvDenominacion);
            // si en tu layout el TextView del estado tiene otro id, cámbialo aquí:
            tvEstadoConservacion = v.findViewById(R.id.tvEstado);
        }
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override protected FilterResults performFiltering(CharSequence cs) {
                String q = (cs == null) ? "" : cs.toString().toLowerCase().trim();
                List<Moneda> out = new ArrayList<>();
                if (q.isEmpty()) out.addAll(dataFull);
                else {
                    for (Moneda m : dataFull) {
                        String t = m.getTitulo() == null ? "" : m.getTitulo();
                        String p = m.getPaisOrigen() == null ? "" : m.getPaisOrigen();
                        String d = m.getDenominacion() == null ? "" : m.getDenominacion();
                        if (t.toLowerCase().contains(q) || p.toLowerCase().contains(q) || d.toLowerCase().contains(q)) {
                            out.add(m);
                        }
                    }
                }
                FilterResults fr = new FilterResults();
                fr.values = out; fr.count = out.size();
                return fr;
            }

            @SuppressWarnings("unchecked")
            @Override protected void publishResults(CharSequence constraint, FilterResults results) {
                data.clear();
                if (results.values != null) data.addAll((List<Moneda>) results.values);
                notifyDataSetChanged();
            }
        };
    }
}

