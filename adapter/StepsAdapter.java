package com.example.myapplication.adapter;

import android.text.SpannableStringBuilder;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.api.RecipeDetail.ExtendedIngredient;
import com.example.myapplication.dataModel.UserIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter for displaying a list of recipe steps in a RecyclerView.
 * It formats each step, extracting the step number and highlighting ingredients if present.
 */
public class StepsAdapter extends RecyclerView.Adapter<StepsAdapter.StepViewHolder> {
    private final List<String> steps;



    /**
     * Constructs a new StepsAdapter.
     * @param steps The list of recipe step strings to be displayed.
     */
    public StepsAdapter(List<String> steps) {
        this.steps = steps;

    }

    /**
     * Provides a reference to the views for each data item (step).
     * This is an inner static class that defines the layout of each step item in the RecyclerView.
     */
    public static class StepViewHolder extends RecyclerView.ViewHolder {
        public final TextView stepNumberText;
        public final TextView stepDescriptionText;

        /**
         * Constructs a new StepViewHolder.
         * @param view The View for the individual step item.
         */
        public StepViewHolder(View view) {
            super(view);
            stepNumberText = view.findViewById(R.id.stepNumberText);
            stepDescriptionText = view.findViewById(R.id.stepDescriptionText);
        }
    }

    /**
     * Called when RecyclerView needs a new {@link ViewHolder} of the given type to represent
     * an item.
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     * @return A new StepViewHolder that holds a View of the given view type.
     */
    @NonNull
    @Override
    public StepViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe_step, parent, false);
        return new StepViewHolder(view);
    }

    /**
     * Called by RecyclerView to display the data at the specified position.
     * This method updates the contents of the {@link ViewHolder#itemView} to reflect the item at the given
     * position.
     * It extracts the step number and description, and sets the text for the corresponding TextViews.
     * @param holder The StepViewHolder which should be updated to represent the contents of the
     *               item at the given `position` in the data set.
     * @param position The position of the item within the adapter's data set.
     */
    @Override
    public void onBindViewHolder(@NonNull StepViewHolder holder, int position) {
        String stepText = steps.get(position);
        
        // Extract step number and description
        String[] parts = stepText.split("\\. ", 2);

        if (parts.length == 2) {
            // Set step number
            holder.stepNumberText.setText(parts[0]);
            
            // Format the step description
            String description = parts[1];
            SpannableStringBuilder spannableBuilder = new SpannableStringBuilder(description);
            
            holder.stepDescriptionText.setText(spannableBuilder);
        } else {
            // Fallback if the step text doesn't follow the expected format
            holder.stepNumberText.setText(String.valueOf(position + 1));
            holder.stepDescriptionText.setText(stepText);
        }
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     * @return The total number of items in this adapter.
     */
    @Override
    public int getItemCount() {
        return steps.size();
    }
} 