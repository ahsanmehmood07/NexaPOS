package com.example.nexapos;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;

public class ListHelper {

    // Makes a ListView exactly as tall as its rows so it can sit inside a ScrollView
    public static void fitHeight(ListView listView) {
        ListAdapter adapter = listView.getAdapter();
        if (adapter == null) return;

        int widthSpec = View.MeasureSpec.makeMeasureSpec(
                listView.getResources().getDisplayMetrics().widthPixels,
                View.MeasureSpec.AT_MOST);
        int heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED);

        int total = 0;
        for (int i = 0; i < adapter.getCount(); i++) {
            View item = adapter.getView(i, null, listView);
            item.measure(widthSpec, heightSpec);
            total += item.getMeasuredHeight();
        }

        ViewGroup.LayoutParams params = listView.getLayoutParams();
        params.height = total + listView.getDividerHeight() * Math.max(adapter.getCount() - 1, 0);
        listView.setLayoutParams(params);
        listView.requestLayout();
    }
}