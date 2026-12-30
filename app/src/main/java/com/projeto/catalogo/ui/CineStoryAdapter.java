package com.projeto.catalogo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.projeto.catalogo.R;
import com.projeto.catalogo.model.CineStory;

import java.util.ArrayList;
import java.util.List;

/** Adapter para exibir o carrossel de CineStories (24h) no topo do Feed Social. */
public class CineStoryAdapter extends RecyclerView.Adapter<CineStoryAdapter.StoryViewHolder> {

    public interface OnStoryClickListener {
        void onStoryClick(CineStory story);

        void onCriarStoryClick();
    }

    private List<CineStory> stories = new ArrayList<>();
    private final OnStoryClickListener listener;

    public CineStoryAdapter(OnStoryClickListener listener) {
        this.listener = listener;
    }

    public void setStories(List<CineStory> lista) {
        this.stories = lista != null ? lista : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cine_story, parent, false);
        return new StoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull StoryViewHolder holder, int position) {
        if (position == 0) {
            // Item 0: Criar novo Story
            holder.tvNomeStory.setText("Seu Story");
            holder.imgAddPlusStory.setVisibility(View.VISIBLE);
            holder.ringStoryGradient.setVisibility(View.GONE);
            holder.imgAvatarStory.setImageResource(R.drawable.ic_person);
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onCriarStoryClick();
            });
            return;
        }

        CineStory story = stories.get(position - 1);
        holder.tvNomeStory.setText(story.getNomeUsuario());
        holder.imgAddPlusStory.setVisibility(View.GONE);
        holder.ringStoryGradient.setVisibility(View.VISIBLE);

        if (story.getAvatarUsuario() != null && !story.getAvatarUsuario().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(story.getAvatarUsuario())
                    .circleCrop()
                    .into(holder.imgAvatarStory);
        } else {
            holder.imgAvatarStory.setImageResource(R.drawable.ic_person);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onStoryClick(story);
        });
    }

    @Override
    public int getItemCount() {
        return stories.size() + 1; // +1 para o botão "Seu Story"
    }

    static class StoryViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAvatarStory;
        ImageView imgAddPlusStory;
        View ringStoryGradient;
        TextView tvNomeStory;

        public StoryViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAvatarStory = itemView.findViewById(R.id.imgAvatarStory);
            imgAddPlusStory = itemView.findViewById(R.id.imgAddPlusStory);
            ringStoryGradient = itemView.findViewById(R.id.ringStoryGradient);
            tvNomeStory = itemView.findViewById(R.id.tvNomeStory);
        }
    }
}
