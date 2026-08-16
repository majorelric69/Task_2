import org.example.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

public class GetOrdersTests extends BaseTest {

    private String accessToken;
    private User createdUser;

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Проверка успешного получения списка заказов для авторизованного пользователя")
    public void getOrdersWithAuthorizationTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        // Создаём заказ, чтобы было что получать
        Map<String, Object> orderBody = createOrderBody(VALID_INGREDIENT_1, VALID_INGREDIENT_2);
        createOrder(orderBody, accessToken);

        Response response = getOrders(accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue())
                .body("total", notNullValue())
                .body("totalToday", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов без авторизации")
    @Description("Проверка ошибки при попытке получить заказы без токена авторизации")
    public void getOrdersWithoutAuthorizationTest() {
        Response response = getOrders(null);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}