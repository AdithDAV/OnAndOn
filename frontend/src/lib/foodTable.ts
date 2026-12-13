// Nutrition per 100 g (USDA-style figures). kcalMax > kcalMin marks foods that vary a lot;
// the app always reports the higher number for those.
export interface FoodRef {
  name: string; aliases: string[]; kcalMin: number; kcalMax: number
  protein: number; carbs: number; fat: number; fiber: number; addedSugar: number; unitGrams: number | null
}

type Row = [string, string[], number, number, number, number, number, number, number, number | null]

// name, aliases, kcalMin, kcalMax, protein, carbs, fat, fiber, addedSugar, grams per piece
const ROWS: Row[] = [
  ["chicken breast", ["chicken", "grilled chicken"], 165, 165, 31, 0, 3.6, 0, 0, null],
  ["chicken thigh", ["thigh"], 209, 209, 26, 0, 10.9, 0, 0, null],
  ["egg", ["eggs", "boiled egg", "whole egg"], 143, 143, 12.6, 0.7, 9.5, 0, 0, 50],
  ["egg white", ["egg whites"], 52, 52, 10.9, 0.7, 0.2, 0, 0, 33],
  ["salmon", ["salmon fillet"], 206, 206, 22.1, 0, 12.4, 0, 0, null],
  ["tuna", ["canned tuna", "tuna in water"], 116, 116, 25.5, 0, 0.8, 0, 0, null],
  ["shrimp", ["prawns", "prawn"], 99, 99, 24, 0.2, 0.3, 0, 0, null],
  ["ground beef", ["beef mince", "minced beef", "beef"], 250, 250, 26, 0, 15, 0, 0, null],
  ["steak", ["sirloin"], 206, 206, 29, 0, 9, 0, 0, null],
  ["turkey breast", ["turkey"], 135, 135, 30, 0, 1, 0, 0, null],
  ["tofu", ["firm tofu"], 144, 144, 17.3, 2.8, 8.7, 2.3, 0, null],
  ["paneer", [], 265, 265, 18.3, 1.2, 20.8, 0, 0, null],
  ["greek yogurt", ["greek yoghurt", "nonfat greek yogurt"], 59, 59, 10.2, 3.6, 0.4, 0, 0, null],
  ["yogurt", ["curd", "dahi", "yoghurt"], 61, 61, 3.5, 4.7, 3.3, 0, 0, null],
  ["whole milk", ["milk"], 61, 61, 3.2, 4.8, 3.3, 0, 0, null],
  ["cheddar cheese", ["cheese", "cheddar"], 403, 403, 25, 1.3, 33, 0, 0, null],
  ["cottage cheese", [], 98, 98, 11.1, 3.4, 4.3, 0, 0, null],
  ["whey protein", ["whey", "protein powder", "scoop whey"], 400, 400, 80, 8, 6, 0, 2, 30],
  ["white rice", ["rice", "cooked rice", "basmati rice"], 130, 130, 2.7, 28.2, 0.3, 0.4, 0, null],
  ["brown rice", [], 123, 123, 2.7, 25.6, 1, 1.6, 0, null],
  ["oats", ["rolled oats", "oatmeal"], 389, 389, 16.9, 66.3, 6.9, 10.6, 0, null],
  ["pasta", ["spaghetti", "cooked pasta"], 158, 158, 5.8, 30.9, 0.9, 1.8, 0, null],
  ["whole wheat bread", ["bread", "toast", "wheat bread"], 252, 252, 12.4, 42.7, 3.5, 6, 5, 32],
  ["chapati", ["roti", "chapatti"], 297, 297, 9.8, 46.4, 9.2, 4.9, 0, 40],
  ["potato", ["potatoes", "boiled potato"], 87, 87, 1.9, 20.1, 0.1, 1.8, 0, null],
  ["sweet potato", ["sweet potatoes"], 90, 90, 2, 20.7, 0.2, 3.3, 0, null],
  ["quinoa", [], 120, 120, 4.4, 21.3, 1.9, 2.8, 0, null],
  ["lentils", ["dal", "daal", "cooked lentils"], 116, 116, 9, 20.1, 0.4, 7.9, 0, null],
  ["black beans", ["beans"], 132, 132, 8.9, 23.7, 0.5, 8.7, 0, null],
  ["chickpeas", ["chana", "garbanzo"], 164, 164, 8.9, 27.4, 2.6, 7.6, 0, null],
  ["broccoli", [], 34, 34, 2.8, 6.6, 0.4, 2.6, 0, null],
  ["spinach", [], 23, 23, 2.9, 3.6, 0.4, 2.2, 0, null],
  ["mixed salad", ["salad", "lettuce", "greens"], 17, 17, 1.2, 3.3, 0.2, 2.1, 0, null],
  ["carrot", ["carrots"], 41, 41, 0.9, 9.6, 0.2, 2.8, 0, 61],
  ["tomato", ["tomatoes"], 18, 18, 0.9, 3.9, 0.2, 1.2, 0, 123],
  ["cucumber", [], 15, 15, 0.7, 3.6, 0.1, 0.5, 0, null],
  ["onion", ["onions"], 40, 40, 1.1, 9.3, 0.1, 1.7, 0, 110],
  ["banana", ["bananas"], 89, 89, 1.1, 22.8, 0.3, 2.6, 0, 118],
  ["apple", ["apples"], 52, 52, 0.3, 13.8, 0.2, 2.4, 0, 182],
  ["orange", ["oranges"], 47, 47, 0.9, 11.8, 0.1, 2.4, 0, 131],
  ["berries", ["blueberries", "strawberries", "mixed berries"], 57, 57, 0.7, 14.5, 0.3, 2.4, 0, null],
  ["avocado", [], 160, 160, 2, 8.5, 14.7, 6.7, 0, 150],
  ["almonds", ["almond"], 579, 579, 21.2, 21.6, 49.9, 12.5, 0, null],
  ["peanut butter", ["pb"], 588, 588, 25, 20, 50, 6, 5, null],
  ["olive oil", ["oil", "cooking oil"], 884, 884, 0, 0, 100, 0, 0, null],
  ["butter", ["ghee"], 717, 717, 0.9, 0.1, 81, 0, 0, null],
  ["honey", [], 304, 304, 0.3, 82.4, 0, 0.2, 82, null],
  ["sugar", ["white sugar"], 387, 387, 0, 100, 0, 0, 100, null],
  ["orange juice", ["juice"], 45, 45, 0.7, 10.4, 0.2, 0.2, 0, null],
  ["cola", ["coke", "soda", "soft drink"], 42, 42, 0, 10.6, 0, 0, 10.6, null],
  ["dark chocolate", ["chocolate"], 546, 546, 4.9, 61, 31, 7, 48, null],
  ["protein bar", [], 350, 400, 30, 40, 12, 5, 8, 60],
  ["pizza", ["pizza slice"], 250, 300, 11, 30, 10, 2, 3, 107],
  ["burger", ["hamburger", "cheeseburger"], 250, 300, 13, 24, 12, 1.5, 4, 220],
  ["french fries", ["fries", "chips"], 312, 360, 3.4, 41, 15, 3.8, 0, null],
  ["fried rice", [], 160, 200, 4.5, 25, 5, 1, 1, null],
  ["biryani", ["chicken biryani"], 150, 220, 7, 20, 5, 1, 0, null],
  ["curry", ["chicken curry", "veg curry"], 120, 200, 8, 6, 7, 1.5, 1, null],
  ["ice cream", [], 207, 250, 3.5, 23.6, 11, 0.7, 21, null],
  ["granola", [], 471, 500, 10, 64, 20, 7, 20, null],
]

export const FOODS: FoodRef[] = ROWS.map(([name, aliases, kcalMin, kcalMax, protein, carbs, fat, fiber, addedSugar, unitGrams]) =>
  ({ name, aliases, kcalMin, kcalMax, protein, carbs, fat, fiber, addedSugar, unitGrams }))
