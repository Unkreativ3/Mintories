package com.example.photobook.widget;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.photobook.model.PhotoBook;

import java.util.List;

/**
 * RecyclerView-Adapter für die Fotobuch-Auswahlliste in PhotoBookWidgetConfigureActivity.
 */
public class WidgetBookAdapter extends RecyclerView.Adapter<WidgetBookAdapter.ViewHolder> {

    /**
     * Listener-Interface für das Auswählen eines Fotobuchs zur Widget-Konfiguration.
     */
    public interface OnBookSelectedListener {
        /**
         * Wird aufgerufen, wenn ein Fotobuch ausgewählt wurde.
         *
         * @param book Das gewählte Fotobuch.
         */
        void onSelected(PhotoBook book);
    }

    /** Liste aller auswählbaren Fotobücher. */
    private final List<PhotoBook> books;

    /** Callback-Listener bei Buchauswahl. */
    private final OnBookSelectedListener listener;

    /**
     * Erstellt eine neue Instanz des WidgetBookAdapters.
     *
     * @param books Die Liste der Fotobücher.
     * @param listener Callback für das Auswahlevent.
     */
    public WidgetBookAdapter(List<PhotoBook> books, OnBookSelectedListener listener) {
        this.books = books;
        this.listener = listener;
    }

    /**
     * Erstellt ein neues ViewHolder-Objekt für einen Listeneintrag.
     *
     * @param parent Das Eltern-ViewGroup.
     * @param viewType Der ViewType des Eintrags.
     * @return Ein neues {@link ViewHolder}-Objekt.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Bindet die Daten eines Fotobuchs an das ViewHolder-Layout.
     *
     * @param holder Der ViewHolder.
     * @param position Die Position im Datenbestand.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PhotoBook book = books.get(position);
        holder.textView.setText(book.name);
        holder.itemView.setOnClickListener(v -> listener.onSelected(book));
    }

    /**
     * Liefert die Gesamtzahl auswählbarer Fotobücher.
     *
     * @return Anzahl der Einträge.
     */
    @Override
    public int getItemCount() {
        return books.size();
    }

    /**
     * ViewHolder für einen Fotobuch-Eintrag in der Widget-Konfigurationsliste.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textView;

        public ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(android.R.id.text1);
        }
    }
}