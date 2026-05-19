package com.qa.api;

import com.qa.utils.ApiClient;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;
import org.testng.annotations.Test;

import java.util.Map;

/**
 * API test suite for the User resource.
 * Covers CRUD operations, pagination, schema validation, and error handling.
 */
@Feature("User API")
public class UserApiTest {

    @Test
    @Severity(SeverityLevel.BLOCKER)
    @Description("GET /users returns 200 with paginated user list")
    public void getUserList_returnsPagedResults() {
        Response response = ApiClient.get("/users", Map.of("page", 1));

        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).as("status code").isEqualTo(200);
        soft.assertThat(response.jsonPath().getInt("page")).as("page number").isEqualTo(1);
        soft.assertThat(response.jsonPath().getList("data")).as("user list").isNotEmpty();
        soft.assertThat(response.jsonPath().getInt("per_page")).as("per_page").isPositive();
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("GET /users/{id} returns correct user object")
    public void getUser_byId_returnsCorrectUser() {
        Response response = ApiClient.get("/users/2");

        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(200);
        soft.assertThat(response.jsonPath().getInt("data.id")).isEqualTo(2);
        soft.assertThat(response.jsonPath().getString("data.email")).isNotBlank();
        soft.assertThat(response.jsonPath().getString("data.first_name")).isNotBlank();
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("GET /users/{id} returns 404 for non-existent user")
    public void getUser_notFound_returns404() {
        Response response = ApiClient.get("/users/9999");
        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(404);
        soft.assertThat(response.body().asString()).contains("{}");
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("POST /users creates a new user and returns 201 with id and createdAt")
    public void createUser_returnsCreatedWithId() {
        Map<String, String> payload = Map.of("name", "Nabi Palack", "job", "Senior QA Engineer");
        Response response = ApiClient.post("/users", payload);

        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(201);
        soft.assertThat(response.jsonPath().getString("id")).isNotBlank();
        soft.assertThat(response.jsonPath().getString("createdAt")).isNotBlank();
        soft.assertThat(response.jsonPath().getString("name")).isEqualTo("Nabi Palack");
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Description("PUT /users/{id} fully updates a user and returns updated fields")
    public void updateUser_put_returnsUpdatedAt() {
        Map<String, String> payload = Map.of("name", "Nabi Updated", "job", "Staff QA Engineer");
        Response response = ApiClient.put("/users/2", payload);

        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(200);
        soft.assertThat(response.jsonPath().getString("updatedAt")).isNotBlank();
        soft.assertThat(response.jsonPath().getString("name")).isEqualTo("Nabi Updated");
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("PATCH /users/{id} partially updates a user")
    public void updateUser_patch_updatesPartialFields() {
        Map<String, String> payload = Map.of("job", "Principal QA Architect");
        Response response = ApiClient.patch("/users/2", payload);

        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(200);
        soft.assertThat(response.jsonPath().getString("job")).isEqualTo("Principal QA Architect");
        soft.assertAll();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Description("DELETE /users/{id} returns 204 No Content")
    public void deleteUser_returns204() {
        Response response = ApiClient.delete("/users/2");
        SoftAssertions soft = new SoftAssertions();
        soft.assertThat(response.statusCode()).isEqualTo(204);
        soft.assertThat(response.body().asString()).isEmpty();
        soft.assertAll();
    }
}
