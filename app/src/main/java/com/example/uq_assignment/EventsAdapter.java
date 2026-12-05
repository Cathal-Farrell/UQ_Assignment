package com.example.uq_assignment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// RecyclerView code sampled from https://www.geeksforgeeks.org/android/android-recyclerview/
public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventsHolder> {

    public interface OnItemClickListener {
        void onItemClick(Item item, int position);
    }

    List<Item> eventsList;
    private final OnItemClickListener listener;

    public EventsAdapter(List<Item> eventsList, OnItemClickListener listener) {
        this.eventsList = eventsList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventsHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_item, parent, false);
        return new EventsHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventsAdapter.EventsHolder holder, int position) {
        Item event = eventsList.get(position);

        holder.tvChildName.setText(event.title);
        holder.tvChildDate.setText(event.startDate + " - " + event.endDate + " | " + event.startTime + " - " + event.endTime);
        holder.tvChildDescription.setText(event.desc);

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            listener.onItemClick(eventsList.get(pos), pos);
        });
    }

    @Override
    public int getItemCount() {
        return eventsList.size();
    }

    // ViewHolder class
    static class EventsHolder extends RecyclerView.ViewHolder {
        TextView tvChildName, tvChildDate, tvChildDescription;

        public EventsHolder(@NonNull View itemView) {

            super(itemView);

            tvChildName = itemView.findViewById(R.id.tvChildName);
            tvChildDate = itemView.findViewById(R.id.tvChildDate);
            tvChildDescription = itemView.findViewById(R.id.tvChildDescription);
        }
    }
}
