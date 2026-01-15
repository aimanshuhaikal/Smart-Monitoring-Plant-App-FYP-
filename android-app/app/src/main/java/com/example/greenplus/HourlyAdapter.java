package com.example.greenplus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;
import com.squareup.picasso.Picasso;

import java.util.List;

public class HourlyAdapter extends RecyclerView.Adapter<HourlyAdapter.ViewHolder> {
    private List<HourlyWeather> list;

    public HourlyAdapter(List<HourlyWeather> list) { this.list = list; }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_hourly, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        HourlyWeather weather = list.get(position);
        holder.time.setText(weather.getTime());
        holder.temp.setText(weather.getTemp());
        String iconUrl = "https://openweathermap.org/img/wn/" + weather.getIcon() + "@2x.png";
        Picasso.get().load(iconUrl).into(holder.icon);
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView time, temp;
        ImageView icon;
        public ViewHolder(View itemView) {
            super(itemView);
            time = itemView.findViewById(R.id.tvTime);
            temp = itemView.findViewById(R.id.tvTemp);
            icon = itemView.findViewById(R.id.imgIcon);
        }
    }
}
