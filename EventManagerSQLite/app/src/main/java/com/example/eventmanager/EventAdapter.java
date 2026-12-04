package com.example.eventmanager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    private final ArrayList<Event> events;
    private final OnEventActionListener eventActionListener;

    public interface OnEventActionListener {
        void onEditClick(Event event);
        void onDeleteClick(Event event);
    }

    public EventAdapter(ArrayList<Event> events, OnEventActionListener eventActionListener) {
        this.events = events;
        this.eventActionListener = eventActionListener;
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

        holder.status.setText(holder.itemView.getContext().getString(R.string.event_status_format, event.getStatus()));
        if ("Completed".equals(event.getStatus())) {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_completed));
        } else if ("Cancelled".equals(event.getStatus())) {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_cancelled));
        } else {
            holder.status.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.status_upcoming));
        }

        holder.editButton.setOnClickListener(v -> {
            if (eventActionListener != null) {
                eventActionListener.onEditClick(event);
            }
        });
        holder.deleteButton.setOnClickListener(v -> {
            if (eventActionListener != null) {
                eventActionListener.onDeleteClick(event);
            }
        });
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
        final TextView status;
        final Button editButton;
        final Button deleteButton;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.textEventName);
            type = itemView.findViewById(R.id.textEventType);
            date = itemView.findViewById(R.id.textEventDate);
            location = itemView.findViewById(R.id.textEventLocation);
            organiser = itemView.findViewById(R.id.textEventOrganiser);
            status = itemView.findViewById(R.id.textEventStatus);
            editButton = itemView.findViewById(R.id.buttonEditEvent);
            deleteButton = itemView.findViewById(R.id.buttonDeleteEvent);
        }
    }
}
