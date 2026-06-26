package com.fone.fusionfit;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.fone.fusionfit.models.Moderator;

import java.util.ArrayList;

public class ModeratorAdapter extends RecyclerView.Adapter<ModeratorAdapter.VH> {

    public interface OnModeratorActionListener {
        void onEdit(Moderator moderator);
        void onDelete(Moderator moderator);
    }

    ArrayList<Moderator> data;
    OnModeratorActionListener listener;

    public ModeratorAdapter(ArrayList<Moderator> data, OnModeratorActionListener l) {
        this.data = data;
        this.listener = l;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_moderator, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Moderator m = data.get(position);
        h.tvName.setText(m.firstName + " " + m.lastName);
        h.tvEmail.setText(m.email);
        h.tvDomain.setText(m.domain != null ? m.domain : "");
        h.btnEdit.setOnClickListener(v -> { if (listener != null) listener.onEdit(m); });
        h.btnDelete.setOnClickListener(v -> { if (listener != null) listener.onDelete(m); });
    }

    @Override
    public int getItemCount() { return data.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvDomain;
        ImageButton btnEdit, btnDelete;
        ImageView ivAvatar;
        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvDomain = itemView.findViewById(R.id.tvDomain);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            ivAvatar = itemView.findViewById(R.id.ivAvatar);
        }
    }
}
