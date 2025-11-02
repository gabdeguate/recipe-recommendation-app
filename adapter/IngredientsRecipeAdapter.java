package com.example.myapplication.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.api.RecipeDetail.ExtendedIngredient;
import java.util.List;

/**
 * Adapter for displaying a list of extended recipe ingredients in a RecyclerView.
 * It formats and presents each ingredient with its quantity and unit.
 */
public class IngredientsRecipeAdapter extends RecyclerView.Adapter<IngredientsRecipeAdapter.IngredientViewHolder> {
    private final List<ExtendedIngredient> ingredients;

    /**
     * Constructs a new IngredientsRecipeAdapter.
     * @param ingredients The list of {@link ExtendedIngredient} objects to be displayed.
     */
    public IngredientsRecipeAdapter(List<ExtendedIngredient> ingredients) {
        this.ingredients = ingredients;
    }

    /**
     * Provides a reference to the views for each data item (ingredient).
     * This is an inner static class that defines the layout of each ingredient item in the RecyclerView.
     */
    public static class IngredientViewHolder extends RecyclerView.ViewHolder {
        public final TextView ingredientNumberText;
        public final TextView ingredientDescriptionText;

        /**
         * Constructs a new IngredientViewHolder.
         * @param view The View for the individual list item.
         */
        public IngredientViewHolder(View view) {
            super(view);
            ingredientNumberText = view.findViewById(R.id.ingredientNumberText);
            ingredientDescriptionText = view.findViewById(R.id.ingredientDescriptionText);
        }
    }

    /**
     * Called when RecyclerView needs a new {@link ViewHolder} of the given type to represent
     * an item.
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     * @return A new IngredientViewHolder that holds a View of the given view type.
     */
    @NonNull
    @Override
    public IngredientViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_ingredient, parent, false);
        return new IngredientViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the {@link ViewHolder#itemView} to reflect the item at the given
     * position, setting the ingredient number and formatted description.
     * @param holder The IngredientViewHolder which should be updated to represent the contents of the
     *               item at the given `position` in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull IngredientViewHolder holder, int position) {
        ExtendedIngredient ingredient = ingredients.get(position);
        holder.ingredientNumberText.setText(String.valueOf(position + 1));
        holder.ingredientDescriptionText.setText(formatIngredientText(ingredient));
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
     * Formats the ingredient details into a readable string, including amount, unit, and name.
     * It handles formatting of the amount to avoid unnecessary decimal places for whole numbers.
     * @param ingredient The {@link ExtendedIngredient} object to format.
     * @return A formatted string representation of the ingredient.
     */
    private String formatIngredientText(ExtendedIngredient ingredient) {
        StringBuilder formattedText = new StringBuilder();
        if (ingredient.getAmount() != 0.0) {
            // Format amount to avoid .0 if it's a whole number
            String amount = (ingredient.getAmount() == (long) ingredient.getAmount()) ?
                            String.valueOf((long) ingredient.getAmount()) :
                            String.valueOf(ingredient.getAmount());
            formattedText.append(amount);
        }
        if (ingredient.getUnit() != null && !ingredient.getUnit().isEmpty()) {
            formattedText.append(" ").append(ingredient.getUnit());
        }
        if (ingredient.getName() != null && !ingredient.getName().isEmpty()) {
            formattedText.append(" ").append(ingredient.getName());
        }

        return formattedText.toString().trim();
    }
} 