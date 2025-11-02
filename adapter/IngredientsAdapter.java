package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.dataModel.UserIngredient;

import java.util.List;

/**
 * Adapter for displaying a list of user ingredients in a RecyclerView.
 * This adapter is typically used in the MainActivity to show the ingredients the user currently possesses.
 */
public class IngredientsAdapter extends RecyclerView.Adapter<IngredientsAdapter.ViewHolder> {
    private final List<UserIngredient> ingredients;

    /**
     * Constructs a new IngredientsAdapter.
     * @param ingredients The list of UserIngredient objects to be displayed.
     */
    public IngredientsAdapter(List<UserIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    /**
     * Called when RecyclerView needs a new {@link ViewHolder} of the given type to represent
     * an item.
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     * @return A new ViewHolder that holds a View of the given view type.
     */
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_1, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the {@link ViewHolder#itemView} to reflect the item at the given
     * position.
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *               item at the given `position` in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UserIngredient ingredient = ingredients.get(position);
        holder.ingredientNameText.setText(ingredient.getName());
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     * @return The total number of items in this adapter.
     */
    @Override
    public int getItemCount() {
        return ingredients.size();
    }

    /**
     * Provides a reference to the views for each data item.
     * This is an inner static class that defines the layout of each item in the RecyclerView.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView ingredientNameText;

        /**
         * Constructs a new ViewHolder.
         * @param view The View for the individual list item.
         */
        ViewHolder(View view) {
            super(view);
            ingredientNameText = view.findViewById(android.R.id.text1);
        }
    }
} 