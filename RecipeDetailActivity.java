package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import com.example.myapplication.adapter.IngredientsRecipeAdapter;
import com.example.myapplication.adapter.StepsAdapter;
import com.example.myapplication.api.ApiClient;
import com.example.myapplication.api.RecipeDetail;
import com.example.myapplication.api.RecipeDetail.ExtendedIngredient;
import com.example.myapplication.api.RecipeDetail.Step;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import android.util.Log;
import android.content.Intent;
import android.widget.ImageButton;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;

/**
 * Activity for displaying detailed information about a selected recipe.
 * It fetches recipe details from an API, displays ingredients, and cooking steps.
 */
public class RecipeDetailActivity extends AppCompatActivity {
    private static final String TAG = "RecipeDetailActivity";
    private List<String> steps;
    private List<ExtendedIngredient> recipeIngredients;
    private StepsAdapter stepsAdapter;
    private IngredientsRecipeAdapter ingredientsRecipeAdapter;
    private int recipeId;
    private String recipeName;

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
        try {
            setContentView(R.layout.activity_recipe_detail);

            // Initialize lists
            steps = new ArrayList<>();
            recipeIngredients = new ArrayList<>();

            // Get recipe data from intent
            Intent intent = getIntent();
            if (intent == null) {
                showToast("Invalid recipe data", Toast.LENGTH_SHORT);
                finish();
                return;
            }

            recipeId = intent.getIntExtra("RECIPE_ID", -1);
            recipeName = intent.getStringExtra("RECIPE_NAME");

            if (recipeId == -1 || recipeName == null) {
                showToast("Invalid recipe data", Toast.LENGTH_SHORT);
                finish();
                return;
            }

            // Set up UI
            setupUI();
            setupRecyclerViews();

            // Fetch recipe details
            fetchRecipeDetails();
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            showToast("Error initializing recipe details", Toast.LENGTH_LONG);
            finish();
        }
    }

    /**
     * Sets up the user interface elements, including the toolbar and recipe title.
     */
    private void setupUI() {
        try {
            // Set up toolbar
            Toolbar toolbar = findViewById(R.id.toolbar);
            if (toolbar != null) {
                toolbar.setTitle(""); // Clear any default title
                
                // Set recipe title
                TextView recipeTitleText = findViewById(R.id.recipeTitleText);
                if (recipeTitleText != null) {
                    recipeTitleText.setText(recipeName != null ? recipeName : "Recipe");
                }

                // Set up back button
                ImageButton backButton = findViewById(R.id.backButton);
                if (backButton != null) {
                    backButton.setOnClickListener(v -> finish());
                }
            }

            // Set the recipe title in the content area as well, if it exists
            TextView recipeTitleTextContent = findViewById(R.id.recipeTitleTextContent);
            if (recipeTitleTextContent != null) {
                recipeTitleTextContent.setText(recipeName != null ? recipeName : "Recipe");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in setupUI", e);
            showToast("Error setting up UI", Toast.LENGTH_LONG);
        }
    }

    /**
     * Configures the RecyclerViews for displaying recipe steps and ingredients.
     */
    private void setupRecyclerViews() {
        try {
            // Set up steps RecyclerView
            RecyclerView stepsRecyclerView = findViewById(R.id.stepsRecyclerView);
            if (stepsRecyclerView != null) {
                stepsAdapter = new StepsAdapter(steps);
                stepsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                stepsRecyclerView.setAdapter(stepsAdapter);
            }

            // Set up ingredients RecyclerView
            RecyclerView ingredientsRecyclerView = findViewById(R.id.ingredientsRecyclerView);
            if (ingredientsRecyclerView != null) {
                ingredientsRecipeAdapter = new IngredientsRecipeAdapter(recipeIngredients);
                ingredientsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
                ingredientsRecyclerView.setAdapter(ingredientsRecipeAdapter);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in setupRecyclerViews", e);
            showToast("Error setting up recipe views", Toast.LENGTH_LONG);
        }
    }

    /**
     * Fetches the detailed recipe information from the Spoonacular API using the recipe ID.
     * Handles both successful responses and API call failures.
     */
    private void fetchRecipeDetails() {
        if (recipeId == -1) {
            showToast("Invalid recipe ID", Toast.LENGTH_SHORT);
            return;
        }

        try {
            ApiClient.getInstance().getRecipeInformation(
                recipeId,
                BuildConfig.SPOONACULAR_API_KEY
            ).enqueue(new Callback<RecipeDetail>() {
                @Override
                public void onResponse(Call<RecipeDetail> call, Response<RecipeDetail> response) {
                    try {
                        if (response.isSuccessful() && response.body() != null) {

                            RecipeDetail recipeDetail = response.body();
                            updateRecipeDetails(recipeDetail);
                        } else {
                            String errorMsg = "Error fetching recipe details: ";
                            if (response.errorBody() != null) {
                                try {
                                    errorMsg += response.errorBody().string();
                                } catch (Exception e) {
                                    errorMsg += "Unknown error occurred";
                                    Log.e(TAG, "Error reading error body", e);
                                }
                            } else {
                                errorMsg += "No response from server";
                            }
                            showToast(errorMsg, Toast.LENGTH_LONG);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error in onResponse", e);
                        showToast("Error processing recipe details", Toast.LENGTH_LONG);
                    }
                }

                @Override
                public void onFailure(Call<RecipeDetail> call, Throwable t) {
                    String errorMessage = "Network error: " + t.getMessage();
                    Log.e(TAG, "API call failed", t);
                    showToast(errorMessage, Toast.LENGTH_LONG);
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error in fetchRecipeDetails", e);
            showToast("Error fetching recipe details", Toast.LENGTH_LONG);
        }
    }

    /**
     * Updates the UI with the fetched recipe details, including steps, ingredients, and image.
     * @param recipeDetail The {@link RecipeDetail} object containing the recipe information.
     */
    private void updateRecipeDetails(RecipeDetail recipeDetail) {
        try {
            if (recipeDetail == null) {
                showToast("Invalid recipe data received", Toast.LENGTH_LONG);
                return;
            }

            // Update steps
            steps.clear();
            if (recipeDetail.getAnalyzedInstructions() != null && !recipeDetail.getAnalyzedInstructions().isEmpty()) {
                List<Step> rawRecipeSteps = recipeDetail.getAnalyzedInstructions().get(0).getSteps();
                if (rawRecipeSteps != null) {
                    for (Step step : rawRecipeSteps) {
                        if (step != null) {
                            // Normalize the step text and add each sentence as a separate step
                            steps.addAll(normalizeSteps(step.getNumber() + ". " + step.getStep()));
                        }
                    }
                }
            }
            if (stepsAdapter != null) {
                stepsAdapter.notifyDataSetChanged();
            }

            // Update ingredients for the new RecyclerView
            recipeIngredients.clear();
            if (recipeDetail.getExtendedIngredients() != null) {
                recipeIngredients.addAll(recipeDetail.getExtendedIngredients());
            }
            if (ingredientsRecipeAdapter != null) {
                ingredientsRecipeAdapter.notifyDataSetChanged();
            }

            // Update recipe image if available
            if (recipeDetail.getImageUrl() != null && !recipeDetail.getImageUrl().isEmpty()) {
                ImageView recipeImage = findViewById(R.id.recipeImage);
                if (recipeImage != null) {
                    try {
                        Glide.with(this)
                            .load(recipeDetail.getImageUrl())
                            .transition(DrawableTransitionOptions.withCrossFade())
                            .apply(new RequestOptions()
                                .placeholder(R.drawable.placeholder_image)
                                .error(R.drawable.error_image)
                                .centerCrop())
                            .into(recipeImage);
                    } catch (Exception e) {
                        Log.e(TAG, "Error loading recipe image", e);
                    }
                }
            }

            // Update source URL
            TextView recipeUrlText = findViewById(R.id.recipeURL);
            if (recipeUrlText != null) {
                String sourceUrl = recipeDetail.getSourceUrl();
                if (sourceUrl != null && !sourceUrl.isEmpty()) {
                    recipeUrlText.setText(sourceUrl);
                    recipeUrlText.setVisibility(View.VISIBLE);
                } else {
                    recipeUrlText.setVisibility(View.GONE);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in updateRecipeDetails", e);
            showToast("Error updating recipe details", Toast.LENGTH_LONG);
        }
    }

    /**
     * Displays a short or long toast message.
     * @param message The message to display.
     * @param duration The duration of the toast (e.g., Toast.LENGTH_SHORT or Toast.LENGTH_LONG).
     */
    private void showToast(String message, int duration) {
        try {
            Log.d(TAG, "Toast: " + message);
            Toast.makeText(this, message, duration).show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing toast", e);
        }
    }

    /**
     * Normalizes a given step text by splitting it into individual sentences.
     * This helps in displaying each sentence as a separate, more manageable step.
     * @param stepText The raw step text to normalize.
     * @return A list of strings, where each string represents a normalized sentence/step.
     */
    private List<String> normalizeSteps(String stepText) {
        List<String> normalizedSteps = new ArrayList<>();
        // Regex to split sentences, keeping the delimiter if it's .!? and followed by a space or end of string
        Pattern pattern = Pattern.compile("[A-Z][^.!?]*[.!?](?:\\s|$)");
        java.util.regex.Matcher matcher = pattern.matcher(stepText);

        while (matcher.find()) {
            String sentence = matcher.group().trim();
            if (!sentence.isEmpty()) {
                // Remove the step number (e.g., "1. ") if present, as the adapter will add it back
                if (sentence.matches("^\\d+\\. .*")) {
                    sentence = sentence.substring(sentence.indexOf(". ") + 2);
                }
                normalizedSteps.add(sentence);
            }
        }
        // Fallback if no sentences are found or pattern doesn't match, add the original step
        if (normalizedSteps.isEmpty()) {
            normalizedSteps.add(stepText);
        }
        return normalizedSteps;
    }
} 