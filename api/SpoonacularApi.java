package com.example.myapplication.api;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import java.util.List;

public interface SpoonacularApi {
    @GET("recipes/findByIngredients")
    Call<List<Recipe>> findRecipesByIngredients(
        @Query("apiKey") String apiKey,
        @Query("ingredients") String ingredients,
        @Query("number") int number,
        @Query("ranking") int ranking,
        @Query("ignorePantry") boolean ignorePantry
    );

    @GET("recipes/{id}/information")
    Call<RecipeDetail> getRecipeInformation(
        @Path("id") int recipeId,
        @Query("apiKey") String apiKey
    );
} 