package com.example.hobbyhours.ui.details;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.hobbyhours.databinding.ItemSessionBinding;
import com.example.hobbyhours.model.Session;
import com.example.hobbyhours.utils.DateUtils;
import com.example.hobbyhours.utils.FormatUtils;
import java.util.ArrayList;
import java.util.List;

public class SessionAdapter extends RecyclerView.Adapter<SessionAdapter.SessionViewHolder> {
    private List<Session> sessions = new ArrayList<>();

    public void setSessions(List<Session> sessions) {
        this.sessions = sessions;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SessionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSessionBinding binding = ItemSessionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SessionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SessionViewHolder holder, int position) {
        holder.bind(sessions.get(position));
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    class SessionViewHolder extends RecyclerView.ViewHolder {
        private final ItemSessionBinding binding;

        SessionViewHolder(ItemSessionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Session session) {
            binding.textSessionDate.setText(DateUtils.getDayName(session.getStartTime()));
            binding.textSessionDuration.setText(FormatUtils.formatDuration(session.getDurationMinutes()));
            binding.textSessionXp.setText(String.format("+%d XP", session.getXpEarned()));
        }
    }
}
