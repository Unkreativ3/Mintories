package com.example.photobook.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.photobook.R;
import com.example.photobook.data.AppDatabase;
import com.example.photobook.model.BookItem;
import com.example.photobook.model.Chapter;
import com.example.photobook.model.Photo;
import com.example.photobook.ui.PhotoViewerActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView-Adapter für die Fotobuch-Detailansicht (BookActivity).
 * Stellt heterogene Daten dar (Kapitel-Header, Fotos und Videos) und unterstützt Drag & Drop,
 * Multi-Selection sowie Video-Badges und Notiz-Indikatoren.
 */
public class BookDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    /**
     * Listener für Aktionen an einem Kapitel (Bearbeiten, Löschen, Ein-/Ausklappen).
     */
    public interface OnChapterActionListener {
        /**
         * Wird aufgerufen, wenn ein Kapitel bearbeitet werden soll.
         */
        void onEdit(Chapter chapter);

        /**
         * Wird aufgerufen, wenn ein Kapitel gelöscht werden soll.
         *
         * @param chapter Das zu löschende Kapitel.
         */
        void onDelete(Chapter chapter);

        /**
         * Wird aufgerufen, wenn ein Kapitel ein- oder ausgeklappt werden soll.
         *
         * @param chapter Das umzuschaltende Kapitel.
         */
        void onToggleExpand(Chapter chapter);
    }

    /**
     * Listener für Änderungen des Auswahlzustands von Fotos/Videos im Mehrfachauswahl-Modus.
     */
    public interface OnSelectionChangedListener {
        /**
         * Wird aufgerufen, wenn sich die Anzahl ausgewählter Medien geändert hat.
         */
        void onSelectionChanged();
    }

    /** Anwendungskontext. */
    private final Context context;

    /** Heterogene Datenliste (Kapitel-Header & Medien). */
    private final List<BookItem> items;

    /** Room-Datenbankreferenz. */
    private final AppDatabase db;

    /** Listener für Kapitel-Aktionen. */
    private final OnChapterActionListener chapterActionListener;

    /** Listener für Auswahllisten-Änderungen. */
    private final OnSelectionChangedListener selectionListener;

    /** Status, ob sich die Liste aktuell im Mehrfachauswahl-Modus befindet. */
    private boolean selectionMode = false;

    /**
     * Erstellt eine neue Instanz des BookDetailAdapters.
     *
     * @param context Anwendungskontext.
     * @param items Liste aller darzustellenden BookItems.
     * @param db AppDatabase-Instanz.
     * @param chapterActionListener Callback für Kapitelaktionen.
     * @param selectionListener Callback für Mehrfachauswahl.
     */
    public BookDetailAdapter(
            Context context,
            List<BookItem> items,
            AppDatabase db,
            OnChapterActionListener chapterActionListener,
            OnSelectionChangedListener selectionListener
    ) {
        this.context = context;
        this.items = items;
        this.db = db;
        this.chapterActionListener = chapterActionListener;
        this.selectionListener = selectionListener;
    }

    /**
     * Liefert den ViewType an der jeweiligen Position (Kapitel-Header oder Foto/Video).
     *
     * @param position Die Position in der Liste.
     * @return {@link BookItem#TYPE_CHAPTER_HEADER} oder {@link BookItem#TYPE_PHOTO}.
     */
    @Override
    public int getItemViewType(int position) {
        return items.get(position).type;
    }

    /**
     * Erstellt den passenden ViewHolder basierend auf dem ViewType.
     *
     * @param parent Das Eltern-ViewGroup.
     * @param viewType Typ des Views.
     * @return {@link ChapterViewHolder} oder {@link PhotoViewHolder}.
     */
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == BookItem.TYPE_CHAPTER_HEADER) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_chapter_header, parent, false);
            return new ChapterViewHolder(view);
        } else {
            View view = LayoutInflater.from(context).inflate(R.layout.item_photo, parent, false);
            return new PhotoViewHolder(view);
        }
    }

    /**
     * Bindet die Daten an den jeweiligen ViewHolder (Kapitel-Header oder Foto/Video).
     *
     * @param holder Der ViewHolder.
     * @param position Die Position in der Liste.
     */
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        BookItem item = items.get(position);

        if (holder instanceof ChapterViewHolder) {
            ChapterViewHolder chapterHolder = (ChapterViewHolder) holder;
            Chapter chapter = item.chapter;

            chapterHolder.txtTitle.setText(chapter.title);

            if (chapter.subtitle != null && !chapter.subtitle.trim().isEmpty()) {
                chapterHolder.txtSubtitle.setText(chapter.subtitle);
                chapterHolder.txtSubtitle.setVisibility(View.VISIBLE);
            } else {
                chapterHolder.txtSubtitle.setVisibility(View.GONE);
            }

            if (chapter.notes != null && !chapter.notes.trim().isEmpty()) {
                chapterHolder.txtNotes.setText(chapter.notes);
                chapterHolder.txtNotes.setVisibility(View.VISIBLE);
            } else {
                chapterHolder.txtNotes.setVisibility(View.GONE);
            }

            if (chapter.coverPhotoId != null) {
                Photo cover = db.photoDao().getPhoto(chapter.coverPhotoId);
                if (cover != null && cover.uri != null) {
                    chapterHolder.imgCover.setVisibility(View.VISIBLE);
                    Glide.with(context)
                            .load(cover.uri)
                            .centerCrop()
                            .into(chapterHolder.imgCover);
                } else {
                    chapterHolder.imgCover.setVisibility(View.GONE);
                }
            } else {
                chapterHolder.imgCover.setVisibility(View.GONE);
            }

            if (chapterHolder.imgExpand != null) {
                chapterHolder.imgExpand.setImageResource(
                        chapter.isExpanded ? R.drawable.ic_chevron_up : R.drawable.ic_chevron_down
                );
            }

            chapterHolder.itemView.setOnClickListener(v -> {
                if (chapterActionListener != null) {
                    chapterActionListener.onToggleExpand(chapter);
                }
            });

            if (chapter.id == 0) {
                chapterHolder.btnEdit.setVisibility(View.GONE);
                chapterHolder.btnDelete.setVisibility(View.GONE);
            } else {
                chapterHolder.btnEdit.setVisibility(View.VISIBLE);
                chapterHolder.btnDelete.setVisibility(View.VISIBLE);
                chapterHolder.btnEdit.setOnClickListener(v -> chapterActionListener.onEdit(chapter));
                chapterHolder.btnDelete.setOnClickListener(v -> chapterActionListener.onDelete(chapter));
            }

        } else if (holder instanceof PhotoViewHolder) {
            PhotoViewHolder photoHolder = (PhotoViewHolder) holder;
            Photo photo = item.photo;

            if (photo.uri == null) return;

            Glide.with(context)
                    .load(photo.uri)
                    .centerCrop()
                    .into(photoHolder.imageView);

            photoHolder.imgSelected.setVisibility(photo.selected ? View.VISIBLE : View.GONE);
            photoHolder.imgFavorite.setVisibility(photo.favorite ? View.VISIBLE : View.GONE);
            if (photoHolder.imgNote != null) {
                photoHolder.imgNote.setVisibility(
                        (photo.note != null && !photo.note.trim().isEmpty()) ? View.VISIBLE : View.GONE
                );
            }

            if (photoHolder.layoutVideoBadge != null) {
                if (photo.isVideo) {
                    photoHolder.layoutVideoBadge.setVisibility(View.VISIBLE);
                    if (photoHolder.txtVideoDuration != null) {
                        photoHolder.txtVideoDuration.setText(formatDuration(photo.durationMs));
                    }
                } else {
                    photoHolder.layoutVideoBadge.setVisibility(View.GONE);
                }
            }

            photoHolder.itemView.setOnClickListener(v -> {
                if (selectionMode) {
                    photo.selected = !photo.selected;
                    notifyItemChanged(position);
                    selectionListener.onSelectionChanged();
                    return;
                }

                List<Long> photoIdList = new ArrayList<>();
                int photoIndex = 0;
                int startPos = 0;

                for (BookItem bi : items) {
                    if (bi.type == BookItem.TYPE_PHOTO && bi.photo != null) {
                        photoIdList.add(bi.photo.id);
                        if (bi.photo.id == photo.id) {
                            startPos = photoIndex;
                        }
                        photoIndex++;
                    }
                }

                long[] photoIds = new long[photoIdList.size()];
                for (int i = 0; i < photoIdList.size(); i++) {
                    photoIds[i] = photoIdList.get(i);
                }

                Intent intent = new Intent(context, PhotoViewerActivity.class);
                intent.putExtra("position", startPos);
                intent.putExtra("photoIds", photoIds);
                context.startActivity(intent);
            });

            photoHolder.itemView.setOnLongClickListener(v -> {
                selectionMode = true;
                photo.selected = !photo.selected;
                notifyItemChanged(position);
                selectionListener.onSelectionChanged();
                return true;
            });
        }
    }

    /**
     * Formatiert eine Laufzeit in Millisekunden in das String-Format MM:SS (z. B. "0:15").
     *
     * @param ms Dauer in Millisekunden.
     * @return Formatisierte Zeitangabe.
     */
    private String formatDuration(long ms) {
        if (ms <= 0) return "0:00";
        long totalSecs = ms / 1000;
        long mins = totalSecs / 60;
        long secs = totalSecs % 60;
        return String.format(Locale.GERMANY, "%d:%02d", mins, secs);
    }

    /**
     * Liefert die Gesamtzahl aller sichtbaren BookItems.
     *
     * @return Anzahl der Einträge.
     */
    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Liefert die aktuelle Liste von BookItems.
     *
     * @return Liste aller darzustellenden BookItems.
     */
    public List<BookItem> getItems() {
        return items;
    }

    /**
     * Hebt die Mehrfachauswahl aller Fotos/Videos auf.
     */
    public void clearSelection() {
        selectionMode = false;
        for (BookItem item : items) {
            if (item.photo != null) {
                item.photo.selected = false;
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Liefert die Anzahl aktuell ausgewählter Fotos/Videos.
     *
     * @return Anzahl ausgewählter Elemente.
     */
    public int getSelectedCount() {
        int count = 0;
        for (BookItem item : items) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo != null && item.photo.selected) {
                count++;
            }
        }
        return count;
    }

    /**
     * Liefert eine Liste aller aktuell ausgewählten Fotos/Videos.
     *
     * @return Liste ausgewählter Photo-Objekte.
     */
    public List<Photo> getSelectedPhotos() {
        List<Photo> selected = new ArrayList<>();
        for (BookItem item : items) {
            if (item.type == BookItem.TYPE_PHOTO && item.photo != null && item.photo.selected) {
                selected.add(item.photo);
            }
        }
        return selected;
    }

    /**
     * Verarbeitet das Verschieben eines Fotos per Drag & Drop (auch über Kapitelgrenzen hinweg).
     *
     * @param fromPosition Ursprüngliche Position im Grid.
     * @param toPosition Zielposition im Grid.
     */
    public void onItemMove(int fromPosition, int toPosition) {
        if (fromPosition < 0 || toPosition < 0 || fromPosition >= items.size() || toPosition >= items.size()) {
            return;
        }
        BookItem draggedItem = items.get(fromPosition);
        if (draggedItem.type != BookItem.TYPE_PHOTO || draggedItem.photo == null) {
            return;
        }

        if (fromPosition < toPosition) {
            for (int i = fromPosition; i < toPosition; i++) {
                Collections.swap(items, i, i + 1);
            }
        } else {
            for (int i = fromPosition; i > toPosition; i--) {
                Collections.swap(items, i, i - 1);
            }
        }
        notifyItemMoved(fromPosition, toPosition);

        updateMovedPhotoChapter(toPosition);
    }

    /**
     * Ermittelt nach einem Drag & Drop Move das neue Zielkapitel für das verschobene Medium
     * basierend auf dem vorhergehenden Kapitel-Header.
     *
     * @param position Neue Position des Mediums in der Liste.
     */
    private void updateMovedPhotoChapter(int position) {
        BookItem item = items.get(position);
        if (item.type != BookItem.TYPE_PHOTO || item.photo == null) return;

        Long newChapterId = null;
        for (int i = position; i >= 0; i--) {
            BookItem prev = items.get(i);
            if (prev.type == BookItem.TYPE_CHAPTER_HEADER && prev.chapter != null) {
                if (prev.chapter.id != 0) {
                    newChapterId = prev.chapter.id;
                }
                break;
            }
        }
        item.photo.chapterId = newChapterId;
    }

    /**
     * ViewHolder-Klasse für einen Kapitel-Header.
     */
    static class ChapterViewHolder extends RecyclerView.ViewHolder {
        /** ImageView für das Kapitel-Coverbild. */
        ImageView imgCover;

        /** TextView für den Kapiteltitel. */
        TextView txtTitle;

        /** TextView für den Kapitel-Untertitel. */
        TextView txtSubtitle;

        /** TextView für die Kapitelnotizen. */
        TextView txtNotes;

        /** ImageView für den Ein-/Ausklapp-Pfeil. */
        ImageView imgExpand;

        /** Button zum Bearbeiten des Kapitels. */
        ImageView btnEdit;

        /** Button zum Löschen des Kapitels. */
        ImageView btnDelete;

        /**
         * Erstellt einen neuen ChapterViewHolder.
         *
         * @param itemView Das Root-View des Kapitel-Header-Layouts.
         */
        public ChapterViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCover = itemView.findViewById(R.id.imgChapterCover);
            txtTitle = itemView.findViewById(R.id.txtChapterTitle);
            txtSubtitle = itemView.findViewById(R.id.txtChapterSubtitle);
            txtNotes = itemView.findViewById(R.id.txtChapterNotes);
            imgExpand = itemView.findViewById(R.id.imgExpand);
            btnEdit = itemView.findViewById(R.id.btnEditChapter);
            btnDelete = itemView.findViewById(R.id.btnDeleteChapter);
        }
    }

    /**
     * ViewHolder-Klasse für ein Foto- oder Video-Item in der Rasteransicht.
     */
    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        /** ImageView für das Foto/Video-Vorschaubild. */
        ImageView imageView;

        /** ImageView-Badge für den Mehrfachauswahl-Status. */
        ImageView imgSelected;

        /** ImageView-Badge für den Favoriten-Status. */
        ImageView imgFavorite;

        /** ImageView-Badge für vorhandene Mediennotizen. */
        ImageView imgNote;

        /** Container-View für das Video-Badge (Play-Icon + Dauer). */
        View layoutVideoBadge;

        /** TextView zur Anzeige der Videodauer (z. B. "0:15"). */
        TextView txtVideoDuration;

        /**
         * Erstellt einen neuen PhotoViewHolder.
         *
         * @param itemView Das Root-View des Foto/Video-Item Layouts.
         */
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            imgSelected = itemView.findViewById(R.id.imgSelected);
            imgFavorite = itemView.findViewById(R.id.imgFavorite);
            imgNote = itemView.findViewById(R.id.imgNote);
            layoutVideoBadge = itemView.findViewById(R.id.layoutVideoBadge);
            txtVideoDuration = itemView.findViewById(R.id.txtVideoDuration);
        }
    }
}
