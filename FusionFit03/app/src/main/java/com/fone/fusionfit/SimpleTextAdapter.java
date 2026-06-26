package com.fone.fusionfit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SimpleTextAdapter extends RecyclerView.Adapter<SimpleTextAdapter.VH> {
    public interface OnItemClickListener { void onItemClick(int position); }
    public interface OnItemLongClickListener { boolean onItemLongClick(int position); }

    private final ArrayList<String> data;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public SimpleTextAdapter(ArrayList<String> data) { this.data = data; }

    public void setOnItemClickListener(OnItemClickListener l) { this.clickListener = l; }
    public void setOnItemLongClickListener(OnItemLongClickListener l) { this.longClickListener = l; }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_simple_text, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        h.tv.setText(data.get(position));
        if (clickListener != null) {
            h.itemView.setOnClickListener(view -> clickListener.onItemClick(h.getAdapterPosition()));
        } else {
            h.itemView.setOnClickListener(null);
        }
        if (longClickListener != null) {
            h.itemView.setOnLongClickListener(view -> longClickListener.onItemLongClick(h.getAdapterPosition()));
        } else {
            h.itemView.setOnLongClickListener(null);
        }
    }

    @Override public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder { TextView tv; VH(@NonNull View itemView){ super(itemView); tv = itemView.findViewById(R.id.tvLine);} }
}
