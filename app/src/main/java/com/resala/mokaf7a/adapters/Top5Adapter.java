package com.resala.mokaf7a.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.resala.mokaf7a.R;
import com.resala.mokaf7a.classes.Top5Item;

import java.util.ArrayList;

public class Top5Adapter extends RecyclerView.Adapter<Top5Adapter.ViewHolder> {
    private final ArrayList<Top5Item> top5Items;
    private Context context;

    public Top5Adapter(ArrayList<Top5Item> top5Items, Context context) {
        this.top5Items = top5Items;
        this.context = context;
    }

    /**
     * Called when RecyclerView needs a new {@link Top5Adapter.ViewHolder} of the given type to
     * represent an item. This new ViewHolder should be constructed with a new View that can represent
     * the items of the given type. You can either create a new View manually or inflate it from an
     * XML layout file.
     *
     * @param parent   The ViewGroup into which the new View will be added after it is bound to an
     *                 adapter position.
     * @param viewType The view type of the new View.
     * @return A new ViewHolder that holds a View of the given view type.
     * @see #getItemViewType(int)
     * @see #onBindViewHolder(Top5Adapter.ViewHolder, int)
     */
    @NonNull
    @Override
    public Top5Adapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.top5_item, parent, false);
        return new Top5Adapter.ViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position. This method should update
     * the contents of the {@link Top5Adapter.ViewHolder#itemView} to reflect the item at the given
     * position.
     *
     * <p>Note that unlike {@link ListView}, RecyclerView will not call this method again if the
     * position of the item changes in the data set unless the item itself is invalidated or the new
     * position cannot be determined. For this reason, you should only use the <code>position</code>
     * parameter while acquiring the related data item inside this method and should not keep a copy
     * of it. If you need the position of an item later on (e.g. in a click listener), use {@link
     * Top5Adapter.ViewHolder#getBindingAdapterPosition()} which will have the updated adapter position.
     *
     * @param holder   The ViewHolder which should be updated to represent the contents of the item at
     *                 the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull Top5Adapter.ViewHolder holder, int position) {
        Top5Item item = top5Items.get(position);
        holder.Username.setText(item.getName());
        holder.count.setText(String.valueOf(item.getTotal()));
        holder.attendanceBar.setProgress(item.progress);
        if (!item.isDay) holder.type.setVisibility(View.GONE);
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     *
     * @return The total number of items in this adapter.
     */
    @Override
    public int getItemCount() {
        return top5Items.size();
    }

    /**
     * ***************************************************************************
     */
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView Username;
        TextView count;
        TextView type;
        ProgressBar attendanceBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            Username = itemView.findViewById(R.id.userName);
            count = itemView.findViewById(R.id.userCount);
            type = itemView.findViewById(R.id.type);
            attendanceBar = itemView.findViewById(R.id.determinateBar);
        }
    }
}
