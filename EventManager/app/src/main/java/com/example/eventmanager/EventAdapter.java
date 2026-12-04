package com.example.eventmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private final ArrayList<Event> events;

    public EventAdapter(ArrayList<Event> events) {
        this.events = events;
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
        holder.name.setText(event.getName());
        holder.type.setText(event.getType());
        holder.date.setText(holder.itemView.getContext().getString(R.string.event_date_format, event.getDate()));
        holder.location.setText(holder.itemView.getContext().getString(R.string.event_location_format, event.getLocation()));
        holder.organiser.setText(holder.itemView.getContext().getString(R.string.event_organiser_format, event.getOrganiser()));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView type;
        final TextView date;
        final TextView location;
        final TextView organiser;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textEventName);
            type = itemView.findViewById(R.id.textEventType);
            date = itemView.findViewById(R.id.textEventDate);
            location = itemView.findViewById(R.id.textEventLocation);
            organiser = itemView.findViewById(R.id.textEventOrganiser);
        }
    }
}
