package bg.sofia.uni.fmi.mjt.food;

import java.util.List;

public record Food(String description, int fdcId, String gtinUpc, String ingredients, List<Nutrient> foodNutrients) {
}
