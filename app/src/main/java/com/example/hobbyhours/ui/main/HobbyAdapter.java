package com.example.hobbyhours.ui.main;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hobbyhours.databinding.ItemHobbyBinding;
import com.example.hobbyhours.model.Hobby;
import java.util.ArrayList;
import java.util.List;

public class HobbyAdapter extends RecyclerView.Adapter<HobbyAdapter.HobbyViewHolder> {
    private List<Hobby> hobbies = new ArrayList<>();
    private final OnHobbyClickListener listener;

    public interface OnHobbyClickListener {
        void onHobbyClick(Hobby hobby);
    }

    public HobbyAdapter(OnHobbyClickListener listener) {
        this.listener = listener;
    }

    public void setHobbies(List<Hobby> hobbies) {
        this.hobbies = hobbies;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HobbyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHobbyBinding binding = ItemHobbyBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new HobbyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HobbyViewHolder holder, int position) {
        holder.bind(hobbies.get(position));
    }

    @Override
    public int getItemCount() {
        return hobbies.size();
    }

    class HobbyViewHolder extends RecyclerView.ViewHolder {
        private final ItemHobbyBinding binding;

        HobbyViewHolder(ItemHobbyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Hobby hobby) {
            binding.textHobbyTitle.setText(hobby.getName());
            binding.textHobbyDescription.setText(hobby.getDescription());
            binding.getRoot().setOnClickListener(v -> listener.onHobbyClick(hobby));
        }
    }
}
