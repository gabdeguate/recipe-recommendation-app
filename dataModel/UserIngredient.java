package com.example.myapplication.dataModel;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Represents a user-defined ingredient with its name.
 * This class implements Parcelable to allow objects to be passed between Android components.
 */
public class UserIngredient implements Parcelable {
    private String name;

    /**
     * Constructs a new UserIngredient with the specified name.
     * @param name The name of the ingredient.
     */
    public UserIngredient(String name) {
        this.name = name;
    }

    /**
     * Private constructor for Parcelable implementation.
     * Reconstructs a UserIngredient from a Parcel.
     * @param in The Parcel to read the object data from.
     */
    protected UserIngredient(Parcel in) {
        name = in.readString();
    }

    /**
     * Required for Parcelable implementation. Used to generate instances of the Parcelable class from a Parcel.
     */
    public static final Creator<UserIngredient> CREATOR = new Creator<UserIngredient>() {
        /**
         * Creates a new instance of the Parcelable class, instantiating it from the given Parcel.
         * @param in The Parcel to read the object data from.
         * @return A new instance of the Parcelable class.
         */
        @Override
        public UserIngredient createFromParcel(Parcel in) {
            return new UserIngredient(in);
        }

        /**
         * Creates a new array of the Parcelable class.
         * @param size The size of the array to be created.
         * @return An array of the Parcelable class.
         */
        @Override
        public UserIngredient[] newArray(int size) {
            return new UserIngredient[size];
        }
    };

    /**
     * Returns the name of the ingredient.
     * @return The name of the ingredient.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the ingredient.
     * @param name The new name for the ingredient.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a string representation of the ingredient.
     * @return The name of the ingredient.
     */
    @Override
    public String toString() {
        return name ;
    }

    /**
     * Returns a bitmask indicating the set of special object types marshaled by this Parcelable object.
     * @return 0 in most cases.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * Flattens this object in to a Parcel.
     * @param dest The Parcel in which the object should be written.
     * @param flags Additional flags about how the object should be written.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(name);
    }
} 