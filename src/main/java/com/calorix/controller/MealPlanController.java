
package com.calorix.controller;

import com.calorix.dto.MealPlanRequest;
import com.calorix.dto.FoodReplacementRequest;
import com.calorix.service.AIService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/meal-plan")
@CrossOrigin
public class MealPlanController {

    private final AIService aiService;

    public MealPlanController(AIService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/generate")
    public ResponseEntity<String> generateMealPlan(
            @RequestBody MealPlanRequest request) {

        try {
            int mealCount = request.getMealCount();

            if (mealCount < 1 || mealCount > 6) {
                return ResponseEntity.badRequest()
                        .body("Meal count must be between 1 and 6.");
            }

            String mealDistribution =
                    calculateMealDistribution(
                            request.getCalories(), mealCount
                    );

            String prompt = """
                    Create a personalized daily meal plan.

                    DAILY NUTRITION TARGETS:
                    Calories: %s kcal
                    Protein: %s grams
                    Carbohydrates: %s grams
                    Fat: %s grams

                    FOOD PREFERENCES:
                    Food Type: %s
                    Meals Per Day: %s
                    Allergies: %s
                    Disliked Foods: %s
                    Cuisine: %s

                    CALORIE DISTRIBUTION:
                    %s

                    REQUIREMENTS:
                    1. Create exactly the requested number of meals.
                    2. Respect all allergies strictly.
                    3. Never include foods listed in Disliked Foods.
                    4. Respect the selected food type and cuisine.
                    5. Do not assume every user has the same food dislikes.
                    6. Include ingredient quantities in grams or ml.
                    7. Include estimated nutrition for every ingredient.
                    8. Meal nutrition must equal ingredient totals.
                    9. Daily totals must equal all meal totals.
                    10. Use realistic food portions.
                    11. Nutrition values are estimates.

                    Return ONLY valid JSON without Markdown.

                    Use this structure:
                    {
                      "meals": [
                        {
                          "mealNumber": 1,
                          "mealName": "Breakfast",
                          "ingredients": [
                            {
                              "name": "Rolled oats",
                              "quantity": "100 g",
                              "estimatedCalories": 389,
                              "protein": 17,
                              "carbs": 66,
                              "fat": 7
                            }
                          ],
                          "instructions": "Preparation instructions",
                          "nutrition": {
                            "calories": 389,
                            "protein": 17,
                            "carbs": 66,
                            "fat": 7
                          }
                        }
                      ],
                      "dailyTotals": {
                        "calories": 2000,
                        "protein": 120,
                        "carbs": 250,
                        "fat": 65
                      },
                      "disclaimer": "Nutrition values are estimates."
                    }
                    """.formatted(
                    request.getCalories(),
                    request.getProtein(),
                    request.getCarbs(),
                    request.getFat(),
                    request.getFoodType(),
                    mealCount,
                    request.getAllergies(),
                    request.getDislikes(),
                    request.getCuisine(),
                    mealDistribution
            );

            String result = aiService.generateMealPlan(prompt);

            if (result == null || result.isBlank()) {
                throw new IllegalStateException("Empty AI response");
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("CaloriX AI is temporarily unavailable. Please try again later.");
        }
    }

    @PostMapping("/replace")
    public ResponseEntity<String> replaceFood(
            @RequestBody FoodReplacementRequest request) {

        try {
            if (request.getFoodName() == null
                    || request.getFoodName().isBlank()) {
                return ResponseEntity.badRequest()
                        .body("Food name is required.");
            }

            if (request.getEstimatedCalories() < 0
                    || request.getProtein() < 0
                    || request.getCarbs() < 0
                    || request.getFat() < 0) {
                return ResponseEntity.badRequest()
                        .body("Nutrition values cannot be negative.");
            }

            String prompt = """
                    You are the food replacement assistant for CaloriX.

                    ORIGINAL FOOD:
                    Name: %s
                    Quantity: %s
                    Calories: %.1f kcal
                    Protein: %.1f g
                    Carbohydrates: %.1f g
                    Fat: %.1f g

                    USER PREFERENCES:
                    Food type: %s
                    Allergies: %s
                    Disliked foods: %s
                    Cuisine: %s

                    TASK:
                    Suggest exactly 3 alternative foods that can replace
                    the original food in the same meal.

                    REQUIREMENTS:
                    1. Respect the selected food type.
                    2. Strictly avoid all listed allergens.
                    3. Never suggest a disliked food.
                    4. Suggest realistic, commonly available foods.
                    5. Keep calories reasonably close to the original.
                    6. Include a realistic replacement quantity.
                    7. Include estimated calories, protein, carbs and fat.
                    8. Do not suggest the original food again.
                    9. Do not assume food restrictions not provided.
                    10. Nutrition values must be estimates.

                    Return ONLY valid JSON. No Markdown or explanations.

                    Required JSON structure:
                    {
                      "replacements": [
                        {
                          "name": "Alternative food",
                          "quantity": "100 g",
                          "estimatedCalories": 150,
                          "protein": 10,
                          "carbs": 20,
                          "fat": 5
                        }
                      ]
                    }
                    """.formatted(
                    request.getFoodName(),
                    request.getQuantity(),
                    request.getEstimatedCalories(),
                    request.getProtein(),
                    request.getCarbs(),
                    request.getFat(),
                    request.getFoodType(),
                    request.getAllergies(),
                    request.getDislikes(),
                    request.getCuisine()
            );

            String result = aiService.generateMealPlan(prompt);

            if (result == null || result.isBlank()) {
                throw new IllegalStateException(
                        "Gemini returned empty replacement suggestions."
                );
            }

            return ResponseEntity.ok(result);

        } catch (Exception e) {
            e.printStackTrace();

            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Food replacement is temporarily unavailable. Please try again.");
        }
    }

    private String calculateMealDistribution(
            double totalCalories, int mealCount) {

        double[] percentages;

        switch (mealCount) {
            case 3:
                percentages = new double[]{25, 40, 35};
                break;
            case 4:
                percentages = new double[]{25, 35, 15, 25};
                break;
            case 5:
                percentages = new double[]{20, 30, 10, 25, 15};
                break;
            case 6:
                percentages = new double[]{20, 25, 10, 20, 10, 15};
                break;
            default:
                percentages = new double[mealCount];
                for (int i = 0; i < mealCount; i++) {
                    percentages[i] = 100.0 / mealCount;
                }
        }

        String[] mealNames = {
                "Breakfast",
                "Lunch",
                "Evening Snack",
                "Dinner",
                "Additional Meal 5",
                "Additional Meal 6"
        };

        StringBuilder distribution = new StringBuilder();

        for (int i = 0; i < mealCount; i++) {
            double mealCalories =
                    totalCalories * percentages[i] / 100.0;

            distribution.append(
                    String.format(
                            Locale.US,
                            "%s: %.0f%% = %.0f kcal%n",
                            mealNames[i],
                            percentages[i],
                            mealCalories
                    )
            );
        }

        return distribution.toString();
    }
}
