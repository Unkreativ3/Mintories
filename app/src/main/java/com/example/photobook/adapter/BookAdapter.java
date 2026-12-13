package com.example.photobook.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.model.PhotoBook;
import com.example.photobook.ui.BookActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RecyclerView-Adapter für die Hauptübersicht der Fotobücher in MainActivity.
 * Rendert Fotobuch-Karten mit Buchtiteln, Erstellungsdatum, Anzahl der enthaltenen Medien,
 * dynamischen Coverbildern sowie hervorgehobenen Suchtreffer-Snippets bei aktiver Volltextsuche.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.ViewHolder> {

    /**
     * Listener-Interface für Kontextaktionen auf einem Fotobuch (Umbenennen oder Löschen).
     */
    public interface OnBookActionListener {
        /**
         * Wird aufgerufen, wenn ein Fotobuch umbenannt werden soll.
         */
        void onRename(PhotoBook book);

        /**
         * Wird aufgerufen, wenn ein Fotobuch gelöscht werden soll.
         */
        void onDelete(PhotoBook book);
    }

    /**
     * Hilfsklasse zur Abbildung von Suchtreffern innerhalb von Kapiteltiteln, Untertiteln, Notizen oder Mediennotizen.
     */
    private static class SearchMatchItem {
        long chapterId;
        String displayText;

        /**
         * Erstellt ein neues SearchMatchItem.
         */
        SearchMatchItem(long chapterId, String displayText) {
            this.chapterId = chapterId;
            this.displayText = displayText;
        }
    }

    private final Context context;
    private final List<PhotoBook> books;
    private final AppDatabase db;
    private final OnBookActionListener actionListener;

    private String currentSearchQuery = "";

    /**
     * Erstellt eine neue Instanz des BookAdapters.
     */
    public BookAdapter(
            Context context,
            List<PhotoBook> books,
            AppDatabase db,
            OnBookActionListener actionListener
    ) {
        this.context = context;
        this.books = books;
        this.db = db;
        this.actionListener = actionListener;
    }

    /**
     * Setzt die aktuelle Suchanfrage für Highlighting und Trefferanzeige und aktualisiert die Liste.
     */
    public void setSearchQuery(String query) {
        this.currentSearchQuery = (query != null) ? query.trim().toLowerCase(Locale.GERMANY) : "";
        notifyDataSetChanged();
    }

    /**
     * Erstellt einen neuen ViewHolder für eine Fotobuch-Karte.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_book, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Bindet die Daten eines Fotobuchs an das ViewHolder-Layout.
     * Ermittelt die Anzahl der enthaltenen Medien, lädt das passende Coverbild via Glide,
     * führt bei aktiver Suchanfrage eine Trefferanalyse durch und verknüpft Klick- & LongClick-Events.     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PhotoBook book = books.get(position);

        holder.txtBookName.setText(book.name);

        int count = (book.id == -1) ? db.photoDao().getFavoriteCount() : db.photoDao().getPhotoCount(book.id);
        holder.txtPhotoCount.setText(count + " Bilder");

        Photo cover = null;

        if (count > 0) {
            if (book.id == -1) {
                long favoriteCoverId = context.getSharedPreferences("MintoriesSettings", Context.MODE_PRIVATE)
                        .getLong("favoriteCoverPhotoId", -1);

                if (favoriteCoverId != -1) {
                    Photo favCoverCandidate = db.photoDao().getPhoto(favoriteCoverId);
                    if (favCoverCandidate != null && favCoverCandidate.favorite) {
                        cover = favCoverCandidate;
                    }
                }

                if (cover == null) {
                    cover = db.photoDao().getFirstFavoritePhoto();
                }
            } else {
                if (book.coverPhotoId != null) {
                    cover = db.photoDao().getPhoto(book.coverPhotoId);
                }
                if (cover == null) {
                    cover = db.photoDao().getFirstPhoto(book.id);
                }
            }
        }

        if (cover != null && cover.uri != null) {
            holder.imgCover.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(cover.uri)
                    .error(R.drawable.ic_launcher_foreground)
                    .centerCrop()
                    .into(holder.imgCover);
        } else {
            holder.imgCover.setImageDrawable(null);
            holder.imgCover.setBackgroundColor(0xFFE2E8F0);
        }

        List<SearchMatchItem> matchItems = new ArrayList<>();

        if (!currentSearchQuery.isEmpty() && book.id != -1) {
            List<Chapter> chapters = db.chapterDao().getChapters(book.id);

            for (Chapter c : chapters) {
                String chapterName = (c.title != null && !c.title.isEmpty()) ? c.title : "Unbenanntes Kapitel";

                if (c.title != null && c.title.toLowerCase(Locale.GERMANY).contains(currentSearchQuery)) {
                    matchItems.add(new SearchMatchItem(c.id, "Kapitel: \"" + c.title + "\""));
                }

                if (c.subtitle != null) {
                    List<String> subSnippets = createAllNoteSnippets(c.subtitle, currentSearchQuery);
                    for (String snippet : subSnippets) {
                        matchItems.add(new SearchMatchItem(c.id, "Kapitel \"" + chapterName + "\" (Untertitel): \"" + snippet + "\""));
                    }
                }

                if (c.notes != null) {
                    List<String> noteSnippets = createAllNoteSnippets(c.notes, currentSearchQuery);
                    for (String snippet : noteSnippets) {
                        matchItems.add(new SearchMatchItem(c.id, "Kapitel \"" + chapterName + "\" (Notiz): \"" + snippet + "\""));
                    }
                }
            }

            List<Photo> allPhotos = db.photoDao().getPhotos(book.id);
            for (Photo p : allPhotos) {
                if (p.note != null && p.note.toLowerCase(Locale.GERMANY).contains(currentSearchQuery)) {
                    long targetChapId = p.chapterId != null ? p.chapterId : 0;
                    List<String> photoSnippets = createAllNoteSnippets(p.note, currentSearchQuery);
                    for (String snippet : photoSnippets) {
                        matchItems.add(new SearchMatchItem(targetChapId, "Bildnotiz: \"" + snippet + "\""));
                    }
                }
            }

            if (!matchItems.isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < matchItems.size(); i++) {
                    if (i > 0) sb.append("\n");
                    sb.append("🔍 Treffer in ").append(matchItems.get(i).displayText);
                }
                holder.txtMatchInfo.setText(sb.toString());
                holder.txtMatchInfo.setVisibility(View.VISIBLE);
            } else {
                holder.txtMatchInfo.setVisibility(View.GONE);
            }
        } else {
            holder.txtMatchInfo.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!matchItems.isEmpty()) {
                String[] displayArray = new String[matchItems.size()];
                for (int i = 0; i < matchItems.size(); i++) {
                    displayArray[i] = "📍 " + matchItems.get(i).displayText;
                }

                new AlertDialog.Builder(context)
                        .setTitle("Treffer in '" + book.name + "' (" + matchItems.size() + ")")
                        .setItems(displayArray, (dialog, which) -> {
                            SearchMatchItem selected = matchItems.get(which);
                            Intent intent = new Intent(context, BookActivity.class);
                            intent.putExtra("bookId", book.id);
                            intent.putExtra("searchQuery", currentSearchQuery);
                            intent.putExtra("targetChapterId", selected.chapterId);
                            context.startActivity(intent);
                        })
                        .setNegativeButton("Abbrechen", null)
                        .show();
            } else {
                Intent intent = new Intent(context, BookActivity.class);
                intent.putExtra("bookId", book.id);
                if (!currentSearchQuery.isEmpty()) {
                    intent.putExtra("searchQuery", currentSearchQuery);
                }
                context.startActivity(intent);
            }
        });

        if (book.id != -1) {
            holder.itemView.setOnLongClickListener(v -> {
                PopupMenu menu = new PopupMenu(context, v);
                menu.getMenu().add("Umbenennen");
                menu.getMenu().add("Löschen");

                menu.setOnMenuItemClickListener(item -> {
                    if ("Umbenennen".equals(String.valueOf(item.getTitle()))) {
                        actionListener.onRename(book);
                    } else if ("Löschen".equals(String.valueOf(item.getTitle()))) {
                        actionListener.onDelete(book);
                    }
                    return true;
                });

                menu.show();
                return true;
            });
        } else {
            holder.itemView.setOnLongClickListener(null);
        }

        SimpleDateFormat formatter = new SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY);
        if (book.id == -1) {
            holder.txtDate.setText("Deine Lieblingsbilder");
        } else {
            holder.txtDate.setText(formatter.format(new Date(book.createdAt)));
        }
    }

    /**
     * Durchsucht einen Volltext per Regular Expression nach Vorkommen der Suchanfrage
     * und schneidet kurze Text-Snippets (Kontext mit vorangestellten und nachfolgenden Auslassungszeichen "...") heraus.
     */
    private List<String> createAllNoteSnippets(String fullText, String query) {
        List<String> snippets = new ArrayList<>();
        if (fullText == null || query == null || query.trim().isEmpty()) return snippets;

        try {
            Pattern pattern = Pattern.compile(
                    Pattern.quote(query.trim()),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
            );
            Matcher matcher = pattern.matcher(fullText);

            while (matcher.find()) {
                int startMatch = matcher.start();
                int endMatch = matcher.end();

                int start = Math.max(0, startMatch - 20);
                int end = Math.min(fullText.length(), endMatch + 25);

                String prefix = (start > 0) ? "..." : "";
                String suffix = (end < fullText.length()) ? "..." : "";

                String snippet = prefix + fullText.substring(start, end).trim() + suffix;
                if (!snippets.contains(snippet)) {
                    snippets.add(snippet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return snippets;
    }

    /**
     * Liefert die Gesamtzahl aller anzuzeigenden Fotobücher.
     */
    @Override
    public int getItemCount() {
        return books.size();
    }

    /**
     * ViewHolder-Klasse für eine Fotobuch-Karte in der Übersicht.
     * Kapselt die UI-Elemente für Buchtitel, Medienanzahl, Suchtreffer-Info, Erstellungsdatum und Cover-ImageView.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtBookName;
        TextView txtPhotoCount;
        TextView txtMatchInfo;
        TextView txtDate;
        ImageView imgCover;

        /**
         * Erstellt einen neuen ViewHolder und verknüpft die View-IDs des Layouts.
         */
        public ViewHolder(View itemView) {
            super(itemView);
            txtBookName = itemView.findViewById(R.id.txtBookName);
            txtPhotoCount = itemView.findViewById(R.id.txtPhotoCount);
            txtMatchInfo = itemView.findViewById(R.id.txtMatchInfo);
            txtDate = itemView.findViewById(R.id.txtDate);
            imgCover = itemView.findViewById(R.id.imgCover);
        }
    }
}