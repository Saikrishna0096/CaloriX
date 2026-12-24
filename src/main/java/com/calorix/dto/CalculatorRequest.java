
package com.calorix.dto;

import jakarta.validation.constraints.*;

public class CalculatorRequest {

    @Min(18)
    @Max(65)
    private int age;

    @NotBlank
    @Pattern(regexp = "(?i)male|female")
    private String gender;

    @DecimalMin("120.0")
    @DecimalMax("230.0")
    private double height;

    @DecimalMin("30.0")
    @DecimalMax("300.0")
    private double weight;

    @DecimalMin("1.2")
    @DecimalMax("1.9")
    private double activityLevel;

    @NotBlank
    @Pattern(regexp = "(?i)weight loss|muscle gain|maintenance|body recomposition")
    private String goal;

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public double getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(double activityLevel) {
        this.activityLevel = activityLevel;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }
}
