package com.fone.fusionfit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SimpleTextAdapter extends RecyclerView.Adapter<SimpleTextAdapter.VH> {
    private final ArrayList<String> data;
    public SimpleTextAdapter(ArrayList<String> data) { this.data = data; }
    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_simple_text, parent, false);
        return new VH(v);
    }
    @Override public void onBindViewHolder(@NonNull VH h, int position) { h.tv.setText(data.get(position)); }
    @Override public int getItemCount() { return data.size(); }
    static class VH extends RecyclerView.ViewHolder { TextView tv; VH(@NonNull View itemView){ super(itemView); tv = itemView.findViewById(R.id.tvLine);} }
}
