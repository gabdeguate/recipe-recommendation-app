package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.MainActivity;
import com.example.myapplication.R;
import com.example.myapplication.RecipeDetailActivity;
import com.example.myapplication.api.Recipe;
import com.example.myapplication.dataModel.UserIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying a list of recommended meals (recipes) in a RecyclerView.
 * It handles the creation and binding of views for each recipe item, and launches
 * {@link RecipeDetailActivity} when a recipe is clicked.
 */
public class MealsAdapter extends RecyclerView.Adapter<MealsAdapter.ViewHolder> {
    private final List<Recipe> meals;
    private final Context context;
    private final List<UserIngredient> ownedIngredients;

    /**
     * Constructs a new MealsAdapter.
     * @param context The context of the calling activity.
     * @param meals The list of {@link Recipe} objects to be displayed.
     * @param ownedIngredients The list of {@link UserIngredient} objects the user currently possesses.
     */
    public MealsAdapter(Context context, List<Recipe> meals, List<UserIngredient> ownedIngredients) {
        this.context = context;
        this.meals = meals;
        this.ownedIngredients = ownedIngredients;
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
                .inflate(R.layout.item_recipe, parent, false);
        return new ViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the {@link ViewHolder#itemView} to reflect the item at the given
     * position, including setting the recipe title, ingredient counts, and click listener.
     * @param holder The ViewHolder which should be updated to represent the contents of the
     *               item at the given `position` in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Recipe recipe = meals.get(position);
        holder.titleText.setText(recipe.getTitle());
        holder.detailsText.setText(String.format("Used ingredients: %d\nMissing ingredients: %d",
            recipe.getUsedIngredientCount(),
            recipe.getMissedIngredientCount()));

        // Make the entire item clickable
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, RecipeDetailActivity.class);
            intent.putExtra("RECIPE_ID", recipe.getId());
            intent.putExtra("RECIPE_NAME", recipe.getTitle());
            intent.putExtra("USED_INGREDIENTS", recipe.getUsedIngredientCount());
            intent.putExtra("MISSED_INGREDIENTS", recipe.getMissedIngredientCount());
            intent.putExtra("OWNED_INGREDIENTS", new ArrayList<>(ownedIngredients));
            if (context instanceof MainActivity) {
                ((MainActivity) context).startActivityForResult(intent, MainActivity.RECIPE_REQUEST_CODE);
            } else {
                context.startActivity(intent);
            }
        });
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     * @return The total number of items in this adapter.
     */
    @Override
    public int getItemCount() {
        return meals.size();
    }

    /**
     * Provides a reference to the views for each data item (meal/recipe).
     * This is an inner static class that defines the layout of each item in the RecyclerView.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView titleText;
        TextView detailsText;

        /**
         * Constructs a new ViewHolder.
         * @param view The View for the individual list item.
         */
        ViewHolder(View view) {
            super(view);
            titleText = view.findViewById(R.id.recipeTitleText);
            detailsText = view.findViewById(R.id.recipeDetailsText);
        }
    }
} 