
package com.calorix.calculator;

import org.springframework.stereotype.Component;

@Component
public class NutritionCalculator {

    // 1. Calculate BMI
    public double calculateBMI(double height, double weight) {

        if (height < 120 || height > 230) {
            throw new IllegalArgumentException(
                    "Height must be between 120 and 230 cm."
            );
        }

        if (weight < 30 || weight > 300) {
            throw new IllegalArgumentException(
                    "Weight must be between 30 and 300 kg."
            );
        }

        double heightInMeters = height / 100.0;

        return weight / (heightInMeters * heightInMeters);
    }

    // 2. Calculate BMR using Mifflin-St Jeor equation
    public double calculateBMR(
            int age,
            String gender,
            double height,
            double weight
    ) {

        if (age < 18 || age > 65) {
            throw new IllegalArgumentException(
                    "Age must be between 18 and 65."
            );
        }

        if (height < 120 || height > 230 ||
                weight < 30 || weight > 300) {
            throw new IllegalArgumentException(
                    "Invalid height or weight."
            );
        }

        if (gender == null) {
            throw new IllegalArgumentException(
                    "Gender is required."
            );
        }

        if (gender.equalsIgnoreCase("male")) {
            return (10 * weight) + (6.25 * height)
                    - (5 * age) + 5;
        }

        if (gender.equalsIgnoreCase("female")) {
            return (10 * weight) + (6.25 * height)
                    - (5 * age) - 161;
        }

        throw new IllegalArgumentException(
                "Gender must be male or female."
        );
    }

    // 3. Calculate TDEE
    public double calculateTDEE(
            double bmr,
            double activityLevel
    ) {

        if (bmr <= 0 || !Double.isFinite(bmr)) {
            throw new IllegalArgumentException(
                    "Invalid BMR value."
            );
        }

        if (activityLevel < 1.2 || activityLevel > 1.9) {
            throw new IllegalArgumentException(
                    "Invalid activity level."
            );
        }

        return bmr * activityLevel;
    }

    // 4. Calculate target calories
    public double calculateTargetCalories(
            double tdee,
            String goal
    ) {

        if (tdee <= 0 || !Double.isFinite(tdee)) {
            throw new IllegalArgumentException(
                    "Invalid TDEE value."
            );
        }

        if (goal == null) {
            throw new IllegalArgumentException(
                    "Goal is required."
            );
        }

        switch (goal.toLowerCase()) {

            case "weight loss":
                return tdee - 300;

            case "muscle gain":
                return tdee + 250;

            case "maintenance":
            case "body recomposition":
                return tdee;

            default:
                throw new IllegalArgumentException(
                        "Invalid fitness goal."
                );
        }
    }

    // 5. Calculate protein
    public double calculateProtein(
            double weight,
            String goal
    ) {

        if (weight < 30 || weight > 300) {
            throw new IllegalArgumentException(
                    "Invalid weight."
            );
        }

        if (goal == null) {
            throw new IllegalArgumentException(
                    "Goal is required."
            );
        }

        if (goal.equalsIgnoreCase("body recomposition")) {
            return weight * 2.0;
        }

        return weight * 1.6;
    }

    // 6. Calculate fat
    public double calculateFat(
            double targetCalories,
            String goal
    ) {

        if (targetCalories <= 0 ||
                !Double.isFinite(targetCalories)) {
            throw new IllegalArgumentException(
                    "Invalid target calories."
            );
        }

        if (goal == null) {
            throw new IllegalArgumentException(
                    "Goal is required."
            );
        }

        double fatPercentage;

        if (goal.equalsIgnoreCase("weight loss")) {
            fatPercentage = 0.30;
        } else if (goal.equalsIgnoreCase("muscle gain")
                || goal.equalsIgnoreCase("maintenance")) {
            fatPercentage = 0.25;
        } else if (goal.equalsIgnoreCase("body recomposition")) {
            fatPercentage = 0.22;
        } else {
            throw new IllegalArgumentException(
                    "Invalid fitness goal."
            );
        }

        return (targetCalories * fatPercentage) / 9.0;
    }

    // 7. Calculate carbohydrates
    public double calculateCarbs(
            double targetCalories,
            double protein,
            double fat
    ) {

        if (targetCalories <= 0 ||
                protein < 0 || fat < 0 ||
                !Double.isFinite(targetCalories) ||
                !Double.isFinite(protein) ||
                !Double.isFinite(fat)) {
            throw new IllegalArgumentException(
                    "Invalid nutrition values."
            );
        }

        double proteinCalories = protein * 4;
        double fatCalories = fat * 9;

        double remainingCalories =
                targetCalories - proteinCalories - fatCalories;

        if (remainingCalories < 0) {
            throw new IllegalArgumentException(
                    "Protein and fat targets exceed available calories."
            );
        }

        return remainingCalories / 4.0;
    }
}
