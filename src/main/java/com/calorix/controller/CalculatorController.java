
package com.calorix.controller;

import com.calorix.calculator.NutritionCalculator;
import com.calorix.dto.CalculatorRequest;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    private final NutritionCalculator calculator;

    // Constructor dependency injection
    public CalculatorController(NutritionCalculator calculator) {
        this.calculator = calculator;
    }

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculate(
            @Valid @RequestBody CalculatorRequest request) {

        try {

            double bmi = calculator.calculateBMI(
                    request.getHeight(),
                    request.getWeight()
            );

            double bmr = calculator.calculateBMR(
                    request.getAge(),
                    request.getGender(),
                    request.getHeight(),
                    request.getWeight()
            );

            double tdee = calculator.calculateTDEE(
                    bmr,
                    request.getActivityLevel()
            );

            double targetCalories = calculator.calculateTargetCalories(
                    tdee,
                    request.getGoal()
            );

            double protein = calculator.calculateProtein(
                    request.getWeight(),
                    request.getGoal()
            );

            double fat = calculator.calculateFat(
                    targetCalories,
                    request.getGoal()
            );

            double carbs = calculator.calculateCarbs(
                    targetCalories,
                    protein,
                    fat
            );

            Map<String, Object> result = Map.of(
                    "bmi", Math.round(bmi * 10.0) / 10.0,
                    "bmr", Math.round(bmr),
                    "tdee", Math.round(tdee),
                    "targetCalories", Math.round(targetCalories),
                    "protein", Math.round(protein),
                    "fat", Math.round(fat),
                    "carbs", Math.round(carbs)
            );

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(
                    Map.of("error", e.getMessage())
            );
        }
    }
}
