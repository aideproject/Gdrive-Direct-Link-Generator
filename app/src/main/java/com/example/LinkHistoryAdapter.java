package com.example;

import android.content.Context;
import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.data.LinkHistoryEntity;

import java.util.Objects;

/**
 * RecyclerView adapter displaying recently generated Google Drive direct download links.
 */
public class LinkHistoryAdapter
        extends ListAdapter<LinkHistoryEntity, LinkHistoryAdapter.HistoryViewHolder> {

    public interface OnHistoryItemListener {
        void onItemSelected(@NonNull LinkHistoryEntity item);

        void onCopyClicked(@NonNull LinkHistoryEntity item);

        void onDeleteClicked(@NonNull LinkHistoryEntity item);
    }

    private final OnHistoryItemListener listener;

    public LinkHistoryAdapter(@NonNull OnHistoryItemListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<LinkHistoryEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<LinkHistoryEntity>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull LinkHistoryEntity oldItem,
                        @NonNull LinkHistoryEntity newItem
                ) {
                    return oldItem.id == newItem.id
                            || Objects.equals(oldItem.fileId, newItem.fileId);
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull LinkHistoryEntity oldItem,
                        @NonNull LinkHistoryEntity newItem
                ) {
                    return oldItem.id == newItem.id
                            && oldItem.createdAt == newItem.createdAt
                            && Objects.equals(oldItem.fileId, newItem.fileId)
                            && Objects.equals(oldItem.originalLink, newItem.originalLink)
                            && Objects.equals(oldItem.directLink, newItem.directLink);
                }
            };

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_link_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static final class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvDirectLink;
        private final TextView tvMeta;
        private final ImageButton btnCopy;
        private final ImageButton btnDelete;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDirectLink = itemView.findViewById(R.id.tv_item_direct_link);
            tvMeta = itemView.findViewById(R.id.tv_item_meta);
            btnCopy = itemView.findViewById(R.id.btn_item_copy);
            btnDelete = itemView.findViewById(R.id.btn_item_delete);
        }

        void bind(@NonNull LinkHistoryEntity item, @NonNull OnHistoryItemListener listener) {
            Context context = itemView.getContext();
            tvDirectLink.setText(item.directLink);

            CharSequence relativeTime = DateUtils.getRelativeTimeSpanString(
                    item.createdAt,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS,
                    DateUtils.FORMAT_ABBREV_RELATIVE
            );
            String shortId = item.fileId.length() > 14
                    ? item.fileId.substring(0, 14) + "…"
                    : item.fileId;
            String idLabel = context.getString(R.string.history_file_id_format, shortId);
            tvMeta.setText(relativeTime + " • " + idLabel);

            itemView.setOnClickListener(v -> listener.onItemSelected(item));
            btnCopy.setOnClickListener(v -> listener.onCopyClicked(item));
            btnDelete.setOnClickListener(v -> listener.onDeleteClicked(item));
        }
    }
}
