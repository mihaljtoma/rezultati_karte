package com.example.partiekarte;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StringAdapter extends RecyclerView.Adapter<StringAdapter.StringViewHolder> {
    private Context context;
    private List<StringEntity> stringList;
    private StringAdapter.OnItemClickListener listener;


    public StringAdapter(Context context, List<StringEntity> stringList, StringAdapter.OnItemClickListener listener) {
        this.context = context;
        this.stringList = stringList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StringViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_string, parent, false);
        return new StringViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull StringViewHolder holder, int position) {
        StringEntity string = stringList.get(position);
        holder.textViewString.setText(string.getStringValue());

        if (string.getIsHidden().toString().trim().equals("1")) {
            holder.itemView.setBackgroundResource(R.drawable.dark_background);
            holder.textViewString.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else {
            holder.itemView.setBackgroundResource(R.drawable.background);
            holder.textViewString.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
            Log.d("wdq","erwq");

        }
    }

    @Override
    public int getItemCount() {
        return stringList.size();
    }
    public interface OnItemClickListener {
        void onItemClick(StringEntity string);

        void onItemLongClick(StringEntity string);
    }

    public class StringViewHolder extends RecyclerView.ViewHolder {
        TextView textViewString;

        public StringViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewString = itemView.findViewById(R.id.textViewString);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemClick(stringList.get(position));
                    }
                }
            });

            itemView.setOnLongClickListener(new View.OnLongClickListener() {
                @Override
                public boolean onLongClick(View view) {
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && listener != null) {
                        listener.onItemLongClick(stringList.get(position));
                        if(!stringList.get(position).getIsHidden().toString().trim().equals("0")) {
                            itemView.setBackgroundResource(R.drawable.dark_background);
                            textViewString.setTextColor(ContextCompat.getColor(context, R.color.white));
                        }else{
                            itemView.setBackgroundResource(R.drawable.background);
                            textViewString.setTextColor(ContextCompat.getColor(context, android.R.color.darker_gray));
                        }
                        return true; // Consume the long click event
                    }
                    return false;
                }
            });
        }
    }
}