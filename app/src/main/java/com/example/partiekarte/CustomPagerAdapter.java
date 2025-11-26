package com.example.partiekarte;


import android.content.Context;
import android.graphics.Color;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;

import org.eazegraph.lib.charts.BarChart;
import org.eazegraph.lib.charts.PieChart;
import org.eazegraph.lib.charts.ValueLineChart;
import org.eazegraph.lib.models.BarModel;
import org.eazegraph.lib.models.PieModel;
import org.eazegraph.lib.models.ValueLinePoint;
import org.eazegraph.lib.models.ValueLineSeries;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CustomPagerAdapter extends PagerAdapter {

    private Context context;
    private LayoutInflater inflater;
    private int numWinners;
    private List<Player> players;
    private SparseArray<View> instantiatedViews = new SparseArray<>();

    public CustomPagerAdapter(Context context, int numWinners, List<Player> players) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.numWinners = numWinners;
        this.players = players;
    }


    @Override
    public int getCount() {
        return 3; // Number of custom views
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }
    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        View view;

        if (position == 0) {
            view = inflater.inflate(R.layout.content_custom_view_1, container, false);
        }else if (position == 1){
            view = inflater.inflate(R.layout.content_custom_view_2, container, false);
        } else {
            view = inflater.inflate(R.layout.content_custom_view_3, container, false);
        }
        container.addView(view);
        // Call generateData() for custom views
        if (position == 0) {
            generateData(view);

        } else if (position == 1) {
            BarChart barChart = view.findViewById(R.id.barChart);
            //barChart.startAnimation();
            generateData2(view);
        } else if (position == 2){
generateData3(view);
        }
            return view;
    }

    private void generateData3(View view) {
        createLineValueChart(players,view);
    }
    private void createLineValueChart( List<Player> playerList, View view) {
        ValueLineChart mCubicValueLineChart = view.findViewById(R.id.cubiclinechart);
        ValueLineSeries series = new ValueLineSeries();
        series.setColor(0xFF56B7F1);
        Boolean isrem=false;
        int remainingWins;
        series.addPoint(new ValueLinePoint("player.getUserName().trim()", playerList.get(0).getPartiesWinCount()));
        for (Player player : playerList) {
            int wins = player.getPartiesWinCount();
            series.addPoint(new ValueLinePoint(player.getUserName().trim(), wins));
        }
        int totalWins = calculateTotalWins2( playerList);
        if (totalWins < numWinners) {
            remainingWins = numWinners - totalWins;
            series.addPoint(new ValueLinePoint("ostali", remainingWins));
        isrem=true;
            series.addPoint(new ValueLinePoint("player.getUserName().trim()", remainingWins));

        }
        if(!isrem)
        series.addPoint(new ValueLinePoint("player.getUserName().trim()",playerList.get(playerList.size() - 1).getPartiesWinCount()));

        mCubicValueLineChart.addSeries(series);
        mCubicValueLineChart.startAnimation();
    }
    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    // Method to generate data for custom view 1
    public void generateData(View view) {
        setupPieChart(view);

    }
    public void generateData2(View view) {
        createBarChart((BarChart) view.findViewById(R.id.barChart), players, view);
    }

    private void createBarChart(BarChart barChart, List<Player> playerList, View view) {
        barChart.clearChart();
        barChart.startAnimation();
        for (Player player : playerList) {
            int wins = player.getPartiesWinCount();
            int color = getColorForPlayer();
            barChart.addBar(new BarModel(player.getUserName(), wins, color));
            barChart.startAnimation();

        }

        int totalWins = calculateTotalWins2( playerList);
        if (totalWins < numWinners) {
            int remainingWins = numWinners - totalWins;
            barChart.addBar(new BarModel("Ostali", remainingWins, Color.BLACK));
        }
        barChart.startAnimation();
    }
    private int calculateTotalWins2( List<Player> playerList) {
        int totalWins = 0;
        for (Player player : playerList) {
            totalWins += player.getPartiesWinCount();
        }
        return totalWins;
    }
    private void setupPieChart(View view) {
        PieChart pieChart = view.findViewById(R.id.pieChartStat);
        pieChart.setVisibility(View.VISIBLE);
        pieChart.clearChart();
        createPieChart(pieChart, players,view);
    }
    public void startAnimation(int position) {
        View view = instantiatedViews.get(position);
        if (view != null) {
            if (position == 0) {
                PieChart pieChart = view.findViewById(R.id.pieChartStat);
                pieChart.startAnimation();
                BarChart barChart = view.findViewById(R.id.barChart);
                barChart.startAnimation(); // Start the bar chart animation

            }else if (position == 1) {
                BarChart barChart = view.findViewById(R.id.barChart);
                barChart.startAnimation(); // Start the bar chart animation
            }
            // Add more conditions if you have more views that need animations
        }
    }
    private int calculateTotalWins(PieChart pieChart, List<Player> playerList) {
        int totalWins = 0;
        for (Player player : playerList) {
            totalWins += player.getPartiesWinCount(); // Assuming you have a method to get the wins of a player
        }

        int wins = numWinners - totalWins;
        if (wins > 0) {
            pieChart.addPieSlice(new PieModel("ostali", wins, Color.BLACK));
        }

        return totalWins;
    }

    private void createPieChart(PieChart pieChart, List<Player> playerList, View view) {
        List<LegendItem> legendItemList = new ArrayList<>();
        int totalWins = calculateTotalWins2( playerList);
        if (totalWins < numWinners) {
            int remainingWins = numWinners - totalWins;
            pieChart.addPieSlice(new PieModel("Ostali", remainingWins, Color.GRAY));
            setLegendItemsForRest(legendItemList);
        }
        for (PieModel pie : pieChart.getData()) {
            if (pie.getLegendLabel().equals("ostali")) {

            }
        }
        for (Player player : playerList) {
            int wins = player.getPartiesWinCount();
            int color = getColorForPlayer();
            setLegendItems(legendItemList, color, player.getUserName());
            pieChart.addPieSlice(new PieModel(player.getName(), wins, color));
        }
        populateLegendItems(legendItemList,view);
        pieChart.startAnimation();
    }

    private void populateLegendItems(List<LegendItem> legendItemList,View view) {
        RecyclerView legendRecyclerView = view.findViewById(R.id.legendLayoutRecyclerView);
        legendRecyclerView.setVisibility(View.VISIBLE);
        LegendItemAdapter legendAdapter = new LegendItemAdapter(legendItemList);
        legendRecyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));
        legendRecyclerView.setAdapter(legendAdapter);
    }

    private void setLegendItems(List<LegendItem> legendItems, int color, String name) {
        legendItems.add(new LegendItem(color, name));
    }

    private void setLegendItemsForRest(List<LegendItem> legendItems) {
        legendItems.add(new LegendItem(Color.GRAY, "Ostali"));
    }

    private int getColorForPlayer() {
        Random random = new Random();
        // Generate RGB values within the range (0, 256) to create a color
        int r = random.nextInt(256);
        int g = random.nextInt(256);
        int b = random.nextInt(256);
        // Combine RGB values to create the color
        return Color.rgb(r, g, b);
    }


}