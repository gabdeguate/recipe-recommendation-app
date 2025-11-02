package com.example.myapplication.api;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class RecipeDetail {
    @SerializedName("id")
    private int id;

    @SerializedName("title")
    private String title;

    @SerializedName("image")
    private String imageUrl;

    @SerializedName("sourceUrl")
    private String sourceUrl;

    @SerializedName("analyzedInstructions")
    private List<AnalyzedInstruction> analyzedInstructions;

    @SerializedName("extendedIngredients")
    private List<ExtendedIngredient> extendedIngredients;

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public List<AnalyzedInstruction> getAnalyzedInstructions() {
        return analyzedInstructions;
    }

    public List<ExtendedIngredient> getExtendedIngredients() {
        return extendedIngredients;
    }

    public static class AnalyzedInstruction {
        @SerializedName("steps")
        private List<Step> steps;

        public List<Step> getSteps() {
            return steps;
        }
    }

    public static class Step {
        @SerializedName("number")
        private int number;

        @SerializedName("step")
        private String step;

        public int getNumber() {
            return number;
        }

        public String getStep() {
            return step;
        }
    }

    public static class ExtendedIngredient {
        @SerializedName("id")
        private int id;

        @SerializedName("name")
        private String name;

        @SerializedName("amount")
        private double amount;

        @SerializedName("unit")
        private String unit;


        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public double getAmount() {
            return amount;
        }

        public String getUnit() {
            return unit;
        }


    }
} 