package com.resala.mokaf7a.utils;

import android.content.Context;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Filter;

import androidx.annotation.NonNull;

import java.util.Arrays;
import java.util.List;

/**
 * Turns an AutoCompleteTextView into a fixed list: no typing, a tap shows every choice.
 * An old free-text value already saved stays shown until the user picks a choice.
 */
public final class Dropdown {

    private Dropdown() {
    }

    public static void fixedList(AutoCompleteTextView field, String[] choices, boolean enabled) {
        field.setAdapter(new AllChoices(field.getContext(), Arrays.asList(choices)));
        field.setInputType(InputType.TYPE_NULL);
        field.setKeyListener(null);
        field.setFocusable(false);
        field.setEnabled(enabled);
        field.setOnClickListener(v -> field.showDropDown());
    }

    /** Always offers the whole list, whatever text the field shows. */
    private static final class AllChoices extends ArrayAdapter<String> {
        private final List<String> all;

        AllChoices(Context context, List<String> choices) {
            super(context, android.R.layout.simple_list_item_1, choices);
            this.all = choices;
        }

        @NonNull
        @Override
        public Filter getFilter() {
            return new Filter() {
                @Override
                protected FilterResults performFiltering(CharSequence constraint) {
                    FilterResults results = new FilterResults();
                    results.values = all;
                    results.count = all.size();
                    return results;
                }

                @Override
                protected void publishResults(CharSequence constraint, FilterResults results) {
                    notifyDataSetChanged();
                }
            };
        }
    }
}
