package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.IngredientsAdapter;
import com.example.myapplication.adapter.MealsAdapter;
import com.example.myapplication.dataModel.UserIngredient;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Calendar;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.Recipe;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.io.IOException;
import android.app.AlertDialog;
import java.util.HashSet;
import java.util.Set;

/**
 * The main activity of the application, responsible for displaying user ingredients,
 * allowing users to add/remove ingredients, and searching for recipes based on available ingredients.
 */
public class MainActivity extends AppCompatActivity {
    private static final String TAG = "FridgeNinja";
    public static final int RECIPE_REQUEST_CODE = 1;
    private List<UserIngredient> ingredients = new ArrayList<>();
    private List<Recipe> recommendedMeals = new ArrayList<>();
    private MealsAdapter mealsAdapter;
    private IngredientsAdapter ingredientsAdapter;
    private TextView greetingText;

    /**
     * Called when the activity is first created. This is where you should do all of your
     * normal static set up: create views, bind data to lists, etc.
     * @param savedInstanceState If the activity is being re-initialized after
     *     previously being shut down then this Bundle contains the data it most recently
     *     supplied in {@link #onSaveInstanceState}.  <b><i>Note: Otherwise it is null.</i></b>
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize views
        RecyclerView mealsRecyclerView = findViewById(R.id.mealsRecyclerView);
        RecyclerView ingredientsRecyclerView = findViewById(R.id.ingredientsRecyclerView);
        Button shuffleButton = findViewById(R.id.shuffleButton);
        Button addIngredientButton = findViewById(R.id.addIngredientButton);
        Button removeIngredientButton = findViewById(R.id.removeIngredientButton);
        greetingText = findViewById(R.id.greetingText);

        // Set up adapters
        mealsAdapter = new MealsAdapter(this, recommendedMeals, ingredients);
        ingredientsAdapter = new IngredientsAdapter(ingredients);

        // Set up RecyclerViews
        mealsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        mealsRecyclerView.setAdapter(mealsAdapter);
        ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        ingredientsRecyclerView.setAdapter(ingredientsAdapter);

        // Update greeting based on time
        updateGreeting();

        // Set up button click listeners
        shuffleButton.setOnClickListener(v -> searchRecipes());
        addIngredientButton.setOnClickListener(v -> showAddIngredientDialog());
        removeIngredientButton.setOnClickListener(v -> showRemoveIngredientDialog());
    }

    /**
     * Displays a short or long toast message.
     * @param message The message to display.
     * @param duration The duration of the toast (e.g., Toast.LENGTH_SHORT or Toast.LENGTH_LONG).
     */
    private void showToast(String message, int duration) {
        Log.d(TAG, "Toast: " + message);
        Toast.makeText(this, message, duration).show();
    }

    /**
     * Displays an error toast message.
     * @param message The error message to display.
     * @param duration The duration of the toast (e.g., Toast.LENGTH_SHORT or Toast.LENGTH_LONG).
     */
    private void showErrorToast(String message, int duration) {
        Log.e(TAG, "Error Toast: " + message);
        Toast.makeText(this, message, duration).show();
    }

