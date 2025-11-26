package com.example.partiekarte;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class LegendItemAdapter extends RecyclerView.Adapter<LegendItemAdapter.LegendItemViewHolder> {
    private List<LegendItem> legendItems;

    public LegendItemAdapter(List<LegendItem> legendItems) {
        this.legendItems = legendItems;
    }

    @NonNull
    @Override
    public LegendItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.legend_item_layout, parent, false);
        return new LegendItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LegendItemViewHolder holder, int position) {
        LegendItem legendItem = legendItems.get(position);
        holder.bind(legendItem);
    }

    @Override
    public int getItemCount() {
        return legendItems.size();
    }

    public static class LegendItemViewHolder extends RecyclerView.ViewHolder {
        private View legendColorTextView;
        private TextView legendNameTextView;

        public LegendItemViewHolder(@NonNull View itemView) {
            super(itemView);
            legendColorTextView = itemView.findViewById(R.id.legendColorView);
            legendNameTextView = itemView.findViewById(R.id.legendNameTextView);
        }

        public void bind(LegendItem legendItem) {
            legendColorTextView.setBackgroundColor(legendItem.getColor());
            legendNameTextView.setText(legendItem.getName());
        }
    }
}