package com.example.lab5_20216352;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface Listener {
        void onEventClick(Event event);
        void onDeleteClick(Event event);
    }

    private final List<Event> events;
    private final Listener listener;

    public EventAdapter(List<Event> events, Listener listener) {
        this.events = events;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);
        holder.txtName.setText(event.name);
        holder.txtDate.setText(event.getFormattedDate());
        holder.txtRemaining.setText(event.getTimeRemaining());
        holder.txtPeriod.setText(event.isAnnual() ? "Anual" : "Unica vez");

        int colorRes = event.isAnnual() ? R.color.event_annual : R.color.event_once;
        int color = ContextCompat.getColor(holder.itemView.getContext(), colorRes);
        holder.colorBar.setBackgroundColor(color);
        holder.txtPeriod.setTextColor(color);

        holder.itemView.setOnClickListener(v -> listener.onEventClick(event));
        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClick(event));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtDate, txtRemaining, txtPeriod;
        ImageButton btnDelete;
        View colorBar;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtDate = itemView.findViewById(R.id.txtDate);
            txtRemaining = itemView.findViewById(R.id.txtRemaining);
            txtPeriod = itemView.findViewById(R.id.txtPeriod);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            colorBar = itemView.findViewById(R.id.colorBar);
        }
    }
}
