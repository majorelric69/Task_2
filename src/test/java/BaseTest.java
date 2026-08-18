import org.example.User;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class BaseTest {

    protected static final String BASE_URI = "https://stellarburgers.education-services.ru";

    protected String validBunId;
    protected String validIngredientId;
    protected static final String INVALID_INGREDIENT = "invalid_hash_12345";

    @Before
    public void setUp() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.filters(new AllureRestAssured());
        loadIngredients();
    }
    @Step("Загрузка ингредиентов через API")
    protected void loadIngredients() {
        Response response = getIngredients();
        response.then().statusCode(200);

        List<Map<String, Object>> ingredients = response.path("data");
        for (Map<String, Object> ingredient : ingredients) {
            String type = (String) ingredient.get("type");
            String id = (String) ingredient.get("_id");

            if ("bun".equals(type) && validBunId == null) {
                validBunId = id;
            } else if (!"bun".equals(type) && validIngredientId == null) {
                validIngredientId = id;
            }

            if (validBunId != null && validIngredientId != null) {
                break;
            }
        }

        if (validBunId == null || validIngredientId == null) {
            throw new RuntimeException("Не удалось загрузить необходимые ингредиенты");
        }
    }

    @Step("Генерация уникального пользователя")
    protected User generateUniqueUser() {
        long timestamp = System.currentTimeMillis();
        return new User(
                "testuser_" + timestamp + "@test.com",
                "password123",
                "TestUser_" + timestamp
        );
    }

    @Step("Регистрация пользователя: {user.email}")
    protected Response registerUser(User user) {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(user)
                .log().all()
                .post("/api/auth/register")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Авторизация пользователя: {user.email}")
    protected Response loginUser(User user) {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .body(user)
                .log().all()
                .post("/api/auth/login")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Обновление данных пользователя")
    protected Response updateUser(User user, String token) {
        var request = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(user)
                .log().all();

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .patch("/api/auth/user")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Удаление пользователя")
    protected Response deleteUser(String token) {
        var request = RestAssured.given()
                .log().all();

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .delete("/api/auth/user")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Создание тела заказа с ингредиентами: {ingredientIds}")
    protected Map<String, Object> createOrderBody(String... ingredientIds) {
        Map<String, Object> orderBody = new HashMap<>();
        orderBody.put("ingredients", Arrays.asList(ingredientIds));
        return orderBody;
    }

    @Step("Создание заказа")
    protected Response createOrder(Map<String, Object> orderBody, String token) {
        var request = RestAssured.given()
                .header("Content-Type", "application/json")
                .body(orderBody)
                .log().all();

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .post("/api/orders")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Получение заказов пользователя")
    protected Response getOrders(String token) {
        var request = RestAssured.given()
                .log().all();

        if (token != null && !token.isEmpty()) {
            request.header("Authorization", token);
        }

        return request
                .get("/api/orders")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Получение всех заказов")
    protected Response getAllOrders() {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .log().all()
                .get("/api/orders/all")
                .then()
                .log().all()
                .extract()
                .response();
    }

    @Step("Получение списка ингредиентов")
    protected Response getIngredients() {
        return RestAssured.given()
                .header("Content-Type", "application/json")
                .log().all()
                .get("/api/ingredients")
                .then()
                .log().all()
                .extract()
                .response();
    }
}