    /**
     * Shows a dialog for adding a new ingredient to the user's list.
     * The user can input the ingredient name, and it will be added to the RecyclerView.
     */
    private void showAddIngredientDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_ingredient, null);
        TextInputEditText ingredientNameInput = dialogView.findViewById(R.id.ingredientNameInput);

        builder.setView(dialogView)
                .setTitle("Add Ingredient")
                .setPositiveButton("Add", (dialog, which) -> {
                    String name = ingredientNameInput.getText().toString().trim();
                    if (!name.isEmpty()) {
                        ingredients.add(new UserIngredient(name));
                        ingredientsAdapter.notifyDataSetChanged();
                    }
                })
                .setNegativeButton("Cancel", null);

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    /**
     * Shows a dialog for removing an existing ingredient from the user's list.
     * The user can select an ingredient from the list to remove it.
     */
    private void showRemoveIngredientDialog() {
        if (ingredients.isEmpty()) {
            showToast("No ingredients to remove", Toast.LENGTH_SHORT);
            return;
        }

        // Create an array of ingredient strings for the dialog
        String[] ingredientItems = ingredients.stream()
            .map(UserIngredient::getName)
            .toArray(String[]::new);

        new MaterialAlertDialogBuilder(this)
            .setTitle("Select Ingredient to Remove")
            .setItems(ingredientItems, (dialog, which) -> {
                UserIngredient selectedIngredient = ingredients.get(which);
                ingredients.remove(which);
                ingredientsAdapter.notifyItemRemoved(which);
                showToast("Removed " + selectedIngredient.getName(), Toast.LENGTH_SHORT);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    /**
     * Updates the greeting text displayed in the UI based on the current time of day.
     * Displays "Good Morning", "Good Afternoon", or "Good Evening".
     */
    private void updateGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        
        String greeting;
        if (hour >= 5 && hour < 12) {
            greeting = "Good Morning";
        } else if (hour >= 12 && hour < 18) {
            greeting = "Good Afternoon";
        } else {
            greeting = "Good Evening";
        }
        
        greetingText.setText(greeting);
    }

    /**
     * Initiates a search for recipes based on the currently available user ingredients.
     * It formats the ingredient list, calls the Spoonacular API, and updates the recommended meals RecyclerView.
     * Handles API responses, including success, errors, and no new recipes found.
     */
    private void searchRecipes() {
        if (ingredients.isEmpty()) {
            showToast("Please add some ingredients first", Toast.LENGTH_SHORT);
            return;
        }

        try {
            // Format ingredients list to just use ingredient names
            String ingredientList = ingredients.stream()
                .map(ingredient -> ingredient.getName().trim().toLowerCase())
                .collect(Collectors.joining(", "));

            if (ingredientList.isEmpty()) {
                showToast("No valid ingredients found", Toast.LENGTH_SHORT);
                return;
            }

            // Show loading state
            showToast("Searching for new recipes...", Toast.LENGTH_SHORT);
            Log.d(TAG, "Searching with ingredients: " + ingredientList);

            // Replace spaces with + for URL encoding
            String encodedIngredients = ingredientList.replace(" ", "+");

            // Store current recipe IDs to avoid duplicates
            Set<Integer> currentRecipeIds = new HashSet<>();
            for (Recipe recipe : recommendedMeals) {
                currentRecipeIds.add(recipe.getId());
            }

            ApiClient.getInstance().findRecipesByIngredients(
                    BuildConfig.SPOONACULAR_API_KEY,
                encodedIngredients,
                8,  // Increased number of recipes to return to have more options
                1,   // maximize used ingredients
                true // ignore pantry ingredients
            ).enqueue(new Callback<List<Recipe>>() {
                @Override
                public void onResponse(Call<List<Recipe>> call, Response<List<Recipe>> response) {
                    Log.d(TAG, "API Response received. Success: " + response.isSuccessful());
                    if (response.isSuccessful() && response.body() != null) {
                        List<Recipe> newRecipes = response.body();
                        if (newRecipes.isEmpty()) {
                            showToast("No new recipes found for these ingredients", Toast.LENGTH_SHORT);
                        } else {
                            // Filter out recipes that are already in the list
                            List<Recipe> uniqueNewRecipes = newRecipes.stream()
                                .filter(recipe -> !currentRecipeIds.contains(recipe.getId()))
                                .collect(Collectors.toList());

                            if (uniqueNewRecipes.isEmpty()) {
                                showToast("No new recipes found. Try different ingredients.", Toast.LENGTH_SHORT);
                            } else {
                                // Clear existing recipes and add new ones
                                recommendedMeals.clear();
                                recommendedMeals.addAll(uniqueNewRecipes);
                                mealsAdapter.notifyDataSetChanged();
                                showToast("Found " + uniqueNewRecipes.size() + " new recipes", Toast.LENGTH_SHORT);
                            }
                        }
                    } else {
                        String errorMsg = "Error: ";
                        if (response.errorBody() != null) {
                            try {
                                errorMsg += response.errorBody().string();
                            } catch (IOException e) {
                                errorMsg += "Unknown error occurred";
                                Log.e(TAG, "Error reading error body", e);
                            }
                        } else {
                            errorMsg += "No response from server";
                        }
                        showErrorToast(errorMsg, Toast.LENGTH_LONG);
                    }
                }

                @Override
                public void onFailure(Call<List<Recipe>> call, Throwable t) {
                    String errorMessage = "Network error: " + t.getMessage();
                    Log.e(TAG, "API call failed", t);
                    showErrorToast(errorMessage, Toast.LENGTH_LONG);
                }
            });
        } catch (Exception e) {
            String errorMessage = "Error preparing request: " + e.getMessage();
            Log.e(TAG, "Error preparing API request", e);
            showErrorToast(errorMessage, Toast.LENGTH_LONG);
        }
    }
}